// Generates src/data/generated.ts from the shared /data/states.json.
// Run with `npm run generate`. CI fails if the committed file is out of date.
import { readFileSync, writeFileSync } from 'node:fs';

const source = new URL('../../data/states.json', import.meta.url);
const target = new URL('../src/data/generated.ts', import.meta.url);
const data = JSON.parse(readFileSync(source, 'utf8'));
delete data.$comment;

const out = `// AUTO-GENERATED from /data/states.json by scripts/generate-data.mjs. Do not edit by hand.
import type { ReferenceData } from './types';

export const DATA: ReferenceData = ${JSON.stringify(data, null, 2)};
`;
writeFileSync(target, out);
console.log('Wrote', target.pathname);
