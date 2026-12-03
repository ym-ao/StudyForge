# Batch 41.7 — Question format Compose test matrix

All cases below are implemented in `app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt` and execute through the existing `:app:connectedDebugAndroidTest` workflow job. They are **added tests, not locally executed Android results**.

| Question format | Compose test assertion |
|---|---|
| Flashcard | Base card, prompt and Show answer control render |
| MCQ | Options and Check answer control render |
| True/False | True/False choice controls render |
| Multi-select | Multi-answer selection instruction and controls render |
| Cloze | Masked deletion prompt renders |
| Matching | Pair selector controls render |
| Ordering | Ordered items and move controls render |
| Multipart | Saved child-part prompts render |
| Derivation | Interactive derivation step UI renders from structured block |
| Numerical | Verified Numerical Practice template produces an equation prompt |
| Image Occlusion | Region answer fields render and the embedded diagram decodes asynchronously |

## Loading/recovery regressions

- A stalled optional rich-content read must not block the base Flashcard renderer.
- A stalled Multipart-part read must not block the parent prompt.
- Available Multipart parts must render within a 2-second test deadline even while the optional rich-content callback remains suspended (the production optional-content deadline is 8 seconds).
- A failed optional-content read must show a Retry action; retrying with a successful callback must clear the error and recover the question.

The suite contains 15 test methods total: 11 format-rendering tests and 4 loading/recovery tests.
