#!/usr/bin/env bash
# Copies the built mod into a server folder.
#
# Usage:
#   ./scripts/deploy.sh <SERVER_DIR> [--jar <JAR_PATH>]
#
# - Removes older ktsacademy jars from <SERVER_DIR>/mods/ and copies the newest one from build/libs/.
# - Configs are NOT copied: the mod generates them in <SERVER_DIR>/config/ktsacademy/ on first start.
# - Does not build: run ./gradlew build first.
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BUILD_LIBS="$ROOT_DIR/build/libs"

dest=""
jar=""

while [[ $# -gt 0 ]]; do
  case "$1" in
    -h|--help) sed -n '2,9p' "$0"; exit 0 ;;
    --jar) jar="${2:?Missing value for --jar}"; shift 2 ;;
    *) [[ -z "$dest" ]] || { echo "Unexpected argument: $1" >&2; exit 2; }; dest="$1"; shift ;;
  esac
done

[[ -n "$dest" ]] || { sed -n '2,9p' "$0" >&2; exit 2; }

if [[ -z "$jar" ]]; then
  jar="$(ls -t "$BUILD_LIBS"/ktsacademy-*.jar 2>/dev/null | grep -v -- '-sources\.jar$' | head -n 1 || true)"
fi
[[ -f "$jar" ]] || { echo "No jar found in $BUILD_LIBS. Did you run ./gradlew build ?" >&2; exit 1; }

mkdir -p "$dest/mods"
rm -f "$dest/mods/"ktsacademy-*.jar
cp "$jar" "$dest/mods/"

echo "Deployed $(basename "$jar") -> $dest/mods/"
