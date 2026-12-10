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
            100L to "مائة", 101L to "مائة وواحد", 111L to "مائة وأحد عشر", 200L to "مائتان", 300L to "ثلاثمائة",
            800L to "ثمانمائة", 999L to "تسعمائة وتسعة وتسعون",
            1000L to "ألف", 1001L to "ألف وواحد", 2000L to "ألفان", 3000L to "ثلاثة آلاف", 10000L to "عشرة آلاف",
            11000L to "أحد عشر ألفا", 12000L to "اثنا عشر ألفا", 21000L to "واحد وعشرون ألفا", 100000L to "مائة ألف",
            200000L to "مائتا ألف", 101000L to "مائة ألف وألف", 102000L to "مائة ألف وألفان", 300000L to "ثلاثمائة ألف",
            1000000L to "مليون", 2000000L to "مليونان", 3000000L to "ثلاثة ملايين", 11000000L to "أحد عشر مليونا",
            1000000000L to "مليار", 2000000000L to "ملياران", 5000000000L to "خمسة مليارات",
            1000000000000L to "تريليون", 3000000000000L to "ثلاثة تريليونات",
            1234567L to "مليون ومائتان وأربعة وثلاثون ألفا وخمسمائة وسبعة وستون",
        )
        cases.forEach { (n, e) -> assertEquals(e, m(n), "masculine $n") }
    }

    @Test
    fun plainFeminine() {
        val cases = mapOf(
            1L to "واحدة", 2L to "اثنتان", 3L to "ثلاث", 8L to "ثمان", 10L to "عشر",
            11L to "إحدى عشرة", 12L to "اثنتا عشرة", 13L to "ثلاث عشرة", 19L to "تسع عشرة",
            21L to "إحدى وعشرون", 22L to "اثنتان وعشرون", 23L to "ثلاث وعشرون", 100L to "مائة", 200L to "مائتان",
            3000L to "ثلاثة آلاف", 13013L to "ثلاثة عشر ألفا وثلاث عشرة", 200011L to "مائتا ألف وإحدى عشرة",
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
        assertEquals("مائتين", m(200, o))
        assertEquals("ألفين", m(2000, o))
        assertEquals("مليونين", m(2000000, o))
        assertEquals("مائتي ألف", m(200000, o))
    }

    @Test
    fun negativeAndBounds() {
        assertEquals("سالب خمسة", ArabicNumbers.spell(-5L))
        assertFailsWith<IllegalArgumentException> { ArabicNumbers.spell(ArabicNumbers.maxValue.add(BigInteger.ONE)) }
        assertEquals(
            "تسعمائة وتسعة وتسعون كوادريليونا وتسعمائة وتسعة وتسعون تريليونا وتسعمائة وتسعة وتسعون مليارا وتسعمائة وتسعة وتسعون مليونا وتسعمائة وتسعة وتسعون ألفا وتسعمائة وتسعة وتسعون",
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
        assertEquals("مائة ريال سعودي", c("100", sar))
        assertEquals("مائة وريال سعودي واحد", c("101", sar))
        assertEquals("مائة وريالان سعوديان", c("102", sar))
        assertEquals("مائة وثلاثة ريالات سعودية", c("103", sar))
        assertEquals("مائة وأحد عشر ريالا سعوديا", c("111", sar))
        assertEquals("مائتا ريال سعودي", c("200", sar))
        assertEquals("ألف ريال سعودي", c("1000", sar))
        assertEquals("ألف وريال سعودي واحد", c("1001", sar))
        assertEquals("ألفا ريال سعودي", c("2000", sar))
        assertEquals("ألفان وريالان سعوديان", c("2002", sar))
        assertEquals("ألف ومائتا ريال سعودي", c("1200", sar))
        assertEquals("ثلاثة آلاف ريال سعودي", c("3000", sar))
        assertEquals("أحد عشر ألف ريال سعودي", c("11000", sar))
        assertEquals("أحد عشر ألفا وخمسة ريالات سعودية", c("11005", sar))
        assertEquals("عشرون ألف ريال سعودي", c("20000", sar))
        assertEquals("مائتا ألف ريال سعودي", c("200000", sar))
        assertEquals("مليون ريال سعودي", c("1000000", sar))
        assertEquals("مليونا ريال سعودي", c("2000000", sar))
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
        assertEquals("دينار كويتي واحد ومائتان وخمسون فلسا", c("1.250", Currencies.KWD))
        assertEquals("فلس واحد", c("0.001", Currencies.KWD))
        assertEquals("فلسان", c("0.002", Currencies.BHD))
        assertEquals("تسعمائة وتسعة وتسعون فلسا", c("0.999", Currencies.JOD))
        assertEquals("بيسة واحدة", c("0.001", Currencies.OMR))
        assertEquals("بيستان", c("0.002", Currencies.OMR))
        assertEquals("خمس بيسات", c("0.005", Currencies.OMR))
        assertEquals("ريال عماني واحد وبيسة واحدة", c("1.001", Currencies.OMR))
        assertEquals("مائتا بيسة", c("0.200", Currencies.OMR))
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
        assertEquals("فقط ألف ومائتان وخمسون ريالا سعوديا وخمس وسبعون هللة لا غير", c("1250.75", Currencies.SAR, o))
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
        assertEquals("ألفي ريال سعودي", c("2000", Currencies.SAR, obl))
        assertEquals("مائتي ريال سعودي", c("200", Currencies.SAR, obl))
        assertEquals("ريال سعودي واحد", Tafqeet.convert("1", Currencies.SAR))
        assertEquals("ريالان سعوديان", Tafqeet.convert(2L, Currencies.SAR))
        assertEquals(Currencies.KWD, Currencies.byCode("kwd"))
    }

    @Test
    fun decimalsPerCurrency() {
        assertEquals(listOf(3, 3, 3, 3), listOf(Currencies.KWD, Currencies.BHD, Currencies.OMR, Currencies.JOD).map { it.decimals })
        assertEquals(listOf(2, 2, 2, 2, 2), listOf(Currencies.SAR, Currencies.AED, Currencies.QAR, Currencies.EGP, Currencies.USD).map { it.decimals })
    }
}
