# tafqeet-kotlin

Kotlin/JVM library that writes numbers and currency amounts in Arabic words (تفقيط) with correct grammar. No runtime dependencies.

- Gender agreement with the counted noun, dual forms, inverse agreement for 3-10, 11-99 forms, hundreds, thousands to quadrillions, zero, negatives
- Currency mode for SAR, AED, QAR, KWD, BHD, OMR, JOD, EGP, USD with main and sub units, 2-decimal and 3-decimal (1000 fils/baisa) split
- Optional invoice phrasing: `فقط ... لا غير`
- `BigDecimal` input with a stated rounding rule

Status: 0.1.0, built locally, not published. Output has not yet been reviewed by a native speaker; see "Review" below.

## Usage

```kotlin
import io.github.abdalrahmanalqaroot.tafqeet.*
import java.math.BigDecimal

Tafqeet.convert(BigDecimal("1250.75"), Currencies.SAR)
// ألف ومائتان وخمسون ريالا سعوديا وخمس وسبعون هللة

Tafqeet.convert("1.250", Currencies.KWD, TafqeetOptions(invoicePhrasing = true))
// فقط دينار كويتي واحد ومائتان وخمسون فلسا لا غير

ArabicNumbers.spell(12, Gender.FEMININE)
// اثنتا عشرة

ArabicNumbers.spell(2, Gender.MASCULINE, ArabicCase.OBLIQUE)
// اثنين
```

Options (`TafqeetOptions`):

- `invoicePhrasing` (default false): wraps the text in `فقط` and `لا غير`; both words are configurable (`invoicePrefix`, `invoiceSuffix`)
- `rounding` (default `RoundingMode.HALF_UP`)
- `case` (default `NOMINATIVE`): `OBLIQUE` gives the accusative/genitive forms (ريالين، عشرين، ألفي، مائتي)
- `includeAdjective` (default true): the nationality adjective (سعودي، كويتي...)
- `negativePrefix` (default `سالب`)

Custom currencies: build an `ArabicCurrency(code, main, sub, decimals, adjective)` from two `CurrencyUnit(singular, dual, plural, gender)`.

## Rounding

- The amount is rounded once, to the currency's decimals (2, or 3 for KWD, BHD, OMR, JOD), using `options.rounding`; default `HALF_UP` (0.005 SAR becomes 0.01 SAR)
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
  - 100 and a multiple of 100 plus 0: singular genitive noun (مائة دينار، ألف دينار)
  - last two digits 01 or 02 above 100: noun is placed after the hundreds or scale, joined with `و` (مائة ودينار واحد، ألف وديناران)
- Inverse agreement: 3-10 take the opposite gender of the noun (ثلاثة ريالات, ثلاث هللات); 11-19 agree in both parts (إحدى عشرة، ثلاث عشرة); 21-99 units agree (إحدى وعشرون for feminine)
- Hundreds never change with gender; 300-900 are written joined (ثلاثمائة)
- Thousands and above use masculine numerals (ثلاثة آلاف) whatever the counted noun
- 2, 12, 20-90, 200 and the dual scales take `ان/ون` in the nominative and `ين` in the oblique
- A dual directly before the noun loses its nun: مائتا دينار، ألفا دينار، مليونا دينار (oblique: مائتي، ألفي)
- 11-99 times a scale: `أحد عشر ألفا` in a plain number, `أحد عشر ألف دينار` directly before a noun
- `مائة ألف وألفان` (not `مائة وألفان`): the scale word is repeated so the number is unambiguous
- Adjective follows the noun: dual `سعوديان`, 3-10 feminine singular `سعودية`, 11-99 accusative `سعوديا`
- Output is unvocalised; accusative tanween is written as a plain alif (`دينارا`, none after `ة`)
- Spelling `مائة` (not `مئة`), `مليار` (not `بليون`), `تريليون`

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
- JOD: دينار / فلس (1000), أردني
- EGP: جنيه / قرش (100), مصري
- USD: دولار / سنت (100), أمريكي

## Cross-check against tafqit

Method: 700 numbers (0-40, hand-picked edge values, random 1-13 digit values; seed fixed) x 4 plain variants (masculine/feminine x nominative/oblique) and 2 counted-noun variants (masculine دينار, feminine هللة) = 4200 comparisons against tafqit 1.60 (MIT, run with node outside this repository). tafqit's tanween diacritic and its spelling of ترليون/كوادرليون were normalised.

Result: 4200 compared, 348 differ, all in two categories; none are bugs in this library, as far as I can tell:

- 96 cases: tafqit drops the scale word after hundreds when a 1 or 2 of the next scale follows (102000 gives `مائة وألفان`, which reads as 2100); this library gives `مائة ألف وألفان`. tafqit documents this ambiguity and offers a `Legal` option for it
- 252 cases, two tafqit conventions with a counted noun:
  - after a dual noun tafqit adds `اثنان` (ديناران اثنان); this library omits it
  - tafqit writes `مائتا` for any 200 triplet when text follows, even mid-number (`مائتا وخمسة وعشرون مليونا`); this library keeps `مائتان وخمسة وعشرون` and uses `مائتا` only directly before a scale or noun

Two disagreements found early were fixed in this library: feminine 21/31/.. now use `إحدى وعشرون` (not `واحدة وعشرون`), and the oblique construct form is `مائتي ألف`.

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
| 100 | SAR | مائة ريال سعودي |
| 101 | AED | مائة ودرهم إماراتي واحد |
| 200 | AED | مائتا درهم إماراتي |
| 1250.75 | AED | ألف ومائتان وخمسون درهما إماراتيا وخمسة وسبعون فلسا |
| 2000 | QAR | ألفا ريال قطري |
| 2002.02 | QAR | ألفان وريالان قطريان ودرهمان |
| 11000 | QAR | أحد عشر ألف ريال قطري |
| 1.250 | KWD | دينار كويتي واحد ومائتان وخمسون فلسا |
| 0.005 | KWD | خمسة فلوس |
| 2.002 | BHD | ديناران بحرينيان وفلسان |
| 123456.789 | BHD | مائة وثلاثة وعشرون ألفا وأربعمائة وستة وخمسون دينارا بحرينيا وسبعمائة وتسعة وثمانون فلسا |
| 1.001 | OMR | ريال عماني واحد وبيسة واحدة |
| 0.012 | OMR | اثنتا عشرة بيسة |
| 3.200 | OMR | ثلاثة ريالات عمانية ومائتا بيسة |
| 0.500 | JOD | خمسمائة فلس |
| 15.015 | JOD | خمسة عشر دينارا أردنيا وخمسة عشر فلسا |
| 2000000 | JOD | مليونا دينار أردني |
| 5.25 | EGP | خمسة جنيهات مصرية وخمسة وعشرون قرشا |
| 1999.99 | EGP | ألف وتسعمائة وتسعة وتسعون جنيها مصريا وتسعة وتسعون قرشا |
| 12.02 | USD | اثنا عشر دولارا أمريكيا وسنتان |
| 1000000.01 | USD | مليون دولار أمريكي وسنت واحد |
| -5.25 | USD | سالب خمسة دولارات أمريكية وخمسة وعشرون سنتا |
| 0.004 | SAR | صفر ريال سعودي |

Decisions to confirm:

- `ألفا ريال` for 2000 (strict construct) rather than the common `ألفان ريال`
- `مائة ودينار واحد` for 101 rather than `مائة وواحد دينار`
- `أحد عشر ألف دينار` (no tanween) for 11000
- JOD sub-unit as `فلس` (1000), not `قرش`
- `مائة` vs `مئة`; `سالب` for negatives; unvocalised output

## Build

```
./gradlew build
```

JDK 21 toolchain (resolved by foojay), Gradle 8.14.3 wrapper, Kotlin 2.2.21.

## License

Apache-2.0
