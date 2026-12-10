package io.github.abdalrahmanalqaroot.tafqeet

import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class HandCheckedTest {
    private fun m(n: Long, case: ArabicCase = ArabicCase.NOMINATIVE) = ArabicNumbers.spell(n, Gender.MASCULINE, case)
    private fun f(n: Long, case: ArabicCase = ArabicCase.NOMINATIVE) = ArabicNumbers.spell(n, Gender.FEMININE, case)
    private fun c(a: String, cur: ArabicCurrency, o: TafqeetOptions = TafqeetOptions()) = Tafqeet.convert(BigDecimal(a), cur, o)

    @Test
    fun plainMasculine() {
        val cases = mapOf(
            0L to "صفر", 1L to "واحد", 2L to "اثنان", 3L to "ثلاثة", 8L to "ثمانية", 10L to "عشرة",
            11L to "أحد عشر", 12L to "اثنا عشر", 13L to "ثلاثة عشر", 19L to "تسعة عشر",
            20L to "عشرون", 21L to "واحد وعشرون", 22L to "اثنان وعشرون", 35L to "خمسة وثلاثون", 99L to "تسعة وتسعون",
            100L to "مئة", 101L to "مئة وواحد", 111L to "مئة وأحد عشر", 200L to "مئتان", 300L to "ثلاثمئة",
            800L to "ثمانمئة", 999L to "تسعمئة وتسعة وتسعون",
            1000L to "ألف", 1001L to "ألف وواحد", 2000L to "ألفان", 3000L to "ثلاثة آلاف", 10000L to "عشرة آلاف",
            11000L to "أحد عشر ألفا", 12000L to "اثنا عشر ألفا", 21000L to "واحد وعشرون ألفا", 100000L to "مئة ألف",
            200000L to "مئتا ألف", 101000L to "مئة ألف وألف", 102000L to "مئة ألف وألفان", 300000L to "ثلاثمئة ألف",
            1000000L to "مليون", 2000000L to "مليونان", 3000000L to "ثلاثة ملايين", 11000000L to "أحد عشر مليونا",
            1000000000L to "مليار", 2000000000L to "ملياران", 5000000000L to "خمسة مليارات",
            1000000000000L to "تريليون", 3000000000000L to "ثلاثة تريليونات",
            1234567L to "مليون ومئتان وأربعة وثلاثون ألفا وخمسمئة وسبعة وستون",
        )
        cases.forEach { (n, e) -> assertEquals(e, m(n), "masculine $n") }
    }

    @Test
    fun plainFeminine() {
        val cases = mapOf(
            1L to "واحدة", 2L to "اثنتان", 3L to "ثلاث", 8L to "ثمان", 10L to "عشر",
            11L to "إحدى عشرة", 12L to "اثنتا عشرة", 13L to "ثلاث عشرة", 19L to "تسع عشرة",
            21L to "إحدى وعشرون", 22L to "اثنتان وعشرون", 23L to "ثلاث وعشرون", 100L to "مئة", 200L to "مئتان",
            3000L to "ثلاثة آلاف", 13013L to "ثلاثة عشر ألفا وثلاث عشرة", 200011L to "مئتا ألف وإحدى عشرة",
        )
        cases.forEach { (n, e) -> assertEquals(e, f(n), "feminine $n") }
    }

    @Test
    fun oblique() {
        val o = ArabicCase.OBLIQUE
        assertEquals("اثنين", m(2, o))
        assertEquals("اثنتين", f(2, o))
        assertEquals("اثني عشر", m(12, o))
        assertEquals("اثنتي عشرة", f(12, o))
        assertEquals("عشرين", m(20, o))
        assertEquals("خمسة وثلاثين", m(35, o))
        assertEquals("مئتين", m(200, o))
        assertEquals("ألفين", m(2000, o))
        assertEquals("مليونين", m(2000000, o))
        assertEquals("مئتي ألف", m(200000, o))
    }

    @Test
    fun negativeAndBounds() {
        assertEquals("سالب خمسة", ArabicNumbers.spell(-5L))
        assertFailsWith<IllegalArgumentException> { ArabicNumbers.spell(ArabicNumbers.maxValue.add(BigInteger.ONE)) }
        assertEquals(
            "تسعمئة وتسعة وتسعون كوادريليونا وتسعمئة وتسعة وتسعون تريليونا وتسعمئة وتسعة وتسعون مليارا وتسعمئة وتسعة وتسعون مليونا وتسعمئة وتسعة وتسعون ألفا وتسعمئة وتسعة وتسعون",
            ArabicNumbers.spell(ArabicNumbers.maxValue),
        )
    }

    @Test
    fun currencyAgreement() {
        val sar = Currencies.SAR
        assertEquals("صفر ريال سعودي", c("0", sar))
        assertEquals("ريال سعودي واحد", c("1", sar))
        assertEquals("ريالان سعوديان", c("2", sar))
        assertEquals("ثلاثة ريالات سعودية", c("3", sar))
        assertEquals("عشرة ريالات سعودية", c("10", sar))
        assertEquals("أحد عشر ريالا سعوديا", c("11", sar))
        assertEquals("خمسة وعشرون ريالا سعوديا", c("25", sar))
        assertEquals("مئة ريال سعودي", c("100", sar))
        assertEquals("مئة ريال سعودي وواحد", c("101", sar))
        assertEquals("مئة ريال سعودي واثنان", c("102", sar))
        assertEquals("مئة وثلاثة ريالات سعودية", c("103", sar))
        assertEquals("مئة وأحد عشر ريالا سعوديا", c("111", sar))
        assertEquals("مئتان ريال سعودي", c("200", sar))
        assertEquals("ألف ريال سعودي", c("1000", sar))
        assertEquals("ألف ريال سعودي وواحد", c("1001", sar))
        assertEquals("ألفان ريال سعودي", c("2000", sar))
        assertEquals("ألفان ريال سعودي واثنان", c("2002", sar))
        assertEquals("ألف ومئتان ريال سعودي", c("1200", sar))
        assertEquals("ألفان ومئتان ريال سعودي", c("2200", sar))
        assertEquals("مليون ومئتان ريال سعودي", c("1000200", sar))
        assertEquals("مئتين ريال سعودي", Tafqeet.convert("200", sar, TafqeetOptions(case = ArabicCase.OBLIQUE)))
        assertEquals("ثلاثة آلاف ريال سعودي", c("3000", sar))
        assertEquals("أحد عشر ألف ريال سعودي", c("11000", sar))
        assertEquals("أحد عشر ألفا وخمسة ريالات سعودية", c("11005", sar))
        assertEquals("عشرون ألف ريال سعودي", c("20000", sar))
        assertEquals("مئتا ألف ريال سعودي", c("200000", sar))
        assertEquals("مليون ريال سعودي", c("1000000", sar))
        assertEquals("مليونان ريال سعودي", c("2000000", sar))
        assertEquals("ثلاثة ملايين ريال سعودي", c("3000000", sar))
        assertEquals("مليار ريال سعودي", c("1000000000", sar))
    }

    @Test
    fun subUnits() {
        assertEquals("ريال سعودي واحد وهللة واحدة", c("1.01", Currencies.SAR))
        assertEquals("ريال سعودي واحد وهللتان", c("1.02", Currencies.SAR))
        assertEquals("ريال سعودي واحد وثلاث هللات", c("1.03", Currencies.SAR))
        assertEquals("ريال سعودي واحد وإحدى عشرة هللة", c("1.11", Currencies.SAR))
        assertEquals("ريال سعودي واحد وخمسون هللة", c("1.50", Currencies.SAR))
        assertEquals("خمسون هللة", c("0.50", Currencies.SAR))
        assertEquals("درهم إماراتي واحد وفلس واحد", c("1.01", Currencies.AED))
        assertEquals("ثلاثة دراهم إماراتية وخمسة وسبعون فلسا", c("3.75", Currencies.AED))
        assertEquals("ريال قطري واحد ودرهم واحد", c("1.01", Currencies.QAR))
        assertEquals("دينار كويتي واحد ومئتان وخمسون فلسا", c("1.250", Currencies.KWD))
        assertEquals("فلس واحد", c("0.001", Currencies.KWD))
        assertEquals("فلسان", c("0.002", Currencies.BHD))
        assertEquals("تسعمئة وتسعة وتسعون فلسا", c("0.999", Currencies.JOD_FILS))
        assertEquals("تسعة وتسعون قرشا", c("0.99", Currencies.JOD))
        assertEquals("بيسة واحدة", c("0.001", Currencies.OMR))
        assertEquals("بيستان", c("0.002", Currencies.OMR))
        assertEquals("خمس بيسات", c("0.005", Currencies.OMR))
        assertEquals("ريال عماني واحد وبيسة واحدة", c("1.001", Currencies.OMR))
        assertEquals("مئتان بيسة", c("0.200", Currencies.OMR))
        assertEquals("خمسة جنيهات مصرية وخمسة وعشرون قرشا", c("5.25", Currencies.EGP))
        assertEquals("دولار أمريكي واحد وسنت واحد", c("1.01", Currencies.USD))
        assertEquals("عشرة دولارات أمريكية وخمسون سنتا", c("10.50", Currencies.USD))
        assertEquals("ثلاثة سنتات", c("0.03", Currencies.USD))
    }

    @Test
    fun threeDecimalSplit() {
        assertEquals("دينار كويتي واحد وخمسة فلوس", c("1.005", Currencies.KWD))
        assertEquals("دينار بحريني واحد وخمسة فلوس", c("1.005", Currencies.BHD))
        assertEquals("ريال سعودي واحد", c("1.00", Currencies.SAR))
        assertEquals("ريال سعودي واحد وهللة واحدة", c("1.005", Currencies.SAR))
    }

    @Test
    fun rounding() {
        assertEquals("دينار كويتي واحد", c("0.9995", Currencies.KWD))
        assertEquals("ريال سعودي واحد", c("0.995", Currencies.SAR))
        assertEquals("صفر ريال سعودي", c("0.004", Currencies.SAR))
        assertEquals("صفر ريال سعودي", c("-0.004", Currencies.SAR))
        assertEquals("سالب هللة واحدة", c("-0.01", Currencies.SAR))
        val down = TafqeetOptions(rounding = RoundingMode.DOWN)
        assertEquals("صفر ريال سعودي", c("0.009", Currencies.SAR, down))
        val even = TafqeetOptions(rounding = RoundingMode.HALF_EVEN)
        assertEquals("ريالان سعوديان", c("2.005", Currencies.SAR, even))
        assertEquals("ريالان سعوديان وهللة واحدة", c("2.005", Currencies.SAR))
        assertFailsWith<ArithmeticException> { c("1.005", Currencies.SAR, TafqeetOptions(rounding = RoundingMode.UNNECESSARY)) }
    }

    @Test
    fun invoicePhrasing() {
        val o = TafqeetOptions(invoicePhrasing = true)
        assertEquals("فقط ألف ومئتان وخمسون ريالا سعوديا وخمس وسبعون هللة لا غير", c("1250.75", Currencies.SAR, o))
        assertEquals("فقط صفر ريال سعودي لا غير", c("0", Currencies.SAR, o))
        assertEquals("فقط خمسة وعشرون دينارا كويتيا لا غير", c("25", Currencies.KWD, o))
    }

    @Test
    fun optionsAndCase() {
        val plain = TafqeetOptions(includeAdjective = false)
        assertEquals("ثلاثة ريالات", c("3", Currencies.SAR, plain))
        assertEquals("أحد عشر ريالا", c("11", Currencies.SAR, plain))
        val obl = TafqeetOptions(case = ArabicCase.OBLIQUE)
        assertEquals("ريالين سعوديين", c("2", Currencies.SAR, obl))
        assertEquals("عشرين دينارا كويتيا", c("20", Currencies.KWD, obl))
        assertEquals("ألفين ريال سعودي", c("2000", Currencies.SAR, obl))
        assertEquals("مئتين ريال سعودي", c("200", Currencies.SAR, obl))
        assertEquals("ريال سعودي واحد", Tafqeet.convert("1", Currencies.SAR))
        assertEquals("ريالان سعوديان", Tafqeet.convert(2L, Currencies.SAR))
        assertEquals(Currencies.KWD, Currencies.byCode("kwd"))
    }

    @Test
    fun decimalsPerCurrency() {
        assertEquals(listOf(3, 3, 3, 3), listOf(Currencies.KWD, Currencies.BHD, Currencies.OMR, Currencies.JOD_FILS).map { it.decimals })
        assertEquals(listOf(2, 2, 2, 2, 2, 2), listOf(Currencies.SAR, Currencies.AED, Currencies.QAR, Currencies.EGP, Currencies.USD, Currencies.JOD).map { it.decimals })
    }

    @Test
    fun remainderOneAndTwoAfterHundredsOrThousands() {
        val jod = Currencies.JOD
        val cases = mapOf(
            "1" to "دينار أردني واحد", "2" to "ديناران أردنيان", "3" to "ثلاثة دنانير أردنية", "11" to "أحد عشر دينارا أردنيا",
            "101" to "مئة دينار أردني وواحد", "102" to "مئة دينار أردني واثنان", "201" to "مئتان دينار أردني وواحد",
            "202" to "مئتان دينار أردني واثنان", "1001" to "ألف دينار أردني وواحد", "1002" to "ألف دينار أردني واثنان",
            "1101" to "ألف ومئة دينار أردني وواحد", "2000" to "ألفان دينار أردني", "2001" to "ألفان دينار أردني وواحد",
            "2002" to "ألفان دينار أردني واثنان", "11000" to "أحد عشر ألف دينار أردني", "11001" to "أحد عشر ألف دينار أردني وواحد",
            "100001" to "مئة ألف دينار أردني وواحد", "1000001" to "مليون دينار أردني وواحد", "1000002" to "مليون دينار أردني واثنان",
            "2000000" to "مليونان دينار أردني", "-5" to "سالب خمسة دنانير أردنية",
        )
        cases.forEach { (a, e) -> assertEquals(e, c(a, jod), a) }
        assertEquals("مئة ريال سعودي وواحد", c("101", Currencies.SAR))
        assertEquals("مئة هللة وواحدة", Tafqeet.quantity(BigInteger.valueOf(101), Currencies.SAR.sub, null, ArabicCase.NOMINATIVE))
        assertEquals("مئة هللة واثنتان", Tafqeet.quantity(BigInteger.valueOf(102), Currencies.SAR.sub, null, ArabicCase.NOMINATIVE))
        assertEquals("ألفين دينار وواحد", Tafqeet.quantity(BigInteger.valueOf(2001), Currencies.JOD.main, null, ArabicCase.OBLIQUE))
        assertEquals("سالب خمسة ريالات سعودية", c("-5", Currencies.SAR))
    }

    @Test
    fun jordanSubUnit() {
        val fils = TafqeetOptions(jordanFils = true)
        assertEquals("اثنا عشر دينارا أردنيا وأربعة وثلاثون قرشا", c("12.34", Currencies.JOD))
        assertEquals("اثنا عشر دينارا أردنيا وخمسة وثلاثون قرشا", c("12.345", Currencies.JOD))
        assertEquals("اثنا عشر دينارا أردنيا وثلاثمئة وخمسة وأربعون فلسا", c("12.345", Currencies.JOD, fils))
        assertEquals("اثنا عشر دينارا أردنيا وثلاثمئة وأربعون فلسا", c("12.34", Currencies.JOD, fils))
        assertEquals("خمسون قرشا", c("0.5", Currencies.JOD))
        assertEquals("خمسمئة فلس", c("0.5", Currencies.JOD, fils))
        assertEquals("خمسمئة فلس", c("0.5", Currencies.KWD))
        assertEquals("خمسة ريالات سعودية", c("5", Currencies.SAR, fils))
        assertEquals("دينار أردني واحد", c("0.999", Currencies.JOD))
    }
}
