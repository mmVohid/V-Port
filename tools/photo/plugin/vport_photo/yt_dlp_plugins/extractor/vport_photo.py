"""V-Port: gallery-dl orqali rasm/karusel postlarini yt-dlp'ga ulaydigan plagin.

Ilova yt-dlp'ga "vportphoto:<havola>" ko'rinishida havola beradi. Plagin gallery-dl'dan
postdagi rasmlar (va TikTok musiqasi) ro'yxatini oladi va playlist qilib qaytaradi.
Yuklashni yt-dlp o'zi bajaradi: shu sababli progress, bekor qilish va qayta urinish ishlaydi.

Maxsus havola: "vportphoto:selftest" — dvigatel sinovi (Python, gallery-dl va requests versiyalari).
"""
import html as _html
import json
import logging
import os
import re
import sys
import urllib.request

from yt_dlp.extractor.common import InfoExtractor
from yt_dlp.utils import ExtractorError

# .../photo/plugins/vport_photo/yt_dlp_plugins/extractor/vport_photo.py -> .../photo
_PHOTO_HOME = os.path.dirname(os.path.dirname(os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))))
_LIBS = os.path.join(_PHOTO_HOME, 'libs')

MAX_ENTRIES = 100
AUDIO_EXT = {'mp3', 'm4a', 'aac', 'ogg', 'opus', 'wav'}
VIDEO_EXT = {'mp4', 'webm', 'mov', 'mkv', 'm4v'}


def _prepare_path():
    # Ilovaning o'z kutubxonalari oxiriga qo'shiladi: bor bo'lsa, tizimniki ishlatiladi
    if os.path.isdir(_LIBS) and _LIBS not in sys.path:
        sys.path.append(_LIBS)
    cert = os.environ.get('SSL_CERT_FILE')
    if cert and os.path.isfile(cert):
        os.environ.setdefault('REQUESTS_CA_BUNDLE', cert)


class _LogCollector(logging.Handler):
    """gallery-dl xabarlarini yig'adi: u xatolarni tashlamay, jurnalga yozadi. Sababi foydalanuvchiga ko'rsatiladi."""

    def __init__(self):
        super().__init__(level=logging.WARNING)
        self.lines = []

    def emit(self, record):
        try:
            self.lines.append(record.getMessage())
        except Exception:  # noqa: BLE001
            pass

    def summary(self):
        return '; '.join(dict.fromkeys(self.lines[-3:]))[:300]


def _text(value):
    return value.strip() if isinstance(value, str) and value.strip() else None


_IG_URL = re.compile(r'https?://(?:www\.)?instagram\.com/(?:[^/?#]+/)?(?:p|tv)/(?P<code>[\w-]+)')
_IG_UA = ('Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) '
          'Chrome/124.0.0.0 Safari/537.36')


def _ig_fetch(code):
    req = urllib.request.Request(
        f'https://www.instagram.com/p/{code}/embed/captioned/',
        headers={'User-Agent': _IG_UA, 'Accept-Language': 'en-US,en;q=0.9'})
    with urllib.request.urlopen(req, timeout=20) as r:  # noqa: S310
        return r.read().decode('utf-8', 'replace')


def _ig_parse_embed(page):
    """Instagram'ning ochiq "embed" sahifasidan rasmlarni oladi (akkaunt kerak emas).
    Qaytaradi: (sarlavha, muallif, [(url, 'image'|'video'), ...])."""
    title = user = None
    items = []
    m = re.search(r'"contextJSON"\s*:\s*"((?:[^"\\]|\\.)*)"', page)
    if m:
        try:
            ctx = json.loads(json.loads('"' + m.group(1) + '"'))
            media = ((ctx.get('gql_data') or {}).get('shortcode_media')) or ctx.get('shortcode_media') or {}
            user = _text(((media.get('owner') or {}).get('username')))
            cap = ((media.get('edge_media_to_caption') or {}).get('edges') or [])
            if cap:
                title = _text(((cap[0].get('node') or {}).get('text')))
            nodes = [e.get('node') or {} for e in ((media.get('edge_sidecar_to_children') or {}).get('edges') or [])]
            for n in nodes or [media]:
                if n.get('is_video') and n.get('video_url'):
                    items.append((n['video_url'], 'video'))
                elif n.get('display_url'):
                    items.append((n['display_url'], 'image'))
        except Exception:  # noqa: BLE001
            items = []
    if not items:
        for mm in re.finditer(r'<img[^>]+class="[^"]*EmbeddedMediaImage[^"]*"[^>]*>', page):
            src = re.search(r'\ssrc="([^"]+)"', mm.group(0))
            if src:
                items.append((_html.unescape(src.group(1)), 'image'))
    if not user:
        u = re.search(r'class="[^"]*UsernameText[^"]*"[^>]*>([^<]+)<', page)
        user = _text(u.group(1)) if u else None
    return title, user, items


def _best_thumb(info):
    thumbs = [t for t in (info.get('thumbnails') or []) if isinstance(t, dict) and t.get('url')]
    if thumbs:
        thumbs.sort(key=lambda t: ((t.get('width') or 0) * (t.get('height') or 0), t.get('preference') or 0))
        return thumbs[-1]['url']
    return info.get('thumbnail')


def _ig_entries_from_info(info, code):
    """yt-dlp Instagram ma'lumotidan (formatsiz ham) rasm/video manzillarini yig'adi."""
    nodes = [e for e in (info.get('entries') or []) if isinstance(e, dict)] if info.get('entries') else [info]
    items = []
    for n in nodes:
        fmts = [f for f in (n.get('formats') or []) if isinstance(f, dict) and f.get('url') and f.get('vcodec') != 'none']
        if fmts:
            f = fmts[-1]
            items.append((f['url'], 'video', f.get('ext') or 'mp4'))
            continue
        u = _best_thumb(n)
        if u:
            items.append((u, 'image', None))
    return items


class VPortPhotoIE(InfoExtractor):
    IE_NAME = 'vportphoto'
    _VALID_URL = r'vportphoto:(?P<target>.+)'

    def _real_extract(self, url):
        target = self._match_valid_url(url).group('target').strip()
        _prepare_path()
        if target == 'selftest':
            return self._selftest()

        diag = []
        ig = _IG_URL.match(target)
        if ig:
            code = ig.group('code')
            # 1) yt-dlp'ning o'z Instagram ma'lumoti (loginsiz ishlaydi, rasm manzillari thumbnail'larda)
            try:
                info = self._ig_ytdlp(target)
                items = _ig_entries_from_info(info, code)
                if items:
                    return self._entries_from_items(code, items, _text(info.get('title')), _text(info.get('uploader')))
                diag.append('yt-dlp: rasm manzili topilmadi')
            except Exception as e:  # noqa: BLE001
                diag.append(f'yt-dlp: {type(e).__name__}: {str(e)[:120]}')
            # 2) Instagram ochiq "embed" sahifasi
            try:
                title, user, found = _ig_parse_embed(_ig_fetch(code))
                if found:
                    return self._entries_from_items(code, [(u, k, None) for u, k in found], title, user)
                diag.append('embed: bo\'sh sahifa')
            except Exception as e:  # noqa: BLE001
                diag.append(f'embed: {type(e).__name__}: {str(e)[:120]}')
            self.to_screen('Instagram loginsiz yo\'llari natija bermadi: ' + ' | '.join(diag))

        try:
            from gallery_dl import config, extractor
            from gallery_dl.extractor.message import Message
        except Exception as e:  # noqa: BLE001
            raise ExtractorError(f'Rasm dvigateli ishga tushmadi: {type(e).__name__}: {e}', expected=False)

        cookies = self._configuration_arg('cookies', casesense=True)
        if cookies and os.path.isfile(cookies[0]):
            config.set((), 'cookies', cookies[0])

        extr = extractor.find(target)
        if extr is None:
            raise ExtractorError("Bu havolada rasm topilmadi yoki sayt qo'llab-quvvatlanmaydi", expected=True)

        try:
            extr.initialize()
        except Exception as e:  # noqa: BLE001
            raise ExtractorError(f'Rasm dvigateli xatosi: {type(e).__name__}: {e}', expected=False)

        headers = {}
        try:
            ua = extr.session.headers.get('User-Agent')
            if ua:
                headers['User-Agent'] = ua
        except Exception:  # noqa: BLE001
            pass
        root = getattr(extr, 'root', None)
        if root:
            headers['Referer'] = root + '/'

        meta = {}
        entries = []
        post_id = None
        collector = _LogCollector()
        logging.getLogger().addHandler(collector)
        try:
            for msg in extr:
                kind = msg[0]
                if kind == Message.Directory:
                    meta = dict(msg[2])
                elif kind == Message.Url:
                    file_url, kw = msg[1], msg[2]
                    if not isinstance(file_url, str) or not file_url.startswith('http'):
                        continue
                    ext = (_text(kw.get('extension')) or file_url.split('?')[0].rsplit('.', 1)[-1]).lower()
                    if len(ext) > 5 or not ext.isalnum():
                        ext = 'jpg'
                    media = _text(kw.get('type'))
                    if media not in ('image', 'audio', 'video'):
                        media = 'audio' if ext in AUDIO_EXT else 'video' if ext in VIDEO_EXT else 'image'
                    post_id = post_id or str(kw.get('id') or meta.get('id') or 'post')
                    n = len(entries) + 1
                    title = _text(kw.get('title')) or _text(kw.get('description')) or _text(meta.get('title')) or 'Rasm'
                    entry = {
                        'id': f'{post_id}_{n:02d}',
                        'title': title[:80],
                        'url': file_url,
                        'ext': ext,
                        'http_headers': headers,
                        'vport_kind': media,
                        'uploader': _text(kw.get('user')) or _text(meta.get('user')) or _text(kw.get('username')),
                    }
                    if media == 'image':
                        entry['thumbnail'] = file_url
                    elif media == 'audio':
                        entry['vcodec'] = 'none'
                    if kw.get('width') and kw.get('height'):
                        entry['width'] = kw.get('width')
                        entry['height'] = kw.get('height')
                    entries.append(entry)
                    if len(entries) >= MAX_ENTRIES:
                        break
        except ExtractorError:
            raise
        except Exception as e:  # noqa: BLE001
            if not entries:
                why = collector.summary()
                raise ExtractorError(
                    f'Rasmlarni olib bo\'lmadi: {type(e).__name__}: {e}' + (f' ({why})' if why else '')
                    + (f' [{" | ".join(diag)}]' if diag else ''), expected=False)
        finally:
            logging.getLogger().removeHandler(collector)

        if not entries:
            why = collector.summary()
            raise ExtractorError(
                "Rasm topilmadi. Post yopiq bo'lishi yoki sayt kirishni (cookie) talab qilishi mumkin"
                + (f'. Sayt javobi: {why}' if why else '')
                + (f' [{" | ".join(diag)}]' if diag else ''), expected=True)

        title = _text(meta.get('title')) or _text(meta.get('description')) or entries[0]['title']
        return self.playlist_result(
            entries, playlist_id=post_id or 'post', playlist_title=title[:80],
            uploader=_text(meta.get('user')) or _text(meta.get('username')))

    def _ig_ytdlp(self, url):
        from yt_dlp import YoutubeDL
        params = {'quiet': True, 'no_warnings': True, 'skip_download': True,
                  'ignore_no_formats_error': True, 'ignoreerrors': True, 'noplaylist': False}
        with YoutubeDL(params) as ydl:
            info = ydl.extract_info(url, download=False)
        return info or {}

    def _entries_from_items(self, code, items, title, user):
        entries = []
        for n, (u, kind, ext) in enumerate(items[:MAX_ENTRIES], 1):
            ext = ext or u.split('?')[0].rsplit('.', 1)[-1].lower()
            if len(ext) > 5 or not ext.isalnum():
                ext = 'mp4' if kind == 'video' else 'jpg'
            e = {'id': f'{code}_{n:02d}', 'title': (title or 'Instagram')[:80], 'url': u, 'ext': ext,
                 'http_headers': {'User-Agent': _IG_UA, 'Referer': 'https://www.instagram.com/'},
                 'vport_kind': kind, 'uploader': user}
            if kind == 'image':
                e['thumbnail'] = u
            entries.append(e)
        return self.playlist_result(entries, playlist_id=code, playlist_title=(title or 'Instagram')[:80], uploader=user)

    def _selftest(self):
        parts = [f'Python {sys.version.split()[0]}']
        problems = []
        for name in ('requests', 'gallery_dl'):
            try:
                mod = __import__(name)
                parts.append(f'{name} {getattr(mod, "__version__", "?")}')
            except Exception as e:  # noqa: BLE001
                problems.append(f'{name}: {type(e).__name__}: {e}')
        try:
            from gallery_dl import extractor
            parts.append(f'{len(list(extractor._list_classes()))} sayt')
        except Exception as e:  # noqa: BLE001
            problems.append(f'extractors: {type(e).__name__}: {e}')
        title = ' | '.join(parts + (['XATO: ' + '; '.join(problems)] if problems else ['OK']))
        return {'id': 'selftest', 'title': title, 'url': 'https://example.invalid/selftest', 'ext': 'txt'}
