#!/usr/bin/env python3
"""Static contract for batched tag-usage counts in the paged Library."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
def read(path: str) -> str:
    return (root / path).read_text(encoding='utf-8')
db = read('app/src/main/java/com/studyforge/app/data/StudyDatabase.kt')
repo = read('app/src/main/java/com/studyforge/app/data/QuestionRepository.kt')
vm = read('app/src/main/java/com/studyforge/app/viewmodel/LibraryViewModel.kt')
ui = read('app/src/main/java/com/studyforge/app/ui/PagedLibraryScreen.kt')
checks = [
    ('DAO returns grouped tag usage rows', 'suspend fun getTagUsageCounts(): List<TagUsageCountRow>' in db),
    ('tag usage aggregation is performed in SQLite', 'COUNT(DISTINCT questionId)' in db and 'GROUP BY lower(tag)' in db),
    ('tag parsing handles comma-separated legacy values', 'WITH RECURSIVE tag_tokens' in db and "tagsCsv || ','" in db),
    ('repository exposes one aggregate map', 'dao.getTagUsageCounts().associate' in repo),
    ('view model exposes aggregate query', 'repository.getTagUsageCounts()' in vm),
    ('Library invokes one aggregate load per tag-list change', 'val countsByName = viewModel.getTagUsageCounts()' in ui),
    ('Library no longer performs per-tag count calls', 'tags.associate { tag -> tag.id to viewModel.countTagUsage(tag.name) }' not in ui),
    ('missing tags resolve to zero without extra queries', 'countsByName[tag.name.trim().lowercase()] ?: 0' in ui),
]
for label, passed in checks:
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
if not all(passed for _, passed in checks):
    raise SystemExit(1)
print(f'PASS: {len(checks)}/{len(checks)} batched tag-count checks')
