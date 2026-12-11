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

    /**
     * Validate semantic format/payload relationships after structural identity checks.
     * Required block/part relationships are enforced only when the corresponding snapshot
     * was completely parsed; partial legacy payloads must not be mistaken for intentional clears.
     */
    fun validateQuestionPayloads(
        questions: List<QuestionEntity>,
        contentBlocks: List<QuestionContentBlockEntity>,
        questionParts: List<QuestionPartEntity>,
        contentBlocksComplete: Boolean,
        questionPartsComplete: Boolean
    ): String? {
        QuestionAuthoringRules.validateBlocks(contentBlocks)?.let { return it }
        QuestionAuthoringRules.validateParts(questionParts)?.let { return it }
        val blocksByQuestion = contentBlocks.groupBy { it.questionId }
        val partsByQuestion = questionParts.groupBy { it.questionId }
        questions.forEach { question ->
            QuestionAuthoringRules.validateImportedSingleChoice(question)?.let { return "Question ${question.id}: $it" }
            QuestionAuthoringRules.validateImportedCloze(question)?.let { return "Question ${question.id}: $it" }
            QuestionAuthoringRules.validateImportedMultiSelect(question)?.let { return "Question ${question.id}: $it" }
            QuestionAuthoringRules.validateImportedMatchingOrdering(question)?.let { return "Question ${question.id}: $it" }
            val blocks = blocksByQuestion[question.id].orEmpty()
            QuestionAuthoringRules.validateImportedDerivations(blocks)?.let { return "Question ${question.id}: $it" }
            if (contentBlocksComplete) {
                QuestionAuthoringRules.validateImportedDerivationQuestion(question, blocks)?.let { return "Question ${question.id}: $it" }
                QuestionAuthoringRules.validateImportedNumerical(question, blocks)?.let { return "Question ${question.id}: $it" }
                QuestionAuthoringRules.validateImportedImageOcclusion(question, blocks)?.let { return "Question ${question.id}: $it" }
            }
            if (questionPartsComplete) {
                QuestionAuthoringRules.validateImportedMultipart(question, partsByQuestion[question.id].orEmpty())?.let { return "Question ${question.id}: $it" }
            }
        }
        return null
    }

}
