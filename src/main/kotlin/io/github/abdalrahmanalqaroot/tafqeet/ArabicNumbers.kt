package io.github.abdalrahmanalqaroot.tafqeet

import java.math.BigInteger

public enum class Gender { MASCULINE, FEMININE }

public enum class ArabicCase { NOMINATIVE, OBLIQUE }

private class Scale(val singular: String, val dual: String, val plural: String)

private val SCALES = listOf(
    Scale("ألف", "ألفان", "آلاف"),
    Scale("مليون", "مليونان", "ملايين"),
    Scale("مليار", "ملياران", "مليارات"),
    Scale("تريليون", "تريليونان", "تريليونات"),
    Scale("كوادريليون", "كوادريليونان", "كوادريليونات"),
)

private val UNITS_MASCULINE = arrayOf("", "واحد", "اثنان", "ثلاثة", "أربعة", "خمسة", "ستة", "سبعة", "ثمانية", "تسعة", "عشرة")
private val UNITS_FEMININE = arrayOf("", "واحدة", "اثنتان", "ثلاث", "أربع", "خمس", "ست", "سبع", "ثمان", "تسع", "عشر")
private val TENS_STEMS = arrayOf("", "", "عشر", "ثلاث", "أربع", "خمس", "ست", "سبع", "ثمان", "تسع")
private val HUNDRED_STEMS = arrayOf("", "", "", "ثلاث", "أربع", "خمس", "ست", "سبع", "ثمان", "تسع")
private const val HUNDRED = "مائة"
private const val ZERO = "صفر"
private val THOUSAND: BigInteger = BigInteger.valueOf(1000)
private val MAX_VALUE: BigInteger = THOUSAND.pow(SCALES.size + 1).subtract(BigInteger.ONE)

public object ArabicNumbers {
    public val maxValue: BigInteger get() = MAX_VALUE

    public fun spell(
        value: BigInteger,
        gender: Gender = Gender.MASCULINE,
        case: ArabicCase = ArabicCase.NOMINATIVE,
    ): String {
        val magnitude = value.abs()
        val words = join(clauses(magnitude, gender, case, false))
        return if (value.signum() < 0) "سالب $words" else words
    }

    public fun spell(
        value: Long,
        gender: Gender = Gender.MASCULINE,
        case: ArabicCase = ArabicCase.NOMINATIVE,
    ): String = spell(BigInteger.valueOf(value), gender, case)

    internal fun join(clauses: List<String>): String =
        clauses.mapIndexed { i, c -> if (i == 0) c else "و$c" }.joinToString(" ")

    internal fun clauses(value: BigInteger, gender: Gender, case: ArabicCase, constructTail: Boolean): List<String> {
        require(value.signum() >= 0) { "value must not be negative" }
        require(value <= MAX_VALUE) { "value exceeds $MAX_VALUE" }
        if (value.signum() == 0) return listOf(ZERO)
        val groups = mutableListOf<Int>()
        var rest = value
        while (rest.signum() > 0) {
            val (q, r) = rest.divideAndRemainder(THOUSAND)
            groups += r.toInt()
            rest = q
        }
        val out = mutableListOf<String>()
        for (s in groups.indices.reversed()) {
            val g = groups[s]
            if (g == 0) continue
            val lastGroup = (0 until s).all { groups[it] == 0 }
            if (s == 0) {
                out += belowThousand(g, gender, case, constructTail)
            } else {
                out += scaled(g, SCALES[s - 1], case, constructTail && lastGroup)
            }
        }
        return out
    }

    private fun belowThousand(g: Int, gender: Gender, case: ArabicCase, construct: Boolean): List<String> {
        val hundreds = g / 100
        val low = g % 100
        val out = mutableListOf<String>()
        if (hundreds > 0) out += hundredWord(hundreds, case, construct && low == 0)
        out += belowHundred(low, gender, case)
        return out
    }

    private fun scaled(g: Int, scale: Scale, case: ArabicCase, construct: Boolean): List<String> {
        if (g == 1) return listOf(scale.singular)
        if (g == 2) return listOf(dualScale(scale, case, construct))
        val hundreds = g / 100
        val low = g % 100
        if (low == 1 || low == 2) {
            val head = "${hundredWord(hundreds, case, true)} ${scale.singular}"
            val tail = if (low == 1) scale.singular else dualScale(scale, case, construct)
            return listOf(head, tail)
        }
        val out = mutableListOf<String>()
        if (hundreds > 0) out += hundredWord(hundreds, case, low == 0)
        out += belowHundred(low, Gender.MASCULINE, case)
        val noun = when {
            low in 3..10 -> scale.plural
            low == 0 -> scale.singular
            construct -> scale.singular
            else -> scale.singular + "ا"
        }
        out[out.lastIndex] = out.last() + " " + noun
        return out
    }

    private fun dualScale(scale: Scale, case: ArabicCase, construct: Boolean): String {
        val stem = scale.dual.dropLast(2)
        return when {
            construct -> stem + if (case == ArabicCase.OBLIQUE) "ي" else "ا"
            case == ArabicCase.OBLIQUE -> stem + "ين"
            else -> scale.dual
        }
    }

    private fun hundredWord(hundreds: Int, case: ArabicCase, construct: Boolean): String = when (hundreds) {
        1 -> HUNDRED
        2 -> when {
            construct -> if (case == ArabicCase.OBLIQUE) "مائتي" else "مائتا"
            case == ArabicCase.OBLIQUE -> "مائتين"
            else -> "مائتان"
        }
        else -> HUNDRED_STEMS[hundreds] + HUNDRED
    }

    private fun belowHundred(n: Int, gender: Gender, case: ArabicCase): List<String> {
        val feminine = gender == Gender.FEMININE
        val units = if (feminine) UNITS_FEMININE else UNITS_MASCULINE
        return when {
            n == 0 -> emptyList()
            n == 2 -> listOf(two(feminine, case))
            n <= 10 -> listOf(units[n])
            n <= 19 -> listOf(teen(n - 10, feminine, case))
            else -> {
                val tens = TENS_STEMS[n / 10] + if (case == ArabicCase.OBLIQUE) "ين" else "ون"
                val unit = n % 10
                when (unit) {
                    0 -> listOf(tens)
                    1 -> listOf(if (feminine) "إحدى" else "واحد", tens)
                    2 -> listOf(two(feminine, case), tens)
                    else -> listOf(units[unit], tens)
                }
            }
        }
    }

    private fun two(feminine: Boolean, case: ArabicCase): String {
        val oblique = case == ArabicCase.OBLIQUE
        return if (feminine) (if (oblique) "اثنتين" else "اثنتان") else (if (oblique) "اثنين" else "اثنان")
    }

    private fun teen(unit: Int, feminine: Boolean, case: ArabicCase): String {
        val oblique = case == ArabicCase.OBLIQUE
        return when (unit) {
            1 -> if (feminine) "إحدى عشرة" else "أحد عشر"
            2 -> if (feminine) (if (oblique) "اثنتي عشرة" else "اثنتا عشرة") else (if (oblique) "اثني عشر" else "اثنا عشر")
            else -> if (feminine) "${UNITS_FEMININE[unit]} عشرة" else "${UNITS_MASCULINE[unit]} عشر"
        }
    }
}
