package io.github.abdalrahmanalqaroot.tafqeet

import java.io.File
import java.math.BigInteger
import kotlin.test.Test

class OracleComparisonTest {
    @Test
    fun compare() {
        val path = System.getProperty("tafqeet.oracle").orEmpty()
        if (path.isEmpty()) return
        val report = StringBuilder()
        var total = 0
        var bad = 0
        File(path).readLines().forEach { line ->
            val f = line.split('\t')
            val kind = f[0]
            val n = BigInteger(f[1])
            val fem = f[2] == "1"
            val case = if (f[3] == "1") ArabicCase.OBLIQUE else ArabicCase.NOMINATIVE
            val gender = if (fem) Gender.FEMININE else Gender.MASCULINE
            val mine = when (kind) {
                "P" -> ArabicNumbers.spell(n, gender, case)
                "SM" -> if (n.signum() == 0) "صفر" else Tafqeet.quantity(n, CurrencyUnit("دينار", "ديناران", "دنانير"), null, case)
                else -> if (n.signum() == 0) "صفر" else Tafqeet.quantity(n, CurrencyUnit("هللة", "هللتان", "هللات", Gender.FEMININE), null, case)
            }
            total++
            if (mine != f[4]) {
                bad++
                report.appendLine("$kind\t$n\tfem=$fem\tag=${f[3]}\tmine=$mine\ttafqit=${f[4]}")
            }
        }
        report.appendLine("total=$total disagreements=$bad")
        File(System.getProperty("tafqeet.report")).writeText(report.toString())
    }
}
