# tafqeet-kotlin

[![Maven Central](https://img.shields.io/maven-central/v/io.github.abdalrahmanalqaroot/tafqeet-kotlin)](https://central.sonatype.com/artifact/io.github.abdalrahmanalqaroot/tafqeet-kotlin)

Kotlin/JVM library that writes numbers and currency amounts in Arabic words (تفقيط) with correct grammar. For invoice and receipt code that must print an amount in words (SAR, AED, QAR, KWD, BHD, OMR, JOD, EGP, USD). No runtime dependencies.

- Gender agreement with the counted noun, dual forms, inverse agreement for 3-10, 11-99 forms, hundreds, thousands to quadrillions, zero, negatives
- Currency mode for SAR, AED, QAR, KWD, BHD, OMR, JOD, EGP, USD with main and sub units, 2-decimal and 3-decimal (1000 fils/baisa) split; JOD defaults to 2-decimal qirsh with an optional fils mode
- Optional invoice phrasing: `فقط ... لا غير`
- `BigDecimal` input with a stated rounding rule

Status: early (0.1.0), the API may change. The conventions below were chosen by a native Arabic speaker; see "Review".

## Installation

Available on Maven Central as `io.github.abdalrahmanalqaroot:tafqeet-kotlin:0.1.0`.

Gradle (Kotlin DSL):

```kotlin
dependencies {
    implementation("io.github.abdalrahmanalqaroot:tafqeet-kotlin:0.1.0")
}
```

Maven:

```xml
<dependency>
    <groupId>io.github.abdalrahmanalqaroot</groupId>
    <artifactId>tafqeet-kotlin</artifactId>
    <version>0.1.0</version>
</dependency>
```

To build from source instead, run `./gradlew publishToMavenLocal` and add `mavenLocal()` to your repositories.

## Usage

```kotlin
import io.github.abdalrahmanalqaroot.tafqeet.*
import java.math.BigDecimal

Tafqeet.convert(BigDecimal("1250.75"), Currencies.SAR)
// ألف ومئتان وخمسون ريالا سعوديا وخمس وسبعون هللة

Tafqeet.convert("1.250", Currencies.KWD, TafqeetOptions(invoicePhrasing = true))
// فقط دينار كويتي واحد ومئتان وخمسون فلسا لا غير

ArabicNumbers.spell(12, Gender.FEMININE)
// اثنتا عشرة

ArabicNumbers.spell(2, Gender.MASCULINE, ArabicCase.OBLIQUE)
// اثنين
```

Options (`TafqeetOptions`):

- `invoicePhrasing` (default false): wraps the text in `فقط` and `لا غير`; both words are configurable (`invoicePrefix`, `invoiceSuffix`)
- `rounding` (default `RoundingMode.HALF_UP`)
- `case` (default `NOMINATIVE`): `OBLIQUE` gives the accusative/genitive forms (ريالين، عشرين، ألفين، مئتي)
- `includeAdjective` (default true): the nationality adjective (سعودي، كويتي...)
- `negativePrefix` (default `سالب`)
- `jordanFils` (default false): JOD uses `فلس` and 3 decimals instead of `قرش` and 2

Custom currencies: build an `ArabicCurrency(code, main, sub, decimals, adjective)` from two `CurrencyUnit(singular, dual, plural, gender)`.

## Rounding

- The amount is rounded once, to the currency's decimals (2, or 3 for KWD, BHD, OMR and JOD with `jordanFils`), using `options.rounding`; default `HALF_UP` (0.005 SAR becomes 0.01 SAR)
- Rounding carries into the main unit (0.9995 KWD becomes 1.000 KWD, one dinar)
- `RoundingMode.UNNECESSARY` makes extra decimals throw `ArithmeticException`
- A value that rounds to zero prints `صفر ريال سعودي` (main unit, singular), never a negative prefix
- No `Double` overload on purpose; pass `BigDecimal`, `String` or `Long`
- Largest supported integer part: 10^18 - 1 (larger throws `IllegalArgumentException`)

## Grammar rules implemented

- Counted noun after the number, by the last two digits of the quantity:
  - 1: noun then `واحد`/`واحدة` (دينار واحد، هللة واحدة)
  - 2: dual noun (ديناران، هللتان); no extra `اثنان`
  - 3-10: plural noun (ثلاثة دنانير)
  - 11-99: singular accusative noun (أحد عشر دينارا)
  - a multiple of 100: singular genitive noun (مئة دينار، ألف دينار)
  - last two digits 01 or 02 above 100: noun is placed after the hundreds or scale, then `وواحد`/`واثنان` (مئة دينار وواحد، ألف دينار واثنان)
- Inverse agreement: 3-10 take the opposite gender of the noun (ثلاثة ريالات, ثلاث هللات); 11-19 agree in both parts (إحدى عشرة، ثلاث عشرة); 21-99 units agree (إحدى وعشرون for feminine)
- Hundreds never change with gender; 300-900 are written joined (ثلاثمئة)
- Thousands and above use masculine numerals (ثلاثة آلاف) whatever the counted noun
- 2, 12, 20-90, 200 and the dual scales take `ان/ون` in the nominative and `ين` in the oblique
- 200 directly before a counted noun keeps its nun, like the dual scales: مئتان دينار، ألفان دينار، مليونان دينار (oblique: مئتين، ألفين، مليونين); before a scale word it is a construct and loses it: مئتا ألف، مئتا مليون (oblique: مئتي)
- 11-99 times a scale: `أحد عشر ألفا` in a plain number, `أحد عشر ألف دينار` directly before a noun
- `مئة ألف وألفان` (not `مئة وألفان`): the scale word is repeated so the number is unambiguous
- Adjective follows the noun: dual `سعوديان`, 3-10 feminine singular `سعودية`, 11-99 accusative `سعوديا`
- Output is unvocalised; accusative tanween is written as a plain alif (`دينارا`, none after `ة`)
- Spelling `مئة` (not `مائة`), `مليار` (not `بليون`), `تريليون`

References (chapter level; I did not verify page numbers):

- W. Wright, A Grammar of the Arabic Language, 3rd ed., vol. 1, chapter on the numerals
- K. Ryding, A Reference Grammar of Modern Standard Arabic, Cambridge University Press, 2005, chapter on numbers and counting
- Badawi, Carter, Gully, Modern Written Arabic: A Comprehensive Grammar, Routledge, section on numerals
- عباس حسن، النحو الوافي، باب العدد
- ابن عقيل، شرح ألفية ابن مالك، باب العدد
- M. Alyafei, tafqit (MIT), README rules and options: https://github.com/MohsenAlyafei/tafqit

## Currency table

- SAR: ريال / هللة (100), سعودي
- AED: درهم / فلس (100), إماراتي
- QAR: ريال / درهم (100), قطري
- KWD: دينار / فلس (1000), كويتي
- BHD: دينار / فلس (1000), بحريني
- OMR: ريال / بيسة (1000), عماني
- JOD: دينار / قرش (100), أردني; with `jordanFils`: فلس (1000)
- EGP: جنيه / قرش (100), مصري
- USD: دولار / سنت (100), أمريكي

## Cross-check against tafqit

Not re-run since the grammar changes. The counts below are from the run at be5551e, before 2d73f1e and 8ac87f2 (so before release 0.1.0); the tafqit source could not be fetched afterwards. Expected new differences: every hundred spelled `مائ` by tafqit (normalised in `oracle/gen.js` to `مئ`), 101/102-type counted-noun cases (tafqit: `مائة ودينار واحد` style or noun last; here noun then `وواحد`), dual scales before a noun (tafqit `ألفا`, here `ألفان`), and 200 directly before a counted noun (tafqit `مائتا دينار`, here `مئتان دينار`). Rerun `oracle/gen.js` and `oracle/classify.py` before trusting the counts.

Method: 700 numbers (0-40, hand-picked edge values, random 1-13 digit values; seed fixed) x 4 plain variants (masculine/feminine x nominative/oblique) and 2 counted-noun variants (masculine دينار, feminine هللة) = 4200 comparisons against tafqit 1.60 (MIT, run with node outside this repository). tafqit's tanween diacritic and its spelling of ترليون/كوادرليون were normalised.

Result: 4200 compared, 348 differ, all in two categories; none are bugs in this library, as far as I can tell:

- 96 cases: tafqit drops the scale word after hundreds when a 1 or 2 of the next scale follows (102000 gives `مائة وألفان`, which reads as 2100); this library gives `مئة ألف وألفان`. tafqit documents this ambiguity and offers a `Legal` option for it
- 252 cases, two tafqit conventions with a counted noun:
  - after a dual noun tafqit adds `اثنان` (ديناران اثنان); this library omits it
  - tafqit writes `مائتا` for any 200 triplet when text follows, even mid-number (`مائتا وخمسة وعشرون مليونا`); at the time of that run this library kept `مئتان وخمسة وعشرون` and used `مئتا` only directly before a scale or noun. The 200-before-a-noun rule changed afterwards (8ac87f2: `مئتان دينار`), so this bullet is not current for that case

Two disagreements found early were fixed in this library: feminine 21/31/.. now use `إحدى وعشرون` (not `واحدة وعشرون`), and the oblique construct form is `مئتي ألف`.

## Review

Sample for a native-speaker review (output of this version):

| Amount | Currency | Output |
|---|---|---|
| 0 | SAR | صفر ريال سعودي |
| 1 | SAR | ريال سعودي واحد |
| 2 | SAR | ريالان سعوديان |
| 3 | SAR | ثلاثة ريالات سعودية |
| 10.50 | SAR | عشرة ريالات سعودية وخمسون هللة |
| 11 | SAR | أحد عشر ريالا سعوديا |
| 21.01 | SAR | واحد وعشرون ريالا سعوديا وهللة واحدة |
| 100 | SAR | مئة ريال سعودي |
| 101 | AED | مئة درهم إماراتي وواحد |
| 102 | AED | مئة درهم إماراتي واثنان |
| 200 | AED | مئتان درهم إماراتي |
| 201 | AED | مئتان درهم إماراتي وواحد |
| 1200 | SAR | ألف ومئتان ريال سعودي |
| 200000 | SAR | مئتا ألف ريال سعودي |
| 1250.75 | AED | ألف ومئتان وخمسون درهما إماراتيا وخمسة وسبعون فلسا |
| 1001 | QAR | ألف ريال قطري وواحد |
| 2000 | QAR | ألفان ريال قطري |
| 2002.02 | QAR | ألفان ريال قطري واثنان ودرهمان |
| 11000 | QAR | أحد عشر ألف ريال قطري |
| 1000001 | QAR | مليون ريال قطري وواحد |
| 1.250 | KWD | دينار كويتي واحد ومئتان وخمسون فلسا |
| 0.5 | KWD | خمسمئة فلس |
| 0.005 | KWD | خمسة فلوس |
| 2.002 | BHD | ديناران بحرينيان وفلسان |
| 123456.789 | BHD | مئة وثلاثة وعشرون ألفا وأربعمئة وستة وخمسون دينارا بحرينيا وسبعمئة وتسعة وثمانون فلسا |
| 1.001 | OMR | ريال عماني واحد وبيسة واحدة |
| 0.012 | OMR | اثنتا عشرة بيسة |
| 3.200 | OMR | ثلاثة ريالات عمانية ومئتان بيسة |
| 0.500 | JOD | خمسون قرشا |
| 12.34 | JOD | اثنا عشر دينارا أردنيا وأربعة وثلاثون قرشا |
| 12.345 | JOD | اثنا عشر دينارا أردنيا وخمسة وثلاثون قرشا |
| 15.015 | JOD | خمسة عشر دينارا أردنيا وقرشان |
| 101 | JOD | مئة دينار أردني وواحد |
| 2000000 | JOD | مليونان دينار أردني |
| 5.25 | EGP | خمسة جنيهات مصرية وخمسة وعشرون قرشا |
| 1999.99 | EGP | ألف وتسعمئة وتسعة وتسعون جنيها مصريا وتسعة وتسعون قرشا |
| 12.02 | USD | اثنا عشر دولارا أمريكيا وسنتان |
| 1000000.01 | USD | مليون دولار أمريكي وسنت واحد |
| -5.25 | USD | سالب خمسة دولارات أمريكية وخمسة وعشرون سنتا |
| -5 | SAR | سالب خمسة ريالات سعودية |
| 0.004 | SAR | صفر ريال سعودي |

JOD with `TafqeetOptions(jordanFils = true)`:

- 12.345 -> اثنا عشر دينارا أردنيا وثلاثمئة وخمسة وأربعون فلسا
- 0.5 -> خمسمئة فلس

Decisions (chosen by a native Arabic speaker):

- `ألفان ريال` for 2000 (not `ألفا ريال`); every dual scale keeps its nun before a noun (ألفان، مليونان، ملياران), and the oblique is `ألفين دينار`
- `مئة دينار وواحد` for 101: the counted noun follows the hundreds or thousands part, then `وواحد`
- Same rule for remainder 2: 102 `مئة دينار واثنان`, 2002 `ألفان دينار واثنان`
- Same rule for 201 `مئتان دينار وواحد`, 1001 `ألف دينار وواحد`, 1000001 `مليون دينار وواحد`, 1101 `ألف ومئة دينار وواحد`
- The tail word agrees with the counted noun (feminine: `مئة هللة وواحدة`, `مئة هللة واثنتان`) and is `اثنين` in the oblique
- Remainders other than 1 and 2 are unchanged (103 `مئة وثلاثة ريالات`, 111, 1011); 200 is `مئتان دينار` (oblique `مئتين دينار`), also 1200 `ألف ومئتان دينار` and 2200; only before a scale word does it stay a construct: 200000 `مئتا ألف`, 200000000 `مئتا مليون`
- 101000 stays `مئة ألف وألف`
- `أحد عشر ألف دينار` (no tanween) for 11000
- JOD sub-unit is `قرش` (100 per dinar); the amount is rounded to 2 decimals before it is turned into words (12.345 JOD is 12.35, `وخمسة وثلاثون قرشا`), using `options.rounding`
- `TafqeetOptions(jordanFils = true)` (or `Currencies.JOD_FILS`) uses `فلس` (1000 per dinar) with full 3-decimal precision
- Hundred is spelled `مئة` everywhere (مئتان، مئتا، ثلاثمئة), never `مائة`
- Negative amounts use `سالب`; output is unvocalised

## Build

```
./gradlew build
```

JDK 21 toolchain (resolved by foojay), Gradle 8.14.3 wrapper, Kotlin 2.2.21.

## FAQ

**How do I write a SAR amount in Arabic words in Kotlin?**
Call `Tafqeet.convert(BigDecimal("1250.75"), Currencies.SAR)`, which returns `ألف ومئتان وخمسون ريالا سعوديا وخمس وسبعون هللة`. See "Usage".

**How do I convert AED, KWD or other currency amounts to Arabic words (تفقيط) on the JVM?**
Pass the matching constant from `Currencies`. SAR, AED, QAR, KWD, BHD, OMR, JOD, EGP and USD are built in, and KWD, BHD and OMR use 3 decimals (1000 fils/baisa).

**Is there a Kotlin/Java library for printing invoice amounts in Arabic words?**
This library does that, with the optional `فقط ... لا غير` phrasing via `TafqeetOptions(invoicePhrasing = true)`. It is Kotlin/JVM with no runtime dependencies, and it is early (0.1.0), so the API may change.

**Can I pass a Double?**
No, there is no `Double` overload on purpose. Pass `BigDecimal`, `String` or `Long`; see "Rounding" for the rounding rule.

**How does this compare to tafqit?**
tafqit is a JavaScript library; this one is Kotlin/JVM. "Cross-check against tafqit" lists the known differences and its caveats, and the conventions here were chosen by a native Arabic speaker (see "Review").

## License

Apache-2.0
