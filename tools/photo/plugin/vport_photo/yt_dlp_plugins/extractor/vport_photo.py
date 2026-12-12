"""V-Port: gallery-dl orqali rasm/karusel postlarini yt-dlp'ga ulaydigan plagin.

Ilova yt-dlp'ga "vportphoto:<havola>" ko'rinishida havola beradi. Plagin gallery-dl'dan
postdagi rasmlar (va TikTok musiqasi) ro'yxatini oladi va playlist qilib qaytaradi.
Yuklashni yt-dlp o'zi bajaradi: shu sababli progress, bekor qilish va qayta urinish ishlaydi.

Maxsus havola: "vportphoto:selftest" — dvigatel sinovi (Python, gallery-dl va requests versiyalari).
"""
import logging
import os
import sys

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


class VPortPhotoIE(InfoExtractor):
    IE_NAME = 'vportphoto'
    _VALID_URL = r'vportphoto:(?P<target>.+)'

    def _real_extract(self, url):
        target = self._match_valid_url(url).group('target').strip()
        _prepare_path()
        if target == 'selftest':
            return self._selftest()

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
                    f'Rasmlarni olib bo\'lmadi: {type(e).__name__}: {e}' + (f' ({why})' if why else ''), expected=False)
        finally:
            logging.getLogger().removeHandler(collector)

        if not entries:
            why = collector.summary()
            raise ExtractorError(
                "Rasm topilmadi. Post yopiq bo'lishi yoki sayt kirishni (cookie) talab qilishi mumkin"
                + (f'. Sayt javobi: {why}' if why else ''), expected=True)

        title = _text(meta.get('title')) or _text(meta.get('description')) or entries[0]['title']
        return self.playlist_result(
            entries, playlist_id=post_id or 'post', playlist_title=title[:80],
            uploader=_text(meta.get('user')) or _text(meta.get('username')))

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
