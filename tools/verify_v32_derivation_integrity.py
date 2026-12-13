#!/usr/bin/env python3
"""Source-contract checks for derivation backup and version-history integrity."""
import re
from pathlib import Path
root = Path(__file__).resolve().parents[1]
authoring = (root / 'app/src/main/java/com/studyforge/app/data/QuestionAuthoringRules.kt').read_text()
backup_rules = (root / 'app/src/main/java/com/studyforge/app/data/BackupAdvancedIntegrityRules.kt').read_text()
app = (root / 'app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt').read_text()
version_tests = (root / 'app/src/test/java/com/studyforge/app/data/QuestionVersionRulesTest.kt').read_text()
authoring_tests = (root / 'app/src/test/java/com/studyforge/app/data/QuestionAuthoringRulesTest.kt').read_text()
checks = {
    'imported derivations have a dedicated validator': 'fun validateImportedDerivations(' in authoring,
    'validator treats kind names case-insensitively': 'block.kind.trim().equals("DERIVATION", ignoreCase = true)' in authoring,
    'validator enforces derivation payload size': 'block.text.length > 20000' in authoring,
    'validator uses strict derivation source validation': 'DerivationRules.validateSource(block.text)' in authoring,
    'import tests reject mixed malformed derivation lines': 'importedDerivationsRejectPartiallyMalformedBlocksInsteadOfDroppingLines' in authoring_tests,
    'backup import validates derivations through the centralized preflight before database transaction': 'validateImportedDerivations(blocks)' in backup_rules and app.index('BackupAdvancedIntegrityRules.validateQuestionPayloads(') < app.index('database.withTransaction {', re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+importBackup\s*\(", app).start()),
    'backup import reports affected question id': 'return "Question ${question.id}: $it"' in backup_rules and 'Backup question-payload validation failed:' in app,
    'backup export preserves derivation block text and position': '.put("position", block.position)' in app and '.put("kind", block.kind).put("text", block.text)' in app,
    'version snapshots include content block text and position': '.put("position", b.position).put("kind", b.kind).put("text", b.text)' in (root / 'app/src/main/java/com/studyforge/app/data/QuestionVersionRules.kt').read_text(),
    'version restore test covers all fields and original order': 'derivationVersionSnapshotRestoresEveryFieldAndOriginalStepOrder' in version_tests,
    'import tests cover legacy and current derivation formats': 'importedDerivationsAcceptLegacyAndCurrentFormatsWithoutRewritingPayload' in authoring_tests,
    'import tests reject malformed and oversized derivations': 'importedDerivationsRejectMissingEquationsAndOversizedPayloads' in authoring_tests,
}
for name, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ': ' + name)
failed = [name for name, ok in checks.items() if not ok]
print(f'{len(checks)-len(failed)}/{len(checks)} checks passed')
if failed:
    raise SystemExit(1)
