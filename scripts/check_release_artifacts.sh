#!/usr/bin/env bash
# Fails if a release artifact still contains DevView network mock files.
#
# Usage:
#   scripts/check_release_artifacts.sh android <path/to/app-release.apk>
#   scripts/check_release_artifacts.sh ios <path/to/App.app>
set -euo pipefail

if [[ $# -ne 2 ]]; then
  echo "usage: $0 android <apk> | ios <app>" >&2
  exit 2
fi

platform="$1"
artifact="$2"

case "$platform" in
  android) listing="$(unzip -Z1 "$artifact")" ;;
  ios) listing="$(cd "$artifact" && find . -type f)" ;;
  *) echo "unknown platform: $platform" >&2; exit 2 ;;
esac

leaks="$(grep -E 'devview-networkmock|networkmocks' <<<"$listing" || true)"
if [[ -n "$leaks" ]]; then
  echo "Network mock files found in $artifact:" >&2
  echo "$leaks" >&2
  exit 1
fi
echo "OK: no network mock files in $artifact"
