package io.github.abdalrahmanalqaroot.tafqeet

import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode

public class TafqeetOptions(
    public val invoicePhrasing: Boolean = false,
    public val rounding: RoundingMode = RoundingMode.HALF_UP,
    public val case: ArabicCase = ArabicCase.NOMINATIVE,
    public val includeAdjective: Boolean = true,
    public val negativePrefix: String = "سالب",
    public val jordanFils: Boolean = false,
    public val invoicePrefix: String = "فقط",
    public val invoiceSuffix: String = "لا غير",
)

public object Tafqeet {
    private val HUNDRED: BigInteger = BigInteger.valueOf(100)

    public fun convert(amount: BigDecimal, requested: ArabicCurrency, options: TafqeetOptions = TafqeetOptions()): String {
        val currency = if (options.jordanFils && requested.code == "JOD") Currencies.JOD_FILS else requested
        val rounded = amount.setScale(currency.decimals, options.rounding)
        val unscaled = rounded.abs().unscaledValue()
        val (main, sub) = unscaled.divideAndRemainder(BigInteger.TEN.pow(currency.decimals))
        val adjective = if (options.includeAdjective) currency.adjective else null
        val parts = mutableListOf<String>()
        if (main.signum() > 0) parts += quantity(main, currency.main, adjective, options.case)
        if (sub.signum() > 0) parts += quantity(sub, currency.sub, null, options.case)
        var text = when {
            parts.isEmpty() -> listOfNotNull("صفر", currency.main.singular, adjective).joinToString(" ")
            else -> parts.joinToString(" و")
        }
        if (rounded.signum() < 0) text = "${options.negativePrefix} $text"
        return if (options.invoicePhrasing) "${options.invoicePrefix} $text ${options.invoiceSuffix}" else text
    }

    public fun convert(amount: String, currency: ArabicCurrency, options: TafqeetOptions = TafqeetOptions()): String =
        convert(BigDecimal(amount.trim()), currency, options)

    public fun convert(amount: Long, currency: ArabicCurrency, options: TafqeetOptions = TafqeetOptions()): String =
        convert(BigDecimal.valueOf(amount), currency, options)

    internal fun quantity(n: BigInteger, unit: CurrencyUnit, adjective: String?, case: ArabicCase): String {
        val oblique = case == ArabicCase.OBLIQUE
        if (n == BigInteger.ONE) {
            val one = if (unit.gender == Gender.FEMININE) "واحدة" else "واحد"
            return listOfNotNull(unit.singular, adjective, one).joinToString(" ")
        }
        if (n == BigInteger.TWO) {
            val adj = adjective?.let { it + if (oblique) "ين" else "ان" }
            return listOfNotNull(unit.dualFor(case), adj).joinToString(" ")
        }
        val low = n.mod(HUNDRED).toInt()
        if (low == 1 || low == 2) {
            val head = quantity(n - BigInteger.valueOf(low.toLong()), unit, adjective, case)
            return head + " و" + ArabicNumbers.spell(low.toLong(), unit.gender, case)
        }
        val numeral = ArabicNumbers.join(ArabicNumbers.clauses(n, unit.gender, case, true))
        val noun: String
        val adj: String?
        when {
            low in 3..10 -> {
                noun = unit.plural
                adj = adjective?.plus("ة")
            }
            low == 0 -> {
                noun = unit.singular
                adj = adjective
            }
            else -> {
                noun = unit.accusativeSingular()
                adj = adjective?.plus("ا")
            }
        }
        return listOfNotNull(numeral, noun, adj).joinToString(" ")
    }
}
