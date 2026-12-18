# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses
[Semantic Versioning](https://semver.org/). The npm package and the Maven artifacts share one version number.

## [Unreleased]

## [0.1.0] - 2026-12-18

### Added
- Validators with stable reason codes, in TypeScript and Java: GSTIN (GSTN mod-36 check digit),
  PAN (holder type), IFSC, Indian mobile (with `+91` normalisation), PIN code, UPI ID, vehicle
  registration (including BH series).
- Formatting: Indian digit grouping, rupees, number to words (lakh/crore), rupees to words,
  short form (`1.25 Cr`, `1.5 L`).
- Reference data: 36 states and union territories with GST state codes and RTO prefixes, and PAN holder types.
- Shared `data/test-vectors.json` run by both the Vitest and the JUnit suites.
- `@techbelievers/india-utils` npm package (ESM + CJS + types, zero dependencies).
- `io.github.techbelievers:india-utils` Java 17+ library (zero dependencies).
- `io.github.techbelievers:india-utils-spring-boot-starter` with `@ValidGstin`, `@ValidPan`, `@ValidIfsc`,
  `@ValidIndianMobile`, `@ValidPincode`, `@ValidUpiId` and an auto-configured `IndianFormatter` bean.

[Unreleased]: https://github.com/techbelievers/india-utils/compare/v0.1.0...HEAD
[0.1.0]: https://github.com/techbelievers/india-utils/releases/tag/v0.1.0
