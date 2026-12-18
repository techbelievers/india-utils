# @techbelievers/india-utils

Validate and format Indian data, with zero dependencies. Works in browsers and Node.js (>= 18), with ESM and CJS builds and full TypeScript types.

```bash
npm install @techbelievers/india-utils
```

```ts
import { validateGstin, formatRupees, numberToWords } from '@techbelievers/india-utils';

validateGstin('27AAACR5055K1Z7'); // { valid: true }
validateGstin('27AAACR5055K1Z8'); // { valid: false, reason: 'INVALID_CHECKSUM' }
formatRupees(1234567.5); // '₹12,34,567.50'
numberToWords(1250000); // 'twelve lakh fifty thousand'
```

Full documentation, the Java library and the Spring Boot starter:
**https://github.com/techbelievers/india-utils**

MIT © Raj Patil
