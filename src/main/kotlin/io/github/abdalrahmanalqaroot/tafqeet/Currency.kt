package io.github.abdalrahmanalqaroot.tafqeet

public class CurrencyUnit(
    public val singular: String,
    public val dual: String,
    public val plural: String,
    public val gender: Gender = Gender.MASCULINE,
) {
    internal fun dualFor(case: ArabicCase): String =
        if (case == ArabicCase.OBLIQUE) dual.dropLast(2) + "ين" else dual

    internal fun accusativeSingular(): String = if (singular.endsWith("ة")) singular else singular + "ا"
}

public class ArabicCurrency(
    public val code: String,
    public val main: CurrencyUnit,
    public val sub: CurrencyUnit,
    public val decimals: Int,
    public val adjective: String? = null,
) {
    init {
        require(decimals >= 0) { "decimals must not be negative" }
    }
}

public object Currencies {
    private val riyal = CurrencyUnit("ريال", "ريالان", "ريالات")
    private val dinar = CurrencyUnit("دينار", "ديناران", "دنانير")
    private val dirham = CurrencyUnit("درهم", "درهمان", "دراهم")
    private val fils = CurrencyUnit("فلس", "فلسان", "فلوس")
    private val halala = CurrencyUnit("هللة", "هللتان", "هللات", Gender.FEMININE)
    private val baisa = CurrencyUnit("بيسة", "بيستان", "بيسات", Gender.FEMININE)
    private val qirsh = CurrencyUnit("قرش", "قرشان", "قروش")
    private val cent = CurrencyUnit("سنت", "سنتان", "سنتات")

    public val SAR: ArabicCurrency = ArabicCurrency("SAR", riyal, halala, 2, "سعودي")
    public val AED: ArabicCurrency = ArabicCurrency("AED", dirham, fils, 2, "إماراتي")
    public val QAR: ArabicCurrency = ArabicCurrency("QAR", riyal, dirham, 2, "قطري")
    public val KWD: ArabicCurrency = ArabicCurrency("KWD", dinar, fils, 3, "كويتي")
    public val BHD: ArabicCurrency = ArabicCurrency("BHD", dinar, fils, 3, "بحريني")
    public val OMR: ArabicCurrency = ArabicCurrency("OMR", riyal, baisa, 3, "عماني")
    public val JOD: ArabicCurrency = ArabicCurrency("JOD", dinar, qirsh, 2, "أردني")
    public val JOD_FILS: ArabicCurrency = ArabicCurrency("JOD", dinar, fils, 3, "أردني")
    public val EGP: ArabicCurrency = ArabicCurrency("EGP", CurrencyUnit("جنيه", "جنيهان", "جنيهات"), qirsh, 2, "مصري")
    public val USD: ArabicCurrency = ArabicCurrency("USD", CurrencyUnit("دولار", "دولاران", "دولارات"), cent, 2, "أمريكي")

    public val all: List<ArabicCurrency> = listOf(SAR, AED, QAR, KWD, BHD, OMR, JOD, EGP, USD)

    public fun byCode(code: String): ArabicCurrency? = all.firstOrNull { it.code.equals(code, ignoreCase = true) }
}
