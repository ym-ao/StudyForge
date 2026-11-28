from pathlib import Path

source = Path('app/src/main/java/com/studyforge/app/ui/PagedLibraryScreen.kt').read_text()
checks = {
    'bulk actions are collapsed by default': 'var showBulkActions by rememberSaveable { mutableStateOf(false) }' in source,
    'selection bar exposes a bulk-actions toggle': 'if (showBulkActions) "Hide bulk actions" else "Bulk actions ▾"' in source,
    'bulk action panel is vertically bounded and scrollable': '.heightIn(max = 176.dp).verticalScroll(rememberScrollState())' in source,
    'status controls scroll horizontally': 'Text("Set status"' in source and 'listOf("Draft", "Verified", "Incorrect", "Archived").forEach' in source and '.horizontalScroll(rememberScrollState())' in source,
    'difficulty controls remain available in expanded panel': 'Text("Set difficulty"' in source and 'listOf("Easy", "Medium", "Hard", "Unrated").forEach' in source,
    'tag and collection controls share a horizontally scrollable row': 'Text("Tags and collections"' in source and 'Text("Remove collection")' in source,
    'successful status/difficulty action clears selection and collapses panel': 'selectedIds = emptySet(); showBulkActions = false' in source,
    'successful tag/collection dialog action clears selection and collapses panel': 'showBulkActions = false; showBulkTagDialog = false' in source and 'showBulkActions = false; showBulkCollectionDialog = false' in source,
    'selection mode exit collapses bulk panel': 'selectionMode = !selectionMode; selectedIds = emptySet(); showBulkActions = false' in source,
}
for name, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {name}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
if not all(checks.values()):
    raise SystemExit(1)
