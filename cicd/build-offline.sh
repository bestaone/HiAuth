#!/usr/bin/env bash
# 在能访问 Docker Hub 和 Ubuntu 软件源的机器上执行，支持指定输出目录。
# 用法：bash cicd/build-offline.sh [输出目录]
set -euo pipefail

script_dir="$(cd "$(dirname "$0")" && pwd)"
output_dir="${1:-$script_dir/target}"
version="$(sed -n 's/^ARG BASE_VERSION=//p' "$script_dir/Dockerfile")"
: "${version:?Dockerfile 未指定 BASE_VERSION}"
archive="$output_dir/hiauth-runtime-$version.tar.gz"
mkdir -p "$output_dir"

images=()
for arch in amd64 arm64; do
    image="hiauth-runtime:$version-$arch"
    # 基础镜像使用空构建上下文，无需应用代码和配置。
    docker buildx build --platform "linux/$arch" \
        --load --provenance=false --sbom=false \
        -t "$image" - < "$script_dir/Dockerfile.base"
    platform="$(docker image inspect --format '{{.Os}}/{{.Architecture}}' "$image")"
    if [[ "$platform" != "linux/$arch" ]]; then
        echo "镜像 $image 平台异常，实际为 $platform" >&2
        exit 1
    fi
    images+=("$image")
done

# 校验成功后再替换旧包，避免导出中断留下损坏的文件。
tmp="$(mktemp "$archive.tmp.XXXXXX")"
trap 'rm -f "$tmp"' EXIT
docker save "${images[@]}" | gzip -1 > "$tmp"
gzip -t "$tmp"
mv -f "$tmp" "$archive"
echo "离线包已生成：$archive"
echo "上传到 Jenkins 构建节点后执行：docker load -i ${archive##*/}"
