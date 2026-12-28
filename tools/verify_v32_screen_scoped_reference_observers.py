#!/usr/bin/env python3
"""Ensure reference-data observers run only on screens that consume them."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
APP = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()

checks = {
    "editor visibility state exists before observer setup": APP.index("var editorOpen by rememberSaveable") < APP.index("val collectionsFlow = remember"),
    "collections observer limited to consuming tabs, Image Occlusion, or open editor": "if (selectedTab in 1..3 || selectedTab == 8 || editorOpen) dao.observeCollections() else flowOf(emptyList())" in APP,
    "Image Occlusion is a standalone destination using tab 8": '"Image Occlusion" to 8' in APP and '8 -> "Image Occlusion"' in APP,
    "collection list still reaches editor": "collections = collections," in APP and "initialCollectionIds = editorCollectionIds" in APP,
    "collection list still reaches Library and Collections": "savedFilterPresets = savedFilterPresets,\n                    collections = collections," in APP and "2 -> CollectionsScreen(\n                    collections = collections" in APP,
    "collection list still reaches Study": "sessionPresets = studySessionPresets,\n                    collections = collections," in APP,
    "daily quota observer limited to Study": "if (selectedTab == 3) dao.observeStudyDailyQuotaStats(localCalendar)" in APP,
    "daily quota values still feed Study": "newReviewedToday = dailyQuotaStats.newReviewed" in APP and "reviewsToday = dailyQuotaStats.reviewCount" in APP,
    "saved filter presets observer limited to Library": "if (selectedTab == 1) dao.observeSavedFilterPresets() else flowOf(emptyList())" in APP,
    "tag entity observer limited to Library": "if (selectedTab == 1) dao.observeTags() else flowOf(emptyList())" in APP,
    "saved filters and tags still reach Library": "savedFilterPresets = savedFilterPresets" in APP and "tags = tags" in APP,
    "study session presets observer limited to Study": "if (selectedTab == 3) dao.observeStudySessionPresets() else flowOf(emptyList())" in APP,
    "study topics observer limited to Study": "if (selectedTab == 3) dao.observeStudyTopics() else flowOf(emptyList())" in APP,
    "question tag-name scan limited to Library": "if (selectedTab == 1) dao.observeQuestionTagNames() else flowOf(emptyList())" in APP,
    "tag discovery sync remains intact": "LaunchedEffect(questionTagNames)" in APP and "dao.upsertTags(discovered)" in APP,
    "screen-scoped flows use stable remember keys": "remember(selectedTab, editorOpen, dao)" in APP and "remember(selectedTab, dao, localCalendar)" in APP and APP.count("remember(selectedTab, dao)") >= 5,
    "no unconditional reference observers remain": all(x not in APP for x in ["dao.observeCollections().collectAsState", "dao.observeStudyDailyQuotaStats(localCalendar).collectAsState", "dao.observeSavedFilterPresets().collectAsState", "dao.observeTags().collectAsState", "dao.observeStudySessionPresets().collectAsState", "dao.observeStudyTopics().collectAsState", "dao.observeQuestionTagNames().collectAsState"]),
}

failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f"{'PASS' if ok else 'FAIL'}: {name}")
print(f"\n{len(checks) - len(failed)}/{len(checks)} reference-observer checks passed")
if failed:
    raise SystemExit(1)
