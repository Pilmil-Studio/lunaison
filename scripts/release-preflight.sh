#!/usr/bin/env bash
# Read-only preparation: no signing, publishing or upload.
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ ! "${LUNAISON_VERSION_NAME:-}" =~ ^v?[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
  echo "Set LUNAISON_VERSION_NAME to a stable semantic version." >&2
  exit 2
fi
if [[ ! "${LUNAISON_VERSION_CODE:-}" =~ ^[1-9][0-9]{0,9}$ ]] || (( LUNAISON_VERSION_CODE > 2100000000 )); then
  echo "Set a valid positive Play version code." >&2
  exit 2
fi
./gradlew test jvmTest detekt :app:lintDebug :app:assembleDebug
echo "Preflight complete. Verify version-code monotonicity in Play Console and complete device acceptance before publishing."
