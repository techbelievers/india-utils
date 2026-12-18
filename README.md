# India Utils 🇮🇳

**Validation and formatting for Indian data that apps keep rewriting, tested once and shipped for both JavaScript/TypeScript and Java/Spring Boot.**

[![CI](https://github.com/techbelievers/india-utils/actions/workflows/ci.yml/badge.svg)](https://github.com/techbelievers/india-utils/actions/workflows/ci.yml)
[![npm](https://img.shields.io/npm/v/@techbelievers/india-utils?logo=npm)](https://www.npmjs.com/package/@techbelievers/india-utils)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.techbelievers/india-utils?logo=apachemaven)](https://central.sonatype.com/artifact/io.github.techbelievers/india-utils)
[![minzipped size](https://img.shields.io/bundlephobia/minzip/@techbelievers/india-utils)](https://bundlephobia.com/package/@techbelievers/india-utils)
[![zero dependencies](https://img.shields.io/badge/dependencies-0-brightgreen)](#)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![PRs welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](CONTRIBUTING.md)
[![good first issues](https://img.shields.io/github/issues/techbelievers/india-utils/good%20first%20issue?color=7057ff)](https://github.com/techbelievers/india-utils/labels/good%20first%20issue)

| | |
| --- | --- |
| **Validate** | GSTIN (with the official check digit), PAN, IFSC, mobile number, PIN code, UPI ID, vehicle registration (including BH series) |
| **Format** | `12,34,567` digit grouping, `₹12,34,567.50`, `1.25 Cr`, `"twelve lakh fifty thousand"` |
| **Reference data** | 36 states & UTs with GST state codes and RTO prefixes |
| **Ships as** | npm package (ESM + CJS + types, browser & Node) · Java 17+ library · Spring Boot starter with `@ValidGstin` & co. |

- **Zero runtime dependencies** in both the JS and the Java core.
- **One behaviour, two languages.** [`data/test-vectors.json`](data/test-vectors.json) is run by both the Vitest suite and the JUnit suite, so the two implementations cannot drift apart.
- **Every invalid result says why**, with stable reason codes such as `INVALID_CHECKSUM` that are the same in both languages.
- **Format only, offline.** The library never calls an external API and holds no personal data.

---

## Contents

- [Install](#install)
- [Quick start](#quick-start)
- [API reference with examples](#api)
- [Spring Boot starter](#spring-boot-starter)
- [Reason codes](#reason-codes)
- [Contributing](#contributing)

## Install

### npm / yarn / pnpm

```bash
npm install @techbelievers/india-utils
```

Works in Node.js ≥ 18 and modern browsers (ES2020). Tree-shakeable, about 5 kB gzipped.

### Maven

```xml
<dependency>
  <groupId>io.github.techbelievers</groupId>
  <artifactId>india-utils</artifactId>
  <version>0.1.0</version>
</dependency>
```

### Gradle

```kotlin
implementation("io.github.techbelievers:india-utils:0.1.0")
```

### Spring Boot starter

```xml
<dependency>
  <groupId>io.github.techbelievers</groupId>
  <artifactId>india-utils-spring-boot-starter</artifactId>
  <version>0.1.0</version>
</dependency>
```

Tested with Spring Boot 3.5 and 4.x on Java 17, 21 and 25.

## Quick start

**TypeScript / JavaScript**

```ts
import { validateGstin, normalizeMobile, formatRupees, numberToWords } from '@techbelievers/india-utils';

validateGstin('27AAACR5055K1Z7'); // { valid: true }
validateGstin('27AAACR5055K1Z8'); // { valid: false, reason: 'INVALID_CHECKSUM' }
normalizeMobile('098765 43210');  // '+919876543210'
formatRupees(1234567.5);          // '₹12,34,567.50'
numberToWords(1250000);           // 'twelve lakh fifty thousand'
```

**Java**

```java
import com.techbelievers.indiautils.*;

Gstin.validate("27AAACR5055K1Z8");          // ValidationResult[valid=false, reason=INVALID_CHECKSUM]
Mobile.normalize("098765 43210");          // Optional[+919876543210]
IndianNumberFormat.formatRupees("1234567.5"); // "₹12,34,567.50"
NumberToWords.toWords(1_250_000);          // "twelve lakh fifty thousand"
```

<a id="api"></a>
## API reference with examples

Every validator has three forms:

| TypeScript | Java | Returns |
| --- | --- | --- |
| `validateX(input)` | `X.validate(input)` | `{ valid, reason }` / `ValidationResult(valid, reason)` |
| `isValidX(input)` | `X.isValid(input)` | `boolean` |
| `normalizeX(input)` (mobile, vehicle) | `X.normalize(input)` | `string \| null` / `Optional<String>` |

Validators trim surrounding whitespace. Codes such as GSTIN, PAN, IFSC and vehicle numbers are case-insensitive.

### GSTIN

15 characters: 2-digit state code, 10-character PAN, entity number, `Z`, then a check character computed with the GSTN mod-36 algorithm.

```ts
validateGstin('29AAACI4798L1ZU');   // { valid: true }   (Infosys Ltd, Karnataka: public company registration)
validateGstin('40AAACR5055K1ZJ');   // { valid: false, reason: 'INVALID_STATE_CODE' }
gstinCheckCharacter('27AAACR5055K1Z'); // '7'
```

```java
Gstin.isValid("29AAACI4798L1ZU");        // true
Gstin.checkCharacter("27AAACR5055K1Z");  // '7'
```

### PAN

`AAAAA9999A`. The 4th character must be a valid holder type: P (individual), C (company), H, F, A, T, B, L, J, G.

```ts
validatePan('AAACR5055K'); // { valid: true }
validatePan('ABCDE1234F'); // { valid: false, reason: 'INVALID_HOLDER_TYPE' }
getPanHolderType('C');     // { code: 'C', description: 'Company' }
```

```java
Pan.validate("ABCDE1234F").reason(); // INVALID_HOLDER_TYPE
States.panHolderType("C");           // Optional[PanHolderType[code=C, description=Company]]
```

### IFSC

4 letters (bank), `0`, 6 alphanumerics (branch).

```ts
isValidIfsc('SBIN0000001');   // true
validateIfsc('SBIN1000001');  // { valid: false, reason: 'INVALID_RESERVED_CHAR' }
```

```java
Ifsc.isValid("HDFC0000001"); // true
```

### Indian mobile number

10 digits starting with 6–9. An optional `+91`, `91` or `0` prefix is accepted, and spaces and dashes are ignored.

```ts
isValidMobile('+91 98765-43210');  // true
normalizeMobile('919876543210');   // '+919876543210'
validateMobile('+1 9876543210');   // { valid: false, reason: 'INVALID_COUNTRY_CODE' }
```

```java
Mobile.normalize("09876543210"); // Optional[+919876543210]
```

### PIN code

6 digits, first digit 1–9.

```ts
isValidPincode('400001');   // true
validatePincode('012345');  // { valid: false, reason: 'INVALID_FIRST_DIGIT' }
```

```java
Pincode.isValid("110001"); // true
```

### UPI ID

`handle@provider`. The handle is 2–256 of letters, digits, `.`, `_` or `-`. The provider is 2–64 letters.

```ts
isValidUpiId('example.user@okaxis'); // true
validateUpiId('user@');              // { valid: false, reason: 'INVALID_PROVIDER' }
```

```java
UpiId.isValid("shop-123@ybl"); // true
```

### Vehicle registration number

State plates (`MH12AB1234`, `DL3CAB1234`, `KA01A1234`) and the Bharat series (`22BH1234AB`).

```ts
normalizeVehicleNumber('mh-12 ab 1234');  // 'MH12AB1234'
validateVehicleNumber('XX12AB1234');      // { valid: false, reason: 'INVALID_STATE_CODE' }
validateVehicleNumber('20BH1234AA');      // { valid: false, reason: 'INVALID_YEAR' }
```

```java
VehicleNumber.normalize("22 BH 1234 AB"); // Optional[22BH1234AB]
```

### Indian digit grouping and rupees

Rounding is half-up. Pass strings or `bigint` (`BigDecimal` in Java) for exact money values.

```ts
formatIndianNumber(1234567);                               // '12,34,567'
formatIndianNumber('1234567.891', { fractionDigits: 2 });  // '12,34,567.89'
formatRupees(1234567.5);                                   // '₹12,34,567.50'
formatRupees(-1500, { symbol: 'Rs. ' });                   // '-Rs. 1,500.00'
```

```java
IndianNumberFormat.format(1234567L);                                  // "12,34,567"
IndianNumberFormat.format("1234567.891", 2);                          // "12,34,567.89"
IndianNumberFormat.formatRupees(new BigDecimal("1234567.5"));         // "₹12,34,567.50"
IndianNumberFormat.formatRupees(new BigDecimal("-1500"), 2, "Rs. ");  // "-Rs. 1,500.00"
```

### Number to words (Indian system)

```ts
numberToWords(1250000);       // 'twelve lakh fifty thousand'
numberToWords(12345678);      // 'one crore twenty three lakh forty five thousand six hundred seventy eight'
numberToWords(10n ** 12n);    // 'one lakh crore'
rupeesToWords(1234.5);        // 'one thousand two hundred thirty four rupees and fifty paise'
```

```java
NumberToWords.toWords(1_250_000);         // "twelve lakh fifty thousand"
NumberToWords.rupeesToWords("1234.50");   // "one thousand two hundred thirty four rupees and fifty paise"
```

### Lakh / crore short form

```ts
formatIndianShort(12500000);                     // '1.25 Cr'
formatIndianShort(150000);                       // '1.5 L'
formatIndianShort(150000, { style: 'long' });    // '1.5 lakh'
formatIndianShort(9999999);                      // '1 Cr'  (rounding moves up a unit)
```

```java
IndianShortFormat.format(12_500_000L);                               // "1.25 Cr"
IndianShortFormat.format(150_000L, IndianShortFormat.Style.LONG);    // "1.5 lakh"
```

### States, GST codes and RTO prefixes

```ts
getStates().length;           // 36
getStateByGstCode('27');      // { name: 'Maharashtra', type: 'state', gstCode: '27', rtoCodes: ['MH'] }
getStateByRtoCode('TG');      // Telangana (legacy and current prefixes both work)
isValidGstStateCode('97');    // true (Other Territory)
```

```java
States.byGstCode("27").map(IndianState::name); // Optional[Maharashtra]
States.byRtoCode("KA").map(IndianState::gstCode); // Optional[29]
```

## Spring Boot starter

Add the starter and annotate your DTOs:

```java
import com.techbelievers.indiautils.spring.validation.*;

public record SupplierRequest(
    @NotBlank @ValidGstin String gstin,
    @ValidPan String pan,
    @ValidIfsc String ifsc,
    @ValidIndianMobile String mobile,
    @ValidPincode String pincode,
    @ValidUpiId String upiId) {}

@PostMapping("/suppliers")
public Supplier create(@Valid @RequestBody SupplierRequest request) { … }
```

- `null` counts as valid, following the Bean Validation convention. Add `@NotNull` or `@NotBlank` for required fields.
- Default messages read like `must be a valid GSTIN`. The failure code is available in messages as `{reason}`:
  `@ValidGstin(message = "Invalid GSTIN ({reason})")` → `Invalid GSTIN (INVALID_CHECKSUM)`.
- The annotations also work on container elements: `List<@ValidPincode String>`.

The starter also registers an **`indiaFormatter`** bean (`IndianFormatter`), for example for Thymeleaf:

```html
<td th:text="${@indiaFormatter.rupees(order.total)}">₹12,34,567.50</td>
<td th:text="${@indiaFormatter.compact(company.revenue)}">1.25 Cr</td>
```

```properties
india-utils.formatter.enabled=true          # default
india-utils.formatter.currency-symbol=₹      # default
india-utils.formatter.fraction-digits=2     # default
```

## Reason codes

| Code | Returned by |
| --- | --- |
| `EMPTY` | all (null, empty or blank) |
| `INVALID_TYPE` | all, TypeScript only (input was not a string) |
| `INVALID_LENGTH` | GSTIN, PAN, IFSC, mobile, PIN |
| `INVALID_FORMAT` | GSTIN, PAN, UPI, vehicle |
| `INVALID_STATE_CODE` | GSTIN, vehicle |
| `INVALID_PAN` · `INVALID_CHECKSUM` | GSTIN |
| `INVALID_HOLDER_TYPE` | PAN |
| `INVALID_BANK_CODE` · `INVALID_RESERVED_CHAR` · `INVALID_BRANCH_CODE` | IFSC |
| `INVALID_CHARACTERS` | mobile, PIN |
| `INVALID_COUNTRY_CODE` · `INVALID_START_DIGIT` | mobile |
| `INVALID_FIRST_DIGIT` | PIN |
| `INVALID_HANDLE` · `INVALID_PROVIDER` | UPI |
| `INVALID_DISTRICT_CODE` · `INVALID_NUMBER` · `INVALID_YEAR` | vehicle |

## What this library is not

- **Not a verification service.** `valid: true` means the format and check digit are correct. It does not mean the GSTIN is registered or the bank branch exists. Use official APIs for that.
- **Not a store of personal data.** The test vectors use only public registrations of large listed companies, or made-up values.

## Repository layout

```
data/   shared states.json + test-vectors.json (read by both builds)
js/     TypeScript library (tsup, Vitest, ESLint, Prettier)
java/   Maven multi-module: core/ (india-utils) + spring-boot-starter/
docs/   RELEASING.md, good-first-issues.md
```

## Contributing

Contributions are very welcome, whether it's a new validator, another language for number-to-words, docs or examples. 🙌

1. Look at the [good first issues](https://github.com/techbelievers/india-utils/labels/good%20first%20issue) (ideas are listed in [docs/good-first-issues.md](docs/good-first-issues.md)).
2. Read [CONTRIBUTING.md](CONTRIBUTING.md). It covers setup, running the tests and **how to add a validator in both languages**.
3. Open a pull request. CI runs both test suites.

You don't need to know both TypeScript and Java. Open a PR for one side and mark it as such, and a maintainer or another contributor can pair with you on the other.

Please follow our [Code of Conduct](CODE_OF_CONDUCT.md).

## License

[MIT](LICENSE) © Raj Patil ([@techbelievers](https://github.com/techbelievers))
