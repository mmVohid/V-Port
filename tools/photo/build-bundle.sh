#!/usr/bin/env bash
# Rasm dvigateli to'plamini (gallery-dl + kutubxonalar + yt-dlp plagini) yig'adi:
#   app/src/main/assets/photo-bundle.zip
# Faqat sof Python paketlari ishlatiladi (telefonda kompilyatsiya kerak emas).
# requests/urllib3/idna versiyalari Python 3.9 bilan ham ishlaydigan qilib qotirilgan.
# gallery-dl versiyasini yangilash uchun: GALLERY_DL_VERSION=1.xx.x ./tools/photo/build-bundle.sh
set -euo pipefail
cd "$(dirname "$0")"
OUT="$(cd ../.. && pwd)/app/src/main/assets/photo-bundle.zip"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT

GD="gallery-dl${GALLERY_DL_VERSION:+==$GALLERY_DL_VERSION}"
mkdir -p "$WORK/wheels" "$WORK/bundle/libs"
pip download --no-deps --only-binary=:all: --platform any --python-version 3.11 -d "$WORK/wheels" \
  "$GD" "requests==2.32.5" "urllib3==2.5.0" "idna==3.10" certifi charset-normalizer
for w in "$WORK"/wheels/*.whl; do unzip -q -o "$w" -d "$WORK/bundle/libs"; done
rm -rf "$WORK"/bundle/libs/*.dist-info "$WORK"/bundle/libs/*.data
cp -r plugin "$WORK/bundle/plugins"
find "$WORK/bundle" -name __pycache__ -prune -exec rm -rf {} +

# Versiya belgisi: ilova to'plam o'zgarganini shundan biladi
GDV=$(ls "$WORK/wheels" | sed -n 's/^gallery_dl-\([0-9.]*\)-.*/\1/p')
echo "$GDV" > "$WORK/bundle/VERSION"
mkdir -p "$(dirname "$OUT")"
rm -f "$OUT"
(cd "$WORK/bundle" && zip -q -r -X "$OUT" .)
echo "Tayyor: $OUT (gallery-dl $GDV, $(du -h "$OUT" | cut -f1))"
