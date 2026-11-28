package com.studyforge.app.data

/** Preflight checks for advanced records in a JSON backup, before any Room transaction begins. */
object BackupAdvancedIntegrityRules {
    fun validate(
        questions: List<QuestionEntity>,
        contentBlocks: List<QuestionContentBlockEntity>,
        questionParts: List<QuestionPartEntity>,
        questionVersions: List<QuestionVersionEntity>
    ): String? {
        fun <T> duplicate(values: List<T>): T? = values.groupingBy { it }.eachCount()
            .entries.firstOrNull { it.value > 1 }?.key

        duplicate(questions.map { it.id })?.let { return "Duplicate question ID: $it" }
        val questionIds = questions.map { it.id }.toSet()

        duplicate(contentBlocks.map { it.id })?.let { return "Duplicate content-block ID: $it" }
        contentBlocks.firstOrNull { it.questionId !in questionIds }?.let {
            return "Content block ${it.id} references missing question ${it.questionId}"
        }
        duplicate(contentBlocks.map { it.questionId to it.position })?.let {
            return "Duplicate content-block position ${it.second} for question ${it.first}"
        }

        duplicate(questionParts.map { it.id })?.let { return "Duplicate question-part ID: $it" }
        questionParts.firstOrNull { it.questionId !in questionIds }?.let {
            return "Question part ${it.id} references missing question ${it.questionId}"
        }
        duplicate(questionParts.map { it.questionId to it.position })?.let {
            return "Duplicate question-part position ${it.second} for question ${it.first}"
        }

        duplicate(questionVersions.map { it.id })?.let { return "Duplicate question-version ID: $it" }
        questionVersions.firstOrNull { it.questionId !in questionIds }?.let {
            return "Question version ${it.id} references missing question ${it.questionId}"
        }
        questionVersions.firstOrNull { it.versionNumber < 1 }?.let {
            return "Question version ${it.id} has an invalid version number"
        }
        duplicate(questionVersions.map { it.questionId to it.versionNumber })?.let {
            return "Duplicate question-version number ${it.second} for question ${it.first}"
        }
        return null
    }
}
