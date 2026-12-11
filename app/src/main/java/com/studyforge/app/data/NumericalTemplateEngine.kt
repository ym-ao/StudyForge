package com.studyforge.app.data

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Random
import kotlin.math.abs
import kotlin.math.pow

/** Pure, deterministic numerical-template primitives. Expressions are parsed; never evaluated as code. */
object NumericalTemplateEngine {
    const val CURRENT_TEMPLATE_VERSION = 1

    data class Variable(
        val name: String,
        val minimum: Double,
        val maximum: Double,
        val decimals: Int = 0,
        val unit: String = ""
    )

    data class Template(
        val id: String,
        val version: Int = CURRENT_TEMPLATE_VERSION,
        val prompt: String,
        val explanation: String = "",
        val variables: List<Variable>,
        val constraints: List<String> = emptyList(),
        val answerExpression: String,
        val answerUnit: String = "",
        val absoluteTolerance: Double = 0.0,
        val relativeTolerance: Double = 0.0,
        val decimalPlaces: Int = 2,
        val significantFigures: Int = 0,
        val acceptedEquivalentExpressions: List<String> = emptyList(),
        val authoringStatus: String = "DRAFT"
    )

    data class Variant(
        val templateId: String,
        val templateVersion: Int,
        val seed: Long,
        val values: Map<String, Double>,
        val answer: Double,
        val prompt: String,
        val explanation: String,
        val answerUnit: String
    )

    data class MultipleChoiceOption(val value: Double, val label: String, val isCorrect: Boolean)
    data class MultipleChoiceVariant(val question: Variant, val options: List<MultipleChoiceOption>, val correctIndex: Int)

    data class Validation(val errors: List<String>) { val valid: Boolean get() = errors.isEmpty() }

    fun validate(template: Template): Validation {
        val errors = mutableListOf<String>()
        if (template.id.isBlank()) errors += "Template ID is required."
        if (template.version <= 0) errors += "Template version must be positive."
        if (template.authoringStatus !in setOf("DRAFT", "VERIFIED")) errors += "Template status must be Draft or Verified."
        if (template.prompt.isBlank()) errors += "Prompt template is required."
        if (template.answerExpression.isBlank()) errors += "Answer formula is required."
        if (template.variables.size > 32) errors += "A template may define at most 32 variables."
        val names = mutableSetOf<String>()
        template.variables.forEach { v ->
            if (!v.name.matches(Regex("[A-Za-z][A-Za-z0-9_]{0,31}"))) errors += "Invalid variable name '${v.name}'."
            if (!names.add(v.name)) errors += "Duplicate variable '${v.name}'."
            if (!v.minimum.isFinite() || !v.maximum.isFinite() || v.minimum > v.maximum) errors += "Variable '${v.name}' has invalid bounds."
            if (v.decimals !in 0..8) errors += "Variable '${v.name}' decimal places must be between 0 and 8."
            if (!UnitRegistry.isSupported(v.unit)) errors += "Unsupported variable unit '${v.unit}'."
        }
        if (!UnitRegistry.isSupported(template.answerUnit)) errors += "Unsupported answer unit '${template.answerUnit}'."
        if (!template.absoluteTolerance.isFinite() || template.absoluteTolerance < 0.0) errors += "Absolute tolerance must be finite and non-negative."
        if (!template.relativeTolerance.isFinite() || template.relativeTolerance !in 0.0..1.0) errors += "Relative tolerance must be between 0 and 1."
        if (template.decimalPlaces !in 0..10) errors += "Decimal places must be between 0 and 10."
        if (template.significantFigures !in 0..10) errors += "Significant figures must be between 0 and 10."
        val known = names
        (listOf(template.answerExpression) + template.constraints + template.acceptedEquivalentExpressions).forEach { expression ->
            try {
                val refs = Expression.references(expression)
                val unknown = refs - known - setOf("pi", "e")
                if (unknown.isNotEmpty()) errors += "Unknown variable(s): ${unknown.sorted().joinToString()}"
                Expression.evaluate(expression, emptyMap(), allowMissing = true)
            } catch (e: IllegalArgumentException) { errors += (e.message ?: "Invalid expression.") }
        }
        return Validation(errors.distinct())
    }

    fun generate(template: Template, seed: Long): Result<Variant> = runCatching {
        val validation = validate(template)
        require(validation.valid) { validation.errors.joinToString(" ") }
        val random = Random(seed)
        val values = linkedMapOf<String, Double>()
        template.variables.forEach { variable ->
            val raw = if (variable.minimum == variable.maximum) variable.minimum else
                variable.minimum + random.nextDouble() * (variable.maximum - variable.minimum)
            val scale = 10.0.pow(variable.decimals)
            val rounded = kotlin.math.round(raw * scale) / scale
            require(rounded.isFinite()) { "Generated value for '${variable.name}' overflowed." }
            values[variable.name] = rounded
        }
        template.constraints.forEachIndexed { index, constraint ->
            require(Expression.evaluate(constraint, values) != 0.0) { "Generated variant violates constraint ${index + 1}." }
        }
        val answer = Expression.evaluate(template.answerExpression, values)
        require(answer.isFinite()) { "Answer formula produced a non-finite result." }
        val rendered = template.variables.associate { variable ->
            variable.name to (format(values.getValue(variable.name), variable.decimals, 0) + variable.unit.let { if (it.isBlank()) "" else " $it" })
        }
        Variant(template.id, template.version, seed, values.toMap(), answer,
            substitute(template.prompt, rendered), substitute(template.explanation, rendered), template.answerUnit)
    }

    fun isCorrect(template: Template, variant: Variant, response: String, responseUnit: String = ""): Boolean {
        if (response.isBlank()) return false
        val parsed = parseNumber(response) ?: return false
        // Prefer an explicitly supplied unit; otherwise honor a unit embedded in the response.
        // Fall back to the template unit only when the learner supplied no unit at all.
        val suppliedUnit = responseUnit.ifBlank { parsed.second }
        val converted = UnitRegistry.convert(parsed.first, suppliedUnit.ifBlank { template.answerUnit }, template.answerUnit) ?: return false
        val allowed = maxOf(template.absoluteTolerance, abs(variant.answer) * template.relativeTolerance)
        if (abs(converted - variant.answer) <= allowed) return true
        return template.acceptedEquivalentExpressions.any { expression ->
            val equivalent = runCatching { Expression.evaluate(expression, variant.values) }.getOrNull()
            equivalent != null && abs(converted - equivalent) <= allowed
        }
    }

    /** Builds a reproducible MCQ set. Values share the answer unit and formatted labels must be unique. */
    fun generateMultipleChoice(
        template: Template,
        seed: Long,
        optionCount: Int = 4
    ): Result<MultipleChoiceVariant> = runCatching {
        require(optionCount in 2..6) { "MCQ option count must be between 2 and 6." }
        val question = generate(template, seed).getOrThrow()
        val tolerance = maxOf(template.absoluteTolerance, abs(question.answer) * template.relativeTolerance)
        val decimals = template.decimalPlaces
        val distractorCount = optionCount - 1
        var distractors: List<Double>? = null
        // Retry with independent deterministic streams when rounded labels collide.
        for (attempt in 0 until 32) {
            val candidates = deterministicDistractors(question.answer, seed + attempt * 104729L, distractorCount, tolerance)
            val labels = (candidates + question.answer).map { format(it, decimals, template.significantFigures) }
            if (labels.toSet().size == labels.size && candidates.all { abs(it - question.answer) > tolerance }) {
                distractors = candidates
                break
            }
        }
        val selected = requireNotNull(distractors) { "Could not create distinct formatted MCQ choices." }
        val unitSuffix = template.answerUnit.let { if (it.isBlank()) "" else " $it" }
        val options = (selected.map { MultipleChoiceOption(it, format(it, decimals, template.significantFigures) + unitSuffix, false) } +
            MultipleChoiceOption(question.answer, format(question.answer, decimals, template.significantFigures) + unitSuffix, true))
            .shuffled(kotlin.random.Random(seed xor 0x4D43515F53464F52L))
        MultipleChoiceVariant(question, options, options.indexOfFirst { it.isCorrect })
    }

    fun format(value: Double, decimalPlaces: Int, significantFigures: Int): String {
        require(value.isFinite()) { "Cannot format a non-finite number." }
        val rounded = if (significantFigures > 0 && value != 0.0) {
            val decimalScale = significantFigures - 1 - kotlin.math.floor(kotlin.math.log10(abs(value))).toInt()
            BigDecimal.valueOf(value).setScale(decimalScale, RoundingMode.HALF_UP)
        } else {
            BigDecimal.valueOf(value).setScale(decimalPlaces.coerceIn(0, 10), RoundingMode.HALF_UP)
        }
        // Decimal-place settings are a display precision, not only a rounding cap.
        // Keep trailing zeroes so the value shown in practice and persisted in history
        // retains the exact configured precision (for example, 12.00 rather than 12).
        return rounded.toPlainString()
    }

    fun deterministicDistractors(answer: Double, seed: Long, count: Int = 3, tolerance: Double = 0.0): List<Double> {
        require(answer.isFinite() && tolerance.isFinite() && tolerance >= 0.0)
        require(count in 1..8)
        val random = Random(seed xor 0x5DEECE66DL)
        val result = linkedSetOf<Double>()
        var attempts = 0
        while (result.size < count && attempts++ < count * 100) {
            // Keep a variable magnitude even for answers near zero. A fixed 1.0 floor
            // collapses every candidate to answer ± 1 and makes 3+ distractors impossible.
            // The 2.1× tolerance floor guarantees candidates remain outside the grading band.
            val scale = maxOf(abs(answer), tolerance * 2.1, 1.0)
            val magnitude = scale * (0.5 + random.nextDouble())
            val sign = if (random.nextBoolean()) 1.0 else -1.0
            val candidate = answer + sign * magnitude
            if (candidate.isFinite() && abs(candidate - answer) > tolerance) result += candidate
        }
        require(result.size == count) { "Could not generate enough distinct distractors." }
        return result.toList()
    }

    private fun substitute(source: String, values: Map<String, String>): String =
        Regex("\\{([A-Za-z][A-Za-z0-9_]*)\\}").replace(source) { match -> values[match.groupValues[1]] ?: match.value }

    private fun parseNumber(raw: String): Pair<Double, String>? {
        val match = Regex("^\\s*([+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)(?:[eE][+-]?\\d+)?)\\s*(.*?)\\s*$").matchEntire(raw) ?: return null
        val value = match.groupValues[1].toDoubleOrNull()?.takeIf { it.isFinite() } ?: return null
        return value to match.groupValues[2].trim()
    }

    private object UnitRegistry {
        private data class Unit(val dimension: String, val factor: Double)

        // Factors convert to the SI base unit for each dimension. SI symbols are case-sensitive
        // (mJ != MJ, mW != MW); word aliases are accepted in lowercase. Temperature is
        // deliberately Kelvin-only because Celsius/Fahrenheit require affine offsets.
        private val units = mapOf(
            "" to Unit("scalar", 1.0),
            // Length
            "m" to Unit("length", 1.0), "meter" to Unit("length", 1.0), "metre" to Unit("length", 1.0),
            "cm" to Unit("length", .01), "mm" to Unit("length", .001), "km" to Unit("length", 1000.0),
            "um" to Unit("length", 1e-6), "µm" to Unit("length", 1e-6), "μm" to Unit("length", 1e-6),
            "nm" to Unit("length", 1e-9),
            // Time and mass
            "s" to Unit("time", 1.0), "sec" to Unit("time", 1.0), "ms" to Unit("time", .001),
            "min" to Unit("time", 60.0), "h" to Unit("time", 3600.0), "hr" to Unit("time", 3600.0),
            "kg" to Unit("mass", 1.0), "g" to Unit("mass", .001), "mg" to Unit("mass", .000001),
            // Area, volume and density
            "m^2" to Unit("area", 1.0), "cm^2" to Unit("area", 1e-4), "mm^2" to Unit("area", 1e-6),
            "km^2" to Unit("area", 1e6),
            "m^3" to Unit("volume", 1.0), "cm^3" to Unit("volume", 1e-6), "mm^3" to Unit("volume", 1e-9),
            "l" to Unit("volume", .001), "L" to Unit("volume", .001),
            "liter" to Unit("volume", .001), "litre" to Unit("volume", .001), "ml" to Unit("volume", 1e-6),
            "kg/m^3" to Unit("density", 1.0), "g/cm^3" to Unit("density", 1000.0),
            // Temperature and speed/acceleration
            "K" to Unit("temperature", 1.0), "k" to Unit("temperature", 1.0),
            "m/s" to Unit("speed", 1.0), "km/h" to Unit("speed", 1000.0 / 3600.0),
            "m/h" to Unit("speed", 1.0 / 3600.0), "cm/s" to Unit("speed", 0.01), "km/s" to Unit("speed", 1000.0),
            "m/s^2" to Unit("acceleration", 1.0), "cm/s^2" to Unit("acceleration", .01),
            // Force, work/energy, power and pressure
            "N" to Unit("force", 1.0), "newton" to Unit("force", 1.0),
            "kN" to Unit("force", 1000.0), "mN" to Unit("force", .001),
            "J" to Unit("energy", 1.0), "j" to Unit("energy", 1.0), "joule" to Unit("energy", 1.0),
            "kJ" to Unit("energy", 1000.0), "kj" to Unit("energy", 1000.0),
            "mJ" to Unit("energy", .001), "MJ" to Unit("energy", 1e6),
            "eV" to Unit("energy", 1.602176634e-19), "MeV" to Unit("energy", 1.602176634e-13),
            "cal" to Unit("energy", 4.184), "megajoule" to Unit("energy", 1e6),
            "W" to Unit("power", 1.0), "watt" to Unit("power", 1.0), "kW" to Unit("power", 1000.0),
            "mW" to Unit("power", .001), "MW" to Unit("power", 1e6),
            "Pa" to Unit("pressure", 1.0), "pa" to Unit("pressure", 1.0), "pascal" to Unit("pressure", 1.0),
            "kPa" to Unit("pressure", 1000.0), "kpa" to Unit("pressure", 1000.0), "MPa" to Unit("pressure", 1e6),
            "bar" to Unit("pressure", 100000.0), "atm" to Unit("pressure", 101325.0),
            "mmHg" to Unit("pressure", 133.322387415),
            // Electricity and magnetism
            "C" to Unit("charge", 1.0), "coulomb" to Unit("charge", 1.0),
            "mC" to Unit("charge", .001), "µC" to Unit("charge", 1e-6), "μC" to Unit("charge", 1e-6),
            "nC" to Unit("charge", 1e-9),
            "V" to Unit("voltage", 1.0), "volt" to Unit("voltage", 1.0),
            "kV" to Unit("voltage", 1000.0), "mV" to Unit("voltage", .001),
            "ohm" to Unit("resistance", 1.0), "Ω" to Unit("resistance", 1.0),
            "kΩ" to Unit("resistance", 1000.0), "mΩ" to Unit("resistance", .001),
            "Hz" to Unit("frequency", 1.0), "hertz" to Unit("frequency", 1.0),
            "kHz" to Unit("frequency", 1000.0), "MHz" to Unit("frequency", 1e6),
            "T" to Unit("magnetic-field", 1.0), "mT" to Unit("magnetic-field", .001),
            "µT" to Unit("magnetic-field", 1e-6), "μT" to Unit("magnetic-field", 1e-6),
            "Wb" to Unit("magnetic-flux", 1.0), "mWb" to Unit("magnetic-flux", .001),
            "F" to Unit("capacitance", 1.0), "µF" to Unit("capacitance", 1e-6),
            "μF" to Unit("capacitance", 1e-6), "nF" to Unit("capacitance", 1e-9),
            // Angles
            "rad" to Unit("angle", 1.0), "radian" to Unit("angle", 1.0),
            "deg" to Unit("angle", Math.PI / 180.0), "degree" to Unit("angle", Math.PI / 180.0), "°" to Unit("angle", Math.PI / 180.0)
        )

        private fun normalize(unit: String): String = unit.trim()
            .replace("²", "^2").replace("³", "^3").replace("·", "*")
            .replace("μ", "µ").replace(" ", "")

        private fun find(unit: String): Unit? = units[normalize(unit)]

        fun isSupported(unit: String) = find(unit) != null

        fun convert(value: Double, from: String, to: String): Double? {
            if (!value.isFinite()) return null
            val a = find(from) ?: return null
            val b = find(to) ?: return null
            if (a.dimension != b.dimension) return null
            return (value * a.factor / b.factor).takeIf { it.isFinite() }
        }
    }

    /** Recursive-descent arithmetic parser. Whitelisted operators only; no function calls or property access. */
    private object Expression {
        private class Parser(private val source: String, private val variables: Map<String, Double>, private val allowMissing: Boolean) {
            private var index = 0
            fun parse(): Double {
                val value = comparison()
                whitespace()
                require(index == source.length) { "Unexpected token at position $index." }
                return value
            }
            private fun comparison(): Double {
                val left = expression()
                whitespace()
                return when {
                    takePair('<', '=') -> if (left <= expression()) 1.0 else 0.0
                    takePair('>', '=') -> if (left >= expression()) 1.0 else 0.0
                    takePair('=', '=') -> if (left == expression()) 1.0 else 0.0
                    takePair('!', '=') -> if (left != expression()) 1.0 else 0.0
                    take('<') -> if (left < expression()) 1.0 else 0.0
                    take('>') -> if (left > expression()) 1.0 else 0.0
                    else -> left
                }
            }
            private fun expression(): Double {
                var value = term()
                while (true) { whitespace(); value = when { take('+') -> value + term(); take('-') -> value - term(); else -> return finite(value) } }
            }
            private fun term(): Double {
                var value = unary()
                while (true) { whitespace(); value = when { take('*') -> value * unary(); take('/') -> { val divisor = unary(); require(divisor != 0.0) { "Division by zero." }; value / divisor }; else -> return finite(value) } }
            }
            // Exponentiation binds more tightly than a leading sign and remains right-associative:
            // -2^2 = -(2^2), 2^-2 = 2^(-2), and 2^3^2 = 2^(3^2).
            private fun unary(): Double {
                whitespace()
                return when {
                    take('+') -> unary()
                    take('-') -> -unary()
                    else -> power()
                }
            }
            private fun power(): Double {
                var value = primary()
                whitespace()
                if (take('^')) value = value.pow(unary())
                return finite(value)
            }
            private fun primary(): Double {
                whitespace()
                return if (take('(')) comparison().also {
                    whitespace()
                    require(take(')')) { "Missing closing parenthesis." }
                } else atom()
            }
            private fun atom(): Double {
                whitespace()
                require(index < source.length) { "Expected a number or variable at position $index." }
                val startsNumber = source[index].isDigit() || source[index] == '.'
                if (startsNumber) {
                    val start = index
                    var digits = 0
                    while (index < source.length && source[index].isDigit()) { index++; digits++ }
                    if (take('.')) while (index < source.length && source[index].isDigit()) { index++; digits++ }
                    require(digits > 0) { "Expected digits in numeric literal at position $start." }
                    if (index < source.length && (source[index] == 'e' || source[index] == 'E')) {
                        val exponentStart = index++
                        if (index < source.length && (source[index] == '+' || source[index] == '-')) index++
                        val exponentDigitsStart = index
                        while (index < source.length && source[index].isDigit()) index++
                        require(index > exponentDigitsStart) { "Scientific notation requires exponent digits at position $exponentStart." }
                    }
                    val number = source.substring(start, index).toDoubleOrNull()
                        ?: throw IllegalArgumentException("Invalid numeric literal at position $start.")
                    return finite(number)
                }
                val start = index
                while (index < source.length && (source[index].isLetterOrDigit() || source[index] == '_')) index++
                require(index > start) { "Expected a number or variable at position $index." }
                val token = source.substring(start, index)
                return when (token) {
                    "pi" -> Math.PI
                    "e" -> Math.E
                    else -> variables[token] ?: if (allowMissing) 1.0 else throw IllegalArgumentException("Unknown variable '$token'.")
                }
            }
            private fun finite(value: Double): Double { require(value.isFinite()) { "Expression overflowed or produced a non-finite result." }; return value }
            private fun whitespace() { while (index < source.length && source[index].isWhitespace()) index++ }
            private fun take(char: Char): Boolean { if (index < source.length && source[index] == char) { index++; return true }; return false }
            private fun takePair(first: Char, second: Char): Boolean { if (index + 1 < source.length && source[index] == first && source[index + 1] == second) { index += 2; return true }; return false }
        }
        fun evaluate(expression: String, variables: Map<String, Double>, allowMissing: Boolean = false): Double = Parser(expression, variables, allowMissing).parse()
        fun references(expression: String): Set<String> = Regex("(?<![0-9.])[A-Za-z][A-Za-z0-9_]*").findAll(expression).map { it.value }.toSet()
    }
}
