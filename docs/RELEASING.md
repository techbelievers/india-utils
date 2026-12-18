# Releasing

The npm package and the two Maven artifacts **always share one version** (`0.1.0`, `0.2.0`, …).
Releases come from the `v*.*.*` git tag through [`.github/workflows/release.yml`](../.github/workflows/release.yml).
The manual commands are also given below for your first release, or for when CI is unavailable.

| Artifact | Registry | Built from |
| --- | --- | --- |
| `@techbelievers/india-utils` | npm | `js/` |
| `io.github.techbelievers:india-utils-parent` (pom) | Maven Central | `java/pom.xml` |
| `io.github.techbelievers:india-utils` | Maven Central | `java/core` |
| `io.github.techbelievers:india-utils-spring-boot-starter` | Maven Central | `java/spring-boot-starter` |

---

## One-time setup

### 1. GitHub repository

```bash
cd india-utils
gh repo create techbelievers/india-utils --public --source . --description "Validate and format Indian data (GSTIN, PAN, IFSC, UPI, mobile, PIN, vehicle numbers, lakh/crore) for TypeScript and Java/Spring Boot"
git push -u origin main
```

Then, in **Settings**:
- **General → Features:** enable Discussions (the issue template links to it).
- **Branches:** protect `main`. Require PRs, require the `CI` checks, and allow squash merge only.
- **Code security:** enable private vulnerability reporting, Dependabot alerts and secret scanning.
- **Environments:** create an environment named `release`. Optionally require yourself as a reviewer, so every publish needs one click.
- **Topics:** `india`, `gstin`, `gst`, `pan`, `ifsc`, `upi`, `validation`, `typescript`, `java`, `spring-boot`, `hacktoberfest`.

### 2. npm

1. Create an npm account and log in: `npm login`.
2. The scope `@techbelievers` must belong to you. Use either an npm **user** named `techbelievers`, or create a
   free **organization** named `techbelievers` at https://www.npmjs.com/org/create.
3. Enable 2FA on the account.
4. For CI publishing, pick **one** of these:
   - **Trusted publishing (recommended, no token):** do the first publish manually (see below). Then on
     npmjs.com go to the package → Settings → Trusted publishing → GitHub Actions. Set repository
     `techbelievers/india-utils`, workflow `release.yml` and environment `release`.
   - **Token:** create a *granular access token* with publish rights on `@techbelievers/india-utils`. Save it as the
     repository secret `NPM_TOKEN`.

### 3. Maven Central (Sonatype Central Portal)

1. Sign in at https://central.sonatype.com (GitHub login is fine).
2. **Namespace `io.github.techbelievers`.** Because you signed in with the GitHub account
   `techbelievers`, Central verifies this namespace for you. Check that it shows as *Verified* under
   **Namespaces**. If not, add it and follow the GitHub verification step: create the temporary public
   repository it names, then click *Verify*. (The Java package names stay `com.techbelievers.indiautils`.
   Central does not require them to match the groupId.)
3. Under **Account → Generate User Token**, create a token. You get a username and a password.
4. Create a GPG signing key and publish the public half:

   ```bash
   gpg --quick-generate-key "Raj Patil <info@techbelievers.com>" ed25519 sign 3y
   gpg --list-secret-keys --keyid-format=long      # note the key id
   gpg --keyserver keys.openpgp.org --send-keys <KEY_ID>
   gpg --keyserver keyserver.ubuntu.com --send-keys <KEY_ID>
   ```

   keys.openpgp.org sends a verification email. Click the link so the key is searchable.
5. For **local** publishing, add to `~/.m2/settings.xml`:

   ```xml
   <settings>
     <servers>
       <server>
         <id>central</id>
         <username>TOKEN_USERNAME</username>
         <password>TOKEN_PASSWORD</password>
       </server>
     </servers>
   </settings>
   ```

6. For **CI** publishing, add these repository secrets (Settings → Secrets and variables → Actions):

   | Secret | Value |
   | --- | --- |
   | `MAVEN_CENTRAL_USERNAME` | token username |
   | `MAVEN_CENTRAL_PASSWORD` | token password |
   | `MAVEN_GPG_PRIVATE_KEY` | `gpg --armor --export-secret-keys <KEY_ID>` |
   | `MAVEN_GPG_PASSPHRASE` | the key's passphrase |

The `release` profile in `java/pom.xml` attaches sources and javadoc, signs with GPG and uploads with
`central-publishing-maven-plugin`. `autoPublish` is **false**, so every upload waits in the Central Portal
for you to click **Publish**. Set it to `true` once you trust the pipeline.

---

## Every release

### 1. Prepare (in a PR)

```bash
git switch -c release/0.2.0

# bump all versions together
cd js && npm version 0.2.0 --no-git-tag-version && cd ..
cd java && ./mvnw -q versions:set -DnewVersion=0.2.0 -DgenerateBackupPoms=false && cd ..
```

- In `CHANGELOG.md`, rename `## [Unreleased]` to `## [0.2.0] - YYYY-MM-DD`, add a new empty
  `## [Unreleased]` above it, and update the compare links at the bottom.
- Update the version numbers in the README install snippets.
- Check locally:

  ```bash
  (cd js && npm ci && npm run lint && npm run typecheck && npm run coverage && npm run build && npm pack --dry-run)
  (cd java && ./mvnw -B verify && ./mvnw -B -Prelease -Dgpg.skip -DskipTests package)
  ```

- Commit `chore(release): 0.2.0`, open the PR and merge it once CI is green.

How to pick the version (SemVer, while in 0.x): `feat` → minor, `fix` → patch, and breaking changes
(renamed functions or reason codes, changed behaviour of an existing validator) → minor, called out as
**BREAKING** in the changelog. From 1.0.0 onward, breaking changes go to major.

### 2. Tag → CI publishes

```bash
git switch main && git pull
git tag -a v0.2.0 -m "v0.2.0"
git push origin v0.2.0
```

The `Release` workflow then:
1. Checks that the tag, `js/package.json` and `java/pom.xml` versions all match.
2. Publishes to npm with provenance.
3. Signs and uploads to the Central Portal. **Go to https://central.sonatype.com/publishing and click *Publish*.**
   Artifacts appear on Maven Central (search) about 10–30 minutes later.
4. Creates a GitHub Release with the CHANGELOG section.

### 2b. Manual publish (first release, or without CI)

```bash
# npm
cd js
npm ci && npm test
npm publish --access public        # prepack builds dist/ and copies LICENSE
cd ..

# Maven Central (uses ~/.m2/settings.xml and your local gpg-agent)
cd java
./mvnw -B -Prelease deploy
# then click Publish on https://central.sonatype.com/publishing
cd ..

git tag -a v0.1.0 -m "v0.1.0" && git push origin v0.1.0
gh release create v0.1.0 --title v0.1.0 --notes-from-tag
```

### 3. After the release

- Check https://www.npmjs.com/package/@techbelievers/india-utils and
  https://central.sonatype.com/artifact/io.github.techbelievers/india-utils.
- Install it in a scratch project (`npm i @techbelievers/india-utils`, and a Spring Boot app with the starter).
- Announce it: GitHub Discussions, LinkedIn, dev.to / Hashnode, r/developersIndia.

## If something goes wrong

- **npm:** you can `npm deprecate @techbelievers/india-utils@0.2.0 "reason"`. Unpublishing is only allowed
  within 72 hours and the version number can never be reused. Publish a patch instead.
- **Maven Central:** releases are permanent. If validation fails in the portal, *Drop* the deployment,
  fix the problem and deploy again. If a broken release went out, publish a patch version.
