tmp=$(mktemp -d)
base="crop=iw:ih-128:0:128,scale=-1:1600"
pal64="split[a][b];[a]palettegen=max_colors=64[p];[b][p]paletteuse=dither=none"

rm fastlane/metadata/android/en-US/images/phoneScreenshots/*.png

i=1
for f in Screenshot_*.png; do
  mv -n -- "$f" "$(printf '%02d' "$i").png"
  i=$((i+1))
done

for f in [0-9][0-9].png; do
  case "$f" in
    02.png) vf="crop=iw:ih-128:0:128,scale=-1:1600:flags=neighbor"
            extra="-compression_level 9 -pred mixed" ;;
    *)      vf="$base,$pal64"
            extra="" ;;
  esac

  ffmpeg -nostdin -loglevel error -y -i "$f" \
    -vf "$vf" $extra -update 1 "$tmp/$f" \
    && mv -f "$tmp/$f" "$f"
done
rmdir "$tmp"

oxipng -o max --strip all [0-9][0-9].png

mv *.png fastlane/metadata/android/en-US/images/phoneScreenshots
