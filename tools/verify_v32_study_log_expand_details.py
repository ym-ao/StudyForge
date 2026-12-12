#!/usr/bin/env python3
"""Source-contract checks for expandable full Study Log failure details."""
from pathlib import Path
import re
root = Path(__file__).resolve().parents[1]
ui = (root / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (root / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
def test_body(source: str, name: str) -> str:
    """Return one @Test function body, respecting nested braces and strings."""
    match = re.search(r"@Test\s+fun\s+" + re.escape(name) + r"\s*\([^)]*\)\s*\{", source)
    if not match:
        return ""
    opening = source.find("{", match.start())
    depth = 0
    in_string = False
    escaped = False
    for index in range(opening, len(source)):
        char = source[index]
        if in_string:
            if escaped:
                escaped = False
            elif char == "\\":
                escaped = True
            elif char == '"':
                in_string = False
            continue
        if char == '"':
            in_string = True
        elif char == "{":
            depth += 1
        elif char == "}":
            depth -= 1
            if depth == 0:
                return source[opening + 1:index]
    return ""


def node_text_is_clicked(body: str, text: str) -> bool:
    """Accept Compose scrolling/semantics modifiers before performClick()."""
    return bool(re.search(
        r'onNodeWithText\("' + re.escape(text) + r'"\)[^\n]*?\.performClick\(\)',
        body,
    ))


expansion_test = test_body(tests, "studyLogCanExpandAndCollapseFullFailureDetails")
checks = {
    "expansion state is isolated by stable log ID": 'var expandedLogIds by remember { mutableStateOf(emptySet<String>()) }' in ui and 'val detailsExpanded = log.id in expandedLogIds' in ui,
    "details action toggles only its own card": 'onClick = { expandedLogIds = if (detailsExpanded) expandedLogIds - log.id else expandedLogIds + log.id }' in ui,
    "details action exposes expanded and collapsed semantics": 'stateDescription = if (detailsExpanded) "Expanded" else "Collapsed"' in ui,
    "details action has question-specific accessibility text": 'Show full details for question ${log.questionId.take(12)}' in ui and 'Hide full details for question ${log.questionId.take(12)}' in ui,
    "full prompt is available without a line limit": 'Text(log.questionPrompt, style = MaterialTheme.typography.bodyMedium)' in ui,
    "full failure message is available in expanded details": 'Text("Full failure message"' in ui and 'Text(log.message, style = MaterialTheme.typography.bodySmall)' in ui,
    "expanded diagnostics include the full question ID": 'Text("Question ID: ${log.questionId}"' in ui,
    "expanded diagnostics include the failure category": 'Text("Failure category: ${log.failureCategory}"' in ui,
    "Compose regression covers expansion and collapse": (
        bool(expansion_test)
        and node_text_is_clicked(expansion_test, "Show details")
        and node_text_is_clicked(expansion_test, "Hide details")
        and 'onNodeWithText("Full question prompt").assertDoesNotExist()' in expansion_test
        and 'onNodeWithText("Full question prompt").assertExists()' in expansion_test
        and 'onNodeWithText("Full question prompt").assertDoesNotExist()' in expansion_test[expansion_test.find('onNodeWithText("Hide details")'):]
    ),
    "existing retry and resolution actions remain present": 'onRetryQuestion(log.questionId)' in ui and 'onMarkResolved(log.id)' in ui,
}
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
print(f"Study Log expandable details: {sum(checks.values())}/{len(checks)} checks passed")
if not all(checks.values()):
    raise SystemExit(1)
