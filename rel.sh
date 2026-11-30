#!/usr/bin/env bash
set -euo pipefail

TOKEN="${CODEBERG_TOKEN:?Set CODEBERG_TOKEN}"
USER=dryerlint REPO=dejpeg
API="https://codeberg.org/api/v1/repos/$USER/$REPO/releases"
GRADLE=app/build.gradle.kts
VERSION=$(grep -oP 'versionName\s*=\s*"\K[^"]+' "$GRADLE")
VERSIONCODE=$(grep -oP 'versionCode\s*=\s*\K\d+' "$GRADLE")
FASTLANE_FILE=fastlane/metadata/android/en-US/changelogs/$VERSIONCODE.txt

TAG=prerelease-$VERSION prerelease=true KIND=Prerelease
for arg; do
  [[ $arg == --rel ]] || { echo "Unknown argument: $arg"; exit 1; }
  TAG=release-$VERSION prerelease=false KIND=Release
done

FASTLANE=
if [[ -f $FASTLANE_FILE ]]; then
  FASTLANE=$(<"$FASTLANE_FILE")
  echo "fastlane changelog found"
  if (( $(wc -m < "$FASTLANE_FILE") > 495 )); then
    echo "...but it's too large, shrink it"
    if $prerelease; then
      echo "since it's a prerelease you survive for now, sending anyway"
    else
      echo "aborting release"; exit 1
    fi
  fi
else
  echo "psst, hey, fastlane not found for $VERSIONCODE, make one dummy"
  if $prerelease; then
    echo "since it's a prerelease you survive for now, sending anyway"
  else
    echo "im an idiot who forgot to make a fastlane changelog file" > "$FASTLANE_FILE"
    echo "forget it, i made one for you, maybe fill it in"; exit 1
  fi
fi

FASTLANE="$KIND changelog:"$'\n\n'"$FASTLANE"

echo "version: $VERSION"
echo "version code: $VERSIONCODE"
echo -e "body: \n$FASTLANE"
echo "tag: $TAG"
echo "prerelease: $prerelease"

RELEASE_DIR=app/build/outputs/apk/release
ONNX_RELEASE_DIR=app/build/outputs/apk/onnxRelease
ONNX_RELEASE_FILE=$ONNX_RELEASE_DIR/dejpeg-arm64-v8a-onnx.7z

shopt -s nullglob
release_files=("$RELEASE_DIR"/*.apk) onnx_release_files=("$ONNX_RELEASE_DIR"/*.apk)
if (( ${#release_files[@]} == 0 || ${#onnx_release_files[@]} == 0 )); then
  echo "expected apks in both $RELEASE_DIR and $ONNX_RELEASE_DIR; aborting"; exit 1
fi

SEVENZ=$(command -v 7zz || command -v 7z || command -v 7za) || { echo "7z exec not found" >&2; exit 1; }
rm -f "$ONNX_RELEASE_FILE"
(cd "$ONNX_RELEASE_DIR" && "$SEVENZ" a -mx=9  "${ONNX_RELEASE_FILE##*/}" "${onnx_release_files[@]##*/}" >/dev/null) || { echo "failed to create $ONNX_RELEASE_FILE" >&2; exit 1; }

echo "creating release ($TAG)"
RELEASE_ID=$(curl -sf -X POST "$API" \
  -H "Authorization: token $TOKEN" -H "Content-Type: application/json" \
  -d "$(jq -n --arg tag "$TAG" --arg body "$FASTLANE" --argjson pre "$prerelease" \
    '{tag_name: $tag, name: $tag, body: $body, draft: false, prerelease: $pre}')" | jq -r .id)

for f in "${release_files[@]}" "$ONNX_RELEASE_FILE"; do
  echo "uploading ${f##*/} ..."
  curl -sf -X POST "$API/$RELEASE_ID/assets?name=${f##*/}" \
    -H "Authorization: token $TOKEN" -H "Content-Type: application/octet-stream" \
    --data-binary "@$f" | jq -r .browser_download_url
done

echo "done: https://codeberg.org/$USER/$REPO/releases/tag/$TAG"
