#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
rules = (root / 'app/src/main/java/com/studyforge/app/data/DerivationRules.kt').read_text()
ui = (root / 'app/src/main/java/com/studyforge/app/ui/StudyContent.kt').read_text()
app = (root / 'app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt').read_text()
tests = (root / 'app/src/test/java/com/studyforge/app/data/DerivationRulesTest.kt').read_text()
checks = {
    'structured editor serializes to existing block format': 'fun serialize(steps: List<Step>)' in rules and 'joinToString("\\n")' in rules,
    'all five derivation fields are serialized': 'step.acceptedAnswers.joinToString(";")' in rules and 'step.hint' in rules,
    'structured editor is available': 'fun DerivationEditor(source: String, onSourceChange: (String) -> Unit)' in ui,
    'editor exposes step title': 'Text("Step ${index + 1}"' in ui and 'Text("Step title")' in ui,
    'editor exposes LaTeX expected equation': 'Expected equation (LaTeX supported)' in ui and 'LatexFormulaView(step.equation)' in ui,
    'editor exposes explanation': 'Explanation (optional)' in ui,
    'editor exposes accepted alternatives': 'Accepted alternatives (separate with ;)' in ui,
    'editor exposes optional hint': 'Optional hint' in ui,
    'editor supports adding steps with 40-step cap': 'Add derivation step (${steps.size}/40)' in ui and 'steps.size < 40' in ui,
    'editor supports removing steps but preserves one': 'steps.size > 1' in ui and 'steps.removeAt(index)' in ui,
    'editor supports moving steps up and down': 'steps.add(index - 1, item)' in ui and 'steps.add(index + 1, item)' in ui,
    'editor writes changes back to content block': 'DerivationEditor(block.text)' in app and 'contentBlocks[blockIndex] = block.copy(text = value.take(20000))' in app,
    'editor retains learner interaction preview': 'DerivationBlock(block.text)' in app,
    'serialization round-trip is tested': 'structuredEditorSerializationRoundTripsAllFiveFieldsAndOrder' in tests,
    'legacy reader compatibility is tested': 'structuredEditorSerializationKeepsLegacyThreeFieldReadersCompatible' in tests,
}
for name, ok in checks.items(): print(('PASS' if ok else 'FAIL') + ': ' + name)
failed = [name for name, ok in checks.items() if not ok]
print(f'{len(checks)-len(failed)}/{len(checks)} checks passed')
if failed: raise SystemExit(1)
