# StudyForge V4 — Product Architecture & Development Specification

**Status:** Approved product direction (planning baseline; not implementation evidence)  
**Baseline:** StudyForge V3.2, Batch 35  
**Date:** November 28, 2026

## 1. Product vision

StudyForge V4 will evolve the existing offline-first learning application into a modular learning platform with separately installable plugins, intelligent document import, OCR-assisted learning content creation and optional AI capabilities.

## 2. Confirmed product decisions

| Requirement | Decision |
|---|---|
| Plugin architecture | Separately installable plugins |
| AI import | Offline processing and optional cloud AI |
| Image Occlusion | Automatic suggestions and manual editing |
| AI question approval | Mandatory individual question review |

These are product requirements for proposed V4 work. They do not describe features already implemented in V3.

## 3. Core architecture

StudyForge Core remains responsible for:
- Question database and library
- FSRS scheduling
- Study and examination engine
- Collections and tags
- Backup and restore
- Plugin lifecycle and permissions

Optional plugins:
- Numerical Lab
- AI Import
- OCR and Document Recognition
- Image Occlusion
- Advanced Analytics
- Advanced Question Formats
- Cloud Synchronization (future)

Each plugin requires its own version and compatibility declaration, installation/update/uninstall lifecycle, explicit permissions, independent settings, defined Core interface, dependency declarations, storage requirements and data ownership rules.

Plugins must not execute arbitrary downloaded code with unrestricted access inside the application. Use signed/versioned packages and a restricted extension interface; isolate execution where necessary. Android delivery/distribution options must be evaluated before implementation rather than assuming arbitrary dynamic code loading is safe or supported.

Disabling or uninstalling a plugin must not silently delete user-created questions or historical records. Plugin-owned data must be preserved or explicitly exported before removal. Plugin failure must not compromise or crash the Core learning engine.

## 4. AI Import

Supported sources include PDF documents, images and screenshots, scanned notes, pasted text, educational documents and diagrams.

**Offline capabilities:** OCR, text extraction, basic document parsing and source-page tracking.  
**Optional cloud capabilities:** semantic understanding, concept identification, question generation, explanations and advanced content transformation.

Both processing paths feed the same validation and review workflow. Ordinary StudyForge learning must not require cloud AI or an AI subscription.

Supported generated formats:
- Flashcards
- MCQs and multi-select
- Cloze
- Matching and Ordering
- Image Occlusion
- Multipart questions
- Step-by-step derivations
- Numerical templates

Original documents and source/page references must be retained where available.

## 5. Intelligent Image Occlusion

The system must support OCR label recognition; text coordinates and confidence; diagram-label detection; automatic mask suggestions; manual mask drawing, resizing and editing; anatomy/science terminology recognition; paragraph understanding; automatic cloze suggestions; manual correction; multiple masks per diagram; and preview before saving.

The system must distinguish diagram labels from paragraph text. Automatic detection is a suggestion, not guaranteed correctness, and must be reviewable and editable.

## 6. Mandatory question approval

Required workflow:

`Generate → Validate → Review → Edit → Approve → Import`

Every generated question requires an individual approval decision. Batch navigation is permitted, but automatic publication without individual review is prohibited. Unapproved questions remain in a temporary import workspace and must not enter the active learning queue. Draft/Unverified status and source references must be retained appropriately.

## 7. Plugin manifest and lifecycle requirements

Each plugin must declare:
- Plugin identifier
- Version
- Minimum compatible Core version
- Permissions
- Dependencies
- Storage requirements
- Data ownership
- Update compatibility

Users control which plugins are installed. Plugin settings are independent. Installation, update, disable and uninstall behavior must be explicit and testable.

## 8. Development roadmap

- **V4.0 — Plugin Foundation:** plugin manager/discovery; separate installation and updates; permissions and compatibility; enable/disable/uninstall; data preservation; dependency management.
- **V4.1 — Offline OCR Foundation:** PDF/image extraction; OCR text and bounding boxes; document page references; local processing and extraction review.
- **V4.2 — Intelligent Image Occlusion:** automatic diagram-label recognition and mask suggestions; manual mask editor; anatomy/science terminology recognition; paragraph-to-cloze suggestions.
- **V4.3 — AI Import Center:** optional cloud AI providers; notes/document understanding; question generation across supported formats; numerical generation with validation; source/page references.
- **V4.4 — Question Review Workspace:** individual review/edit/reject/approve; batch navigation; duplicate detection; Draft/Unverified handling.
- **V4.5 — Advanced Learning Plugins:** improved Matching and Ordering; partial-credit grading; advanced analytics; additional optional learning tools.
- **V4.6 — Plugin Ecosystem:** plugin catalogue; updates; developer documentation; third-party compatibility and security review.

## 9. Compatibility and architectural invariants

- Preserve the existing V3.2 core architecture and existing question formats.
- Preserve FSRS scheduling behavior.
- Preserve Room migration and backup/restore compatibility.
- Avoid unnecessary database migrations.
- Keep offline learning fully functional.
- Plugins must not corrupt the Core database.
- Cloud AI remains optional.
- User data and original source references must be preserved.

Any required schema or backup changes must be justified, versioned, migrated safely and tested against existing data. Do not change protected V3 baseline values as part of planning alone.

## 10. Acceptance principle

No V4 feature is complete merely because its UI or interface exists. Each feature requires implementation evidence, functional tests, integration tests, data-compatibility checks, security/permission tests where relevant, and user-facing acceptance criteria.

## 11. V3 sequencing constraint

Finish V3 acceptance before beginning V4.0 implementation. This specification records approved V4 product direction only; it does not authorize premature V4 coding or imply V3 release readiness.
