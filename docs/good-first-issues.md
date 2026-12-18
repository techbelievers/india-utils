# Good first issues

Ready-to-post issues for new contributors. Each one is self-contained and comes with acceptance
criteria. Suggested labels are in brackets. Post them as GitHub issues and add **`good first issue`**,
plus **`hacktoberfest`** / **`gssoc`** during those programs.

Every issue implicitly includes the
[project rules](../CONTRIBUTING.md#ground-rules): format-only, offline, no real personal data, and
test vectors first. Contributors may do just the TS side or just the Java side. Say so in the PR.

---

### 1. Add an Aadhaar number *format* validator with the Verhoeff check digit
**Labels:** `good first issue`, `new validator`, `js`, `java`

Aadhaar numbers are 12 digits, do not start with 0 or 1, and the last digit is a Verhoeff check digit.
Add `validateAadhaar` / `Aadhaar.validate` with reasons `EMPTY`, `INVALID_CHARACTERS`, `INVALID_LENGTH`,
`INVALID_FIRST_DIGIT` and `INVALID_CHECKSUM`. Accept spaces in `1234 5678 9012` style.

- **Only synthetic numbers** in the test vectors: generate them with your Verhoeff implementation. Never use a real Aadhaar.
- Add a README note that this is a format check and not identity verification. Also suggest masking (`XXXX XXXX 9012`).
- Bonus: `maskAadhaar(input)`, which returns the masked form.

### 2. Add a CIN (Corporate Identification Number) validator
**Labels:** `good first issue`, `new validator`

CIN is 21 characters: listing status (`L`/`U`), 5-digit industry code, 2-letter state code, 4-digit year,
3-letter company type (e.g. `PLC`, `PTC`), 6-digit registration number. Validate each part, check that
the state code is a valid state abbreviation and that the year is not in the future. Use CINs of large
listed companies (from their annual reports) as valid vectors.

### 3. Add a TAN validator
**Labels:** `good first issue`, `new validator`

TAN (Tax Deduction and Collection Account Number) is `AAAA99999A`: 4 letters, 5 digits, 1 letter.
CONTRIBUTING.md already uses it as its walk-through example, so this is the gentlest first issue.

### 4. Add an EPIC (voter ID) number format validator
**Labels:** `good first issue`, `new validator`

The current EPIC format is 3 letters followed by 7 digits (e.g. `ABC1234567`). Add the validator with
reasons `EMPTY`, `INVALID_LENGTH` and `INVALID_FORMAT`, using made-up numbers only. Document that older
state-specific formats are not covered.

### 5. Number to words in Hindi
**Labels:** `good first issue`, `i18n`

Add a language option: `numberToWords(1250000, { lang: 'hi' })` → `बारह लाख पचास हज़ार`
(Java: `NumberToWords.toWords(1250000, Language.HINDI)`). Hindi has unique words for 1–99, so the
implementation is a 100-entry table plus the सौ/हज़ार/लाख/करोड़ structure. Add a `numberToWords.hi`
section to the test vectors. The English output must not change.

### 6. Number to words in Marathi
**Labels:** `good first issue`, `i18n`

Same as #5 for Marathi (`lang: 'mr'`): `बारा लाख पन्नास हजार`. If #5 is merged first, reuse its
language plumbing. Otherwise coordinate in the issue.

### 7. Add `@ValidVehicleNumber` to the Spring Boot starter
**Labels:** `good first issue`, `java`, `spring`

The core library already has `VehicleNumber.validate`, but the starter has no annotation for it.
Follow `ValidPan` and add the annotation, a validator in `IndiaConstraintValidators`, the default message
in `ContributorValidationMessages.properties`, a case in `SharedVectorsAnnotationTest` and a README entry.

### 8. Accept the `0091` international prefix in mobile numbers
**Labels:** `good first issue`, `js`, `java`

`00 91 98765 43210` is a common way to dial India from abroad. Make `validateMobile` / `normalizeMobile`
accept a leading `0091` (14 digits). Add vectors for `0091…`, `0091` with the wrong length, and
`0092…` (`INVALID_COUNTRY_CODE`).

### 9. `parseGstin()`: extract the parts of a GSTIN
**Labels:** `good first issue`, `enhancement`

Return `{ stateCode, state, pan, panHolderType, entityNumber, checkCharacter }` for a valid GSTIN, or
`null` for an invalid one (Java: `Optional<GstinParts>` record). Reuse the existing state and PAN holder lookups.

### 10. `parseIndianNumber("12,34,567.50")`: the inverse of formatting
**Labels:** `good first issue`, `enhancement`

Parse Indian-grouped strings (with optional `₹`, `Rs.`, `INR` prefix and `-`) back into a plain
decimal string (`"1234567.50"`). Java should return a `BigDecimal`. Reject wrongly grouped input such as
`1,234,567` (Western grouping) with a clear error. Add vectors that round-trip through `formatRupees`.

### 11. Indian passport number format validator
**Labels:** `good first issue`, `new validator`

Indian passport numbers are 1 letter followed by 7 digits (e.g. `A1234567`). Research any further
restrictions (letters that are never issued, digit rules) in an official source and cite it in the PR.
Use made-up numbers only.

### 12. Example: React form with live validation
**Labels:** `good first issue`, `documentation`, `examples`

Create `examples/react-form` (Vite + React + TypeScript): a supplier form with GSTIN, PAN, IFSC, mobile,
PIN and UPI fields. Each field shows a friendly message for each reason code as you type, and the mobile
number is normalised on blur. Link it from the README. It must not call any network API.

### 13. Example: Spring Boot REST API
**Labels:** `good first issue`, `documentation`, `examples`, `spring`

Create `examples/spring-boot-demo`: a `POST /suppliers` endpoint that uses all six annotations and
returns RFC 9457 problem details listing each invalid field and its `{reason}`. Include a Thymeleaf
page that uses `@indiaFormatter.rupees(...)`, plus a `@WebMvcTest`. Link it from the README.

### 14. Add Driving Licence number format validator
**Labels:** `new validator`, `help wanted`

Format: `SS RR YYYY NNNNNNN` (state code, 2-digit RTO code, year of issue, 7-digit number), often
written with a dash or space after the RTO code. Reuse the RTO prefixes in `states.json`, reject years
in the future, and normalise the separators. Made-up numbers only.

### 15. Publish API docs (TypeDoc + Javadoc) to GitHub Pages
**Labels:** `good first issue`, `documentation`, `ci`

Add a workflow that builds TypeDoc for `js/` and Javadoc for `java/`, then publishes both to GitHub
Pages on every release tag (`/js/` and `/java/`). Link them from the README badges.

---

## Labels to create on GitHub

`good first issue`, `help wanted`, `new validator`, `i18n`, `examples`, `documentation`, `js`, `java`,
`spring`, `bug`, `enhancement`, `triage`, `hacktoberfest`, `gssoc`.
