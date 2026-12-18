# Shared data

Both implementations read these files. Neither one keeps its own copy of the data.

| File | Used by |
| --- | --- |
| `states.json` | States/UTs with GST state codes and RTO prefixes, extra GST codes, PAN holder types. The TS build turns it into `js/src/data/generated.ts` (`npm run generate`). The Java build copies it onto the classpath. |
| `test-vectors.json` | Input and expected output for every function. **Both** the Vitest and the JUnit suites run every case. |

## Rules
- Format-only data. **No personal data about real people.** The GSTIN/PAN examples are
  registrations of large listed companies that are already public.
- When you change behaviour, add or change a test vector **first**. Then make both implementations pass it.
