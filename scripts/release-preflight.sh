#!/usr/bin/env bash
# Read-only preparation: no signing, publishing or upload.
set -euo pipefail
cd "$(dirname "$0")/.."

if [[ ! "${LUNAISON_VERSION_NAME:-}" =~ ^v?(0|[1-9][0-9]{0,5})\.(0|[1-9][0-9]?)\.(0|[1-9][0-9]?)$ ]]; then
  echo "Renseignez LUNAISON_VERSION_NAME avec une version stable au format X.Y.Z." >&2
  exit 2
fi
if [[ ! "${LUNAISON_VERSION_CODE:-}" =~ ^[1-9][0-9]{0,9}$ ]] || (( LUNAISON_VERSION_CODE > 2100000000 )); then
  echo "Renseignez LUNAISON_VERSION_CODE avec un code Google Play valide." >&2
  exit 2
fi
version_info=$(bash scripts/version-from-tag.sh "v${LUNAISON_VERSION_NAME#v}")
expected_code=$(sed -n 's/^VERSION_CODE=//p' <<< "$version_info")
if [[ "$LUNAISON_VERSION_CODE" != "$expected_code" ]]; then
  echo "Le code attendu pour $LUNAISON_VERSION_NAME est $expected_code." >&2
  exit 2
fi

python3 - "$LUNAISON_VERSION_CODE" <<'PY'
from pathlib import Path
import sys

root = Path("fastlane/metadata/android")
version_code = sys.argv[1]
for locale in ("fr-FR", "en-US", "pl-PL", "uk", "es-ES", "de-DE"):
    notes = root / locale / "changelogs" / f"{version_code}.txt"
    if not notes.is_file():
        notes = notes.with_name("default.txt")
    if not notes.is_file():
        sys.exit(f"Notes Google Play absentes pour {locale}.")
    length = len(notes.read_text(encoding="utf-8").strip())
    if not 1 <= length <= 500:
        sys.exit(f"{notes} doit contenir de 1 à 500 caractères (actuellement {length}).")
    print(f"{locale} — {notes.name} ({length} caractères)")
PY

python3 scripts/couverture-langues.py
./gradlew test jvmTest detekt :app:lintDebug :app:assembleDebug
echo "Vérifications locales terminées. Confirmer le code en Play Console et terminer la recette sur appareils avant publication."
