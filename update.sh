#!/data/data/com.termux/files/usr/bin/bash
# StudyForge ZIP updater for Termux.
# Replaces the project from the newest ZIP containing NAME/, removes stale root-level
# Markdown documents, preserves the signing key and Git metadata, then runs ~/ship.sh.
set -Eeuo pipefail

NAME="${1:-}"
MSG="${2:-update}"
if [[ -z "$NAME" ]]; then
  echo 'Usage: ~/update.sh StudyForge "what changed"' >&2
  exit 2
fi
case "$NAME" in
  .|..|*/*) echo 'FolderName must be a single folder name.' >&2; exit 2 ;;
esac

DL="$HOME/storage/downloads"
PROJECT="$HOME/$NAME"
SHIP="$HOME/ship.sh"
[[ -d "$DL" ]] || { echo "Downloads folder not found: $DL" >&2; exit 1; }
[[ -x "$SHIP" || -f "$SHIP" ]] || { echo "ship.sh not found: $SHIP" >&2; exit 1; }

ZIP=""
while IFS= read -r candidate; do
  [[ -f "$candidate" ]] || continue
  if unzip -Z1 "$candidate" 2>/dev/null | grep -q "^${NAME}/"; then ZIP="$candidate"; break; fi
done < <(find "$DL" -maxdepth 1 -type f -iname '*.zip' -printf '%T@\t%p\n' | sort -nr | cut -f2-)
[[ -n "$ZIP" ]] || { echo "No ZIP containing top-level $NAME/ found in $DL" >&2; exit 1; }
echo "Using $(basename "$ZIP")"

# Validate ZIP integrity and reject paths that could escape the project directory.
unzip -tq "$ZIP" >/dev/null || { echo 'ZIP integrity check failed; project unchanged.' >&2; exit 1; }
while IFS= read -r entry; do
  [[ "$entry" == "$NAME/"* ]] || { echo "Unexpected ZIP entry outside $NAME/: $entry" >&2; exit 1; }
  [[ "$entry" != /* && "/$entry/" != *"/../"* ]] || { echo "Unsafe ZIP path: $entry" >&2; exit 1; }
done < <(unzip -Z1 "$ZIP")

TMP="$(mktemp -d "$HOME/.${NAME}-update.XXXXXX")"
KEY_BACKUP=""
cleanup() {
  [[ -z "$KEY_BACKUP" ]] || rm -f "$KEY_BACKUP"
  rm -rf "$TMP"
}
trap cleanup EXIT
unzip -oq "$ZIP" -d "$TMP"
STAGED="$TMP/$NAME"
[[ -d "$STAGED" ]] || { echo "ZIP does not contain $NAME/ directory." >&2; exit 1; }

# Preserve the existing signing key before synchronizing files.
KEY="$PROJECT/app/debug-shared.p12"
if [[ -f "$KEY" ]]; then
  KEY_BACKUP="$TMP/debug-shared.p12"
  cp -p "$KEY" "$KEY_BACKUP"
fi

mkdir -p "$PROJECT"
# Remove obsolete root-level Markdown files only. Other local files/configuration remain intact.
while IFS= read -r -d '' old_doc; do
  base="$(basename "$old_doc")"
  if [[ ! -f "$STAGED/$base" ]]; then
    rm -f -- "$old_doc"
    echo "Removed obsolete root document: $base"
  fi
done < <(find "$PROJECT" -maxdepth 1 -type f -iname '*.md' -print0)

# Retain prior source-replacement behavior; do not delete .git, .github or local config.
rm -rf "$PROJECT/app/src"
cp -a "$STAGED/." "$PROJECT/"
if [[ -n "$KEY_BACKUP" ]]; then
  mkdir -p "$PROJECT/app"
  cp -p "$KEY_BACKUP" "$PROJECT/app/debug-shared.p12"
fi

# Mark the ZIP used only after a successful synchronization.
mv -- "$ZIP" "$ZIP.used"
cd "$PROJECT"
chmod +x "$SHIP"
"$SHIP" "$MSG"
