#!/data/data/com.termux/files/usr/bin/bash
# StudyForge ZIP updater for Termux.
# Finds the newest valid ZIP containing NAME/, synchronizes project files,
# removes obsolete root Markdown documents, preserves signing/Git/local files,
# then invokes the existing ~/ship.sh workflow.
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
[[ -f "$SHIP" ]] || { echo "ship.sh not found: $SHIP" >&2; exit 1; }
command -v unzip >/dev/null 2>&1 || { echo 'unzip is required. Install it with: pkg install unzip' >&2; exit 1; }

# Use Bash globbing + ls -t instead of GNU find -printf (not available in
# every Termux/Android find implementation). Avoid grep -q on unzip output:
# with pipefail that can report SIGPIPE and incorrectly reject a valid ZIP.
shopt -s nullglob nocaseglob
zip_candidates=("$DL"/*.zip)
shopt -u nocaseglob
ZIP=""
if ((${#zip_candidates[@]})); then
  while IFS= read -r candidate; do
    [[ -f "$candidate" ]] || continue
    listing_tmp="$(mktemp "$HOME/.${NAME}-zip-list.XXXXXX")"
    if unzip -Z1 "$candidate" >"$listing_tmp" 2>/dev/null; then
      if awk -v prefix="$NAME/" 'index($0, prefix) == 1 { found=1; exit } END { exit !found }' "$listing_tmp"; then
        ZIP="$candidate"
        rm -f "$listing_tmp"
        break
      fi
    fi
    rm -f "$listing_tmp"
  done < <(ls -1t -- "${zip_candidates[@]}" 2>/dev/null)
fi
[[ -n "$ZIP" ]] || {
  echo "No ZIP containing top-level $NAME/ found in $DL" >&2
  echo 'Check that the ZIP is downloaded into Android Downloads and that Termux storage permission is granted.' >&2
  echo "Try: ls -lah '$DL'" >&2
  exit 1
}
echo "Using $(basename "$ZIP")"

# Validate ZIP integrity and every path before changing the existing project.
unzip -tq "$ZIP" >/dev/null || { echo 'ZIP integrity check failed; project unchanged.' >&2; exit 1; }
TMP="$(mktemp -d "$HOME/.${NAME}-update.XXXXXX")"
KEY_BACKUP=""
cleanup() {
  [[ -z "$KEY_BACKUP" ]] || rm -f -- "$KEY_BACKUP"
  rm -rf -- "$TMP"
}
trap cleanup EXIT
unzip -Z1 "$ZIP" > "$TMP/archive-list.txt"
while IFS= read -r entry; do
  [[ "$entry" == "$NAME/"* ]] || { echo "Unexpected ZIP entry outside $NAME/: $entry" >&2; exit 1; }
  [[ "$entry" != /* && "/$entry/" != *"/../"* ]] || { echo "Unsafe ZIP path: $entry" >&2; exit 1; }
done < "$TMP/archive-list.txt"
unzip -oq "$ZIP" -d "$TMP/extracted"
STAGED="$TMP/extracted/$NAME"
[[ -d "$STAGED" ]] || { echo "ZIP does not contain $NAME/ directory." >&2; exit 1; }

# Preserve the existing signing key.
KEY="$PROJECT/app/debug-shared.p12"
if [[ -f "$KEY" ]]; then
  KEY_BACKUP="$TMP/debug-shared.p12"
  cp -p "$KEY" "$KEY_BACKUP"
fi

mkdir -p "$PROJECT"
# Remove only obsolete root-level Markdown documents. Keep all other local
# files, Git metadata, workflows, configuration, and historical log content.
shopt -s nullglob nocaseglob
for old_doc in "$PROJECT"/*.md; do
  base="$(basename "$old_doc")"
  if [[ ! -f "$STAGED/$base" ]]; then
    rm -f -- "$old_doc"
    echo "Removed obsolete root document: $base"
  fi
done
shopt -u nullglob nocaseglob

# Preserve the original updater behavior: replace app/src, then overlay ZIP.
rm -rf "$PROJECT/app/src"
cp -a "$STAGED/." "$PROJECT/"
if [[ -n "$KEY_BACKUP" ]]; then
  mkdir -p "$PROJECT/app"
  cp -p "$KEY_BACKUP" "$PROJECT/app/debug-shared.p12"
fi

# Mark ZIP used only after successful synchronization, then run existing ship.
mv -- "$ZIP" "$ZIP.used"
cd "$PROJECT"
chmod +x "$SHIP"
"$SHIP" "$MSG"
