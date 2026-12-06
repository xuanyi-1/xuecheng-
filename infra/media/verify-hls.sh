#!/usr/bin/env bash
set -euo pipefail

ffmpeg_bin="${FFMPEG_BIN:-ffmpeg}"
if ! command -v "$ffmpeg_bin" >/dev/null 2>&1; then
  printf '找不到 FFmpeg，请安装 ffmpeg 或将 FFMPEG_BIN 指向可执行文件。\n' >&2
  exit 1
fi

temp_root="${TMPDIR:-/tmp}"
output_dir="$(mktemp -d "${temp_root%/}/xuecheng-media-hls.XXXXXX")"
source_video="$output_dir/source.mp4"
playlist="$output_dir/index.m3u8"

"$ffmpeg_bin" -hide_banner -loglevel error \
  -f lavfi -i 'testsrc2=size=640x360:rate=24' -t 6 \
  -c:v mpeg4 -pix_fmt yuv420p "$source_video"

"$ffmpeg_bin" -hide_banner -loglevel error -i "$source_video" \
  -vf scale=426:240 -c:v libx264 -pix_fmt yuv420p -preset fast \
  -g 48 -keyint_min 48 -sc_threshold 0 \
  -f hls -hls_time 2 -hls_playlist_type vod \
  -hls_segment_filename "$output_dir/segment-%03d.ts" "$playlist"

grep -q '^#EXT-X-ENDLIST' "$playlist"
"$ffmpeg_bin" -hide_banner -loglevel error -xerror -i "$playlist" -f null -

printf 'FFmpeg 已生成并解码验证 HLS 播放清单。\n文件目录 %s\n' "$output_dir"
cat "$playlist"
