package com.studyforge.app.data

import org.json.JSONArray
import org.json.JSONObject
import java.math.BigDecimal

/** Stable, self-contained history representation for generated Numerical Exam attempts. */
object ExamAttemptHistoryRules {
    const val SNAPSHOT_VERSION = 1

    /**
     * Persist the exact generated values and grading context shown during the attempt.
     * The question/template may be edited or deleted later, so history must not depend on
     * regenerating a variant from the current Library row.
     */
    fun numericalAttemptSnapshot(
        template: NumericalTemplateEngine.Template,
        variant: NumericalTemplateEngine.Variant,
        multipleChoice: NumericalTemplateEngine.MultipleChoiceVariant?
    ): JSONObject {
        require(template.id.isNotBlank() && template.version > 0 &&
            template.decimalPlaces in 0..10 && template.significantFigures in 0..10) {
            "Numerical attempt template metadata is invalid."
        }
        require(variant.templateId == template.id) { "Numerical attempt template identity mismatch." }
        require(variant.templateVersion == template.version) { "Numerical attempt template version mismatch." }
        require(variant.prompt.isNotBlank() && variant.answerUnit == template.answerUnit) {
            "Numerical attempt prompt or answer unit does not match the template."
        }
        require(variant.values.keys == template.variables.map { it.name }.toSet() &&
            variant.values.size <= 32 && variant.values.keys.all { it.matches(Regex("[A-Za-z][A-Za-z0-9_]{0,31}")) }) {
            "Numerical attempt values must match the template's declared variables."
        }
        require(variant.values.values.all(Double::isFinite) && variant.answer.isFinite()) {
            "Numerical attempt values must be finite."
        }
        require(template.absoluteTolerance.isFinite() && template.absoluteTolerance >= 0.0 &&
            template.relativeTolerance.isFinite() && template.relativeTolerance in 0.0..1.0) {
            "Numerical attempt tolerances must be finite and within the supported range."
        }
        if (multipleChoice != null) {
            require(multipleChoice.question == variant) {
                "Numerical choices must belong to the exact saved attempt variant."
            }
            val labels = multipleChoice.options.map { it.label.trim().lowercase() }
            val values = multipleChoice.options.map { it.value }
            require(multipleChoice.options.size in 2..6 &&
                multipleChoice.options.all { it.label.isNotBlank() && it.value.isFinite() } &&
                labels.distinct().size == labels.size && values.distinct().size == values.size &&
                multipleChoice.options.count { it.isCorrect } == 1 &&
                multipleChoice.correctIndex in multipleChoice.options.indices && multipleChoice.options[multipleChoice.correctIndex].isCorrect) {
                "Generated Numerical choices must contain 2–6 distinct finite options and exactly one correctly indexed answer."
            }
        }
        val answerDisplay = NumericalTemplateEngine.format(
            variant.answer, template.decimalPlaces, template.significantFigures
        ) + variant.answerUnit.let { if (it.isBlank()) "" else " $it" }
        return JSONObject()
            .put("snapshotVersion", SNAPSHOT_VERSION)
            .put("templateId", variant.templateId)
            .put("templateVersion", variant.templateVersion)
            .put("seed", variant.seed)
            .put("values", JSONObject().apply {
                variant.values.toSortedMap().forEach { (name, value) -> put(name, value) }
            })
            .put("answerValue", variant.answer)
            .put("answerDisplay", answerDisplay)
            .put("answerUnit", variant.answerUnit)
            .put("prompt", variant.prompt)
            .put("explanation", variant.explanation)
            .put("absoluteTolerance", template.absoluteTolerance)
            .put("relativeTolerance", template.relativeTolerance)
            .put("decimalPlaces", template.decimalPlaces)
            .put("significantFigures", template.significantFigures)
            .put("choices", JSONArray().apply {
                multipleChoice?.options?.forEach { option ->
                    put(JSONObject().put("label", option.label).put("value", option.value).put("correct", option.isCorrect))
                }
            })
    }

    /** Strict structural check for new snapshots; legacy rows remain readable without it. */
    fun isValidNumericalAttemptSnapshot(snapshot: JSONObject?): Boolean {
        if (snapshot == null) return false

        fun exactLong(value: Any?): Long? {
            if (value !is Number) return null
            return runCatching { BigDecimal(value.toString()).longValueExact() }.getOrNull()
        }
        fun finiteNumber(value: Any?): Boolean = value is Number && value.toDouble().isFinite()

        val version = snapshot.opt("snapshotVersion")
        val templateVersion = snapshot.opt("templateVersion")
        val seed = snapshot.opt("seed")
        val templateId = snapshot.opt("templateId")
        val values = snapshot.optJSONObject("values") ?: return false
        val choices = snapshot.optJSONArray("choices") ?: return false
        val prompt = snapshot.opt("prompt")
        val explanation = snapshot.opt("explanation")
        val answerDisplay = snapshot.opt("answerDisplay")
        val answerUnit = snapshot.opt("answerUnit")
        val decimalPlaces = snapshot.opt("decimalPlaces")
        val significantFigures = snapshot.opt("significantFigures")
        val absoluteTolerance = snapshot.opt("absoluteTolerance")
        val relativeTolerance = snapshot.opt("relativeTolerance")

        val valuesValid = values.length() <= 32 && values.keys().asSequence().all { key ->
            key.matches(Regex("[A-Za-z][A-Za-z0-9_]{0,31}")) && finiteNumber(values.opt(key))
        }
        val choiceRows = (0 until choices.length()).map { choices.optJSONObject(it) }
        val labels = choiceRows.map { it?.opt("label") as? String }
        val choiceValues = choiceRows.map { it?.opt("value") }
        val correctFlags = choiceRows.map { it?.opt("correct") }
        val choicesValid = if (choices.length() == 0) {
            true // Numeric-entry attempts deliberately have no generated MCQ options.
        } else {
            choices.length() in 2..6 &&
                choiceRows.all { it != null } &&
                labels.all { !it.isNullOrBlank() } &&
                labels.filterNotNull().map { it.trim().lowercase() }.distinct().size == labels.size &&
                choiceValues.all(::finiteNumber) &&
                choiceValues.map { (it as Number).toDouble() }.distinct().size == choiceValues.size &&
                correctFlags.all { it is Boolean } &&
                correctFlags.count { it == true } == 1
        }
        val absolute = (absoluteTolerance as? Number)?.toDouble() ?: Double.NaN
        val relative = (relativeTolerance as? Number)?.toDouble() ?: Double.NaN
        val templateVersionValue = exactLong(templateVersion)
        val templateVersionValid = templateVersionValue != null && templateVersionValue in 1L..Int.MAX_VALUE.toLong()
        val seedValid = exactLong(seed) != null
        val decimalPlacesValue = exactLong(decimalPlaces)
        val significantFiguresValue = exactLong(significantFigures)

        return version is Number && version.toDouble() == SNAPSHOT_VERSION.toDouble() &&
            templateId is String && templateId.isNotBlank() &&
            templateVersionValid && seedValid &&
            finiteNumber(snapshot.opt("answerValue")) &&
            answerDisplay is String && answerDisplay.isNotBlank() &&
            answerUnit is String && prompt is String && prompt.isNotBlank() &&
            explanation is String &&
            absolute.isFinite() && absolute >= 0.0 &&
            relative.isFinite() && relative in 0.0..1.0 &&
            decimalPlacesValue != null && decimalPlacesValue in 0L..10L &&
            significantFiguresValue != null && significantFiguresValue in 0L..10L &&
            valuesValid && choicesValid
    }
}
