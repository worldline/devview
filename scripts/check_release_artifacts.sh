#!/usr/bin/env bash
# Fails if a release artifact still contains DevView network mock files or DevView implementation code.
#
# Usage:
#   scripts/check_release_artifacts.sh android <path/to/app-release.apk>
#   scripts/check_release_artifacts.sh ios <path/to/App.app>
#
# Android: matches strings that only the full DevView implementation contains (the NetworkMock log
# tag and the OpenAPI vendor extension) in the DEX files. iOS: matches implementation symbols of the
# main executable. The -noop artifacts contain neither.
set -euo pipefail

if [[ $# -ne 2 ]]; then
  echo "usage: $0 android <apk> | ios <app>" >&2
  exit 2
fi

platform="$1"
artifact="$2"
failed=0

case "$platform" in
  android) listing="$(unzip -Z1 "$artifact")" ;;
  ios) listing="$(cd "$artifact" && find . -type f)" ;;
  *) echo "unknown platform: $platform" >&2; exit 2 ;;
esac

leaks="$(grep -E 'devview-networkmock|networkmocks' <<<"$listing" || true)"
if [[ -n "$leaks" ]]; then
  echo "Network mock files found in $artifact:" >&2
  echo "$leaks" >&2
  failed=1
fi

case "$platform" in
  android)
    code="$(unzip -p "$artifact" 'classes*.dex' | strings -a | grep -E 'DevViewNetworkMock|x-devview' || true)"
    ;;
  ios)
    executable="$(/usr/libexec/PlistBuddy -c 'Print :CFBundleExecutable' "$artifact/Info.plist")"
    code="$(
      for binary in "$artifact/$executable" "$artifact/$executable.debug.dylib"; do
        [[ -f "$binary" ]] && nm -U "$binary"
      done | grep -E 'FeatureFlipScreen|OpenApiParser|NetworkMockViewModel|AnalyticsScreen' | head -5 || true
    )"
    ;;
esac

if [[ -n "$code" ]]; then
  echo "DevView implementation code found in $artifact:" >&2
  echo "$code" >&2
  failed=1
fi

if [[ $failed -ne 0 ]]; then
  exit 1
fi
echo "OK: no DevView mock files or implementation code in $artifact"
