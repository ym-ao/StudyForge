#!/usr/bin/env python3
"""Source-contract checks for expandable full Study Log failure details."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
ui = (root / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (root / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
checks = {
    "expansion state is isolated by stable log ID": 'var expandedLogIds by remember { mutableStateOf(emptySet<String>()) }' in ui and 'val detailsExpanded = log.id in expandedLogIds' in ui,
    "details action toggles only its own card": 'onClick = { expandedLogIds = if (detailsExpanded) expandedLogIds - log.id else expandedLogIds + log.id }' in ui,
    "details action exposes expanded and collapsed semantics": 'stateDescription = if (detailsExpanded) "Expanded" else "Collapsed"' in ui,
    "details action has question-specific accessibility text": 'Show full details for question ${log.questionId.take(12)}' in ui and 'Hide full details for question ${log.questionId.take(12)}' in ui,
    "full prompt is available without a line limit": 'Text(log.questionPrompt, style = MaterialTheme.typography.bodyMedium)' in ui,
    "full failure message is available in expanded details": 'Text("Full failure message"' in ui and 'Text(log.message, style = MaterialTheme.typography.bodySmall)' in ui,
    "expanded diagnostics include the full question ID": 'Text("Question ID: ${log.questionId}"' in ui,
    "expanded diagnostics include the failure category": 'Text("Failure category: ${log.failureCategory}"' in ui,
    "Compose regression covers expansion and collapse": 'studyLogCanExpandAndCollapseFullFailureDetails' in tests and 'onNodeWithText("Show details").performClick()' in tests and 'onNodeWithText("Hide details").performClick()' in tests,
    "existing retry and resolution actions remain present": 'onRetryQuestion(log.questionId)' in ui and 'onMarkResolved(log.id)' in ui,
}
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
print(f"Study Log expandable details: {sum(checks.values())}/{len(checks)} checks passed")
if not all(checks.values()):
    raise SystemExit(1)
