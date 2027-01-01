# Judo EPP Designer - Project Documentation

## Project Overview


**Repository:** BlackBeltTechnology/judo-epp-designer
**License:** Eclipse Public License 2.0 (EPL-2.0)
**Java Version:** 21 (JavaSE-21)
**Build System:** Maven 3.9.9 with Tycho 4.0.13 (Eclipse build tooling)

1. **Eclipse Packaging Project (EPP):** Assembles a branded Eclipse RCP desktop application called "Judo Designer" that bundles modeling tools and Judo-specific language support into a single IDE product.
2. **Product Branding:** Provides custom splash screen, about dialog, launcher icons, welcome page, and UI activity filters that hide irrelevant Eclipse features (debug, search, etc.) to present a focused modeling experience.
3. **Feature Aggregation:** Collects upstream Judo ecosystem plugins (ESM/ASM metamodels, JQL/JCL language IDEs, Epsilon scripting, Sirius modeling) along with Eclipse platform features (JDT, M2E, Marketplace Client) into a single installable feature.
4. **Multi-Platform Distribution:** Builds platform-specific archives (tar.gz for Linux/macOS, zip for Windows) and native installers (NSIS .exe, .deb, .rpm) for five OS/arch combinations.

## Code Instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## Directory Structure

```
judo-epp-designer/
├── designer/                  # Eclipse plugin - product branding & UI customization
│   ├── META-INF/MANIFEST.MF   # OSGi bundle manifest
│   ├── plugin.xml              # Eclipse extension points (product, navigator filters, activities)
│   ├── plugin_customization.ini # Eclipse preference defaults
│   ├── images/                 # Splash screen, about image, branding graphics
│   └── icons/                  # Application icons (various sizes and formats)
├── designer-feature/           # Eclipse feature - dependency aggregation
│   └── feature.xml             # Feature includes and plugin dependencies
├── designer-product/           # Eclipse repository - product definition & packaging
│   ├── *.product               # Product definition file
│   ├── icons/                  # Launcher icons per platform
│   └── pom.xml                 # Installer build profiles (NSIS, deb, rpm)
├── .github/
│   └── workflows/              # GitHub Actions CI/CD pipelines
├── .mvn/
│   └── extensions.xml          # Tycho build extension registration
├── pom.xml                     # Parent POM - all version properties and P2 repositories
└── logback-test.xml            # Test logging configuration
```

## Core Modules

### Product Layer

| Module | Type | Purpose |
|--------|------|---------|
| `designer/` | `eclipse-plugin` | OSGi bundle (`hu.blackbelt.judo.eclipse.epp.package.designer`) providing product branding: splash screen, about dialog, intro page, navigator content filters (hides `*.aird` files), perspective extensions (launch actions in Sirius modeling perspective), and UI activity bindings that disable irrelevant Eclipse features |
| `designer-feature/` | `eclipse-feature` | Feature (`hu.blackbelt.judo.eclipse.epp.package.designer.feature`) aggregating the designer plugin with M2E plugins (archetype, core, JDT, profiles, sourcelookup, APT) and declaring imports on Eclipse platform, EMF, P2, Sirius, and JDT bundles |
| `designer-product/` | `eclipse-repository` | Product definition (`hu.blackbelt.judo.eclipse.epp.package.designer.product`) that materializes the full IDE with JustJ OpenJDK 21 runtime, Sirius IDE UI, JDT, M2E, Eclipse Marketplace Client, and all Judo modeling features |

## Technology Stack

### Core Technologies
- **Eclipse RCP** — Rich Client Platform base application framework
- **Eclipse Sirius** — Graphical modeling workbench (runtime IDE UI + properties)
- **Eclipse EMF** — Eclipse Modeling Framework for metamodel handling
- **Eclipse JDT** — Java Development Tools
- **Eclipse M2E** — Maven integration for Eclipse
- **Epsilon Runtime** — Model-to-model/model-to-text transformation engine (v2.8.0)
- **Judo Meta-ESM / Meta-ASM** — Judo Entity State Model and Abstract State Model metamodels
- **Judo JQL/JCL IDE** — Judo Query Language and Judo Configuration Language editor support
- **Lombok** — Java annotation processor (v1.18.34, bundled as javaagent in the product)
- **JustJ OpenJDK 21** — Bundled JRE shipped with the product

### Build & Quality
- **Maven 3.9.9** with Maven Wrapper (`./mvnw`)
- **Tycho 4.0.13** — Maven plugins for building Eclipse/OSGi artifacts
- **Flatten Maven Plugin** — CI-friendly `${revision}` versioning
- **JaCoCo** (v0.8.16) — Code coverage
- **SonarQube** (v3.9.1) — Static analysis
- **Surefire** (v3.5.1) — Test execution with `--add-opens` for Java module access

## Build Commands

```bash
# Full build (current platform only)
./mvnw clean install

# Run tests
./mvnw clean test

# Build for all platforms (as CI does)
CI=true ./mvnw clean install

# Skip sub-modules (parent-only build)
./mvnw clean install -DskipModules=true
```

### Maven Profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Activates sub-modules — enabled by default unless `-DskipModules=true` |
| `sign-artifacts` | Signs Maven artifacts with simplify4u sign-maven-plugin |
| `release-dummy` | Deploys to local `/tmp/` directory for testing |
| `release-judong` | Deploys to Nexus JudoNG snapshot/release repository |
| `release-central` | Deploys to Maven Central via OSSRH with nexus-staging-maven-plugin |
| `release-p2-judong` | Uploads product archives to P2 JudoNG repository via WebDAV |
| `target-ci` | Auto-activated when `CI=true`; builds for all 5 platform/arch targets |
| `mac-aarch64`, `mac-x86_64` | Auto-detected on macOS; targets respective architecture |
| `linux-aarch64`, `linux-x86_64` | Auto-detected on Linux; targets respective architecture |
| `windows` | Auto-detected on Windows; targets x86_64 |
| `generate-github-asciidoc-diagrams` | Generates PNG diagrams from AsciiDoc PlantUML sources |
| `update-source-code-license` | Updates EPL-2.0 license headers in Java source files |

## Key Configuration Files

| File | Purpose |
|------|---------|
| `pom.xml` | Parent POM with all Judo ecosystem version properties, P2 repository URLs, and build plugin configuration |
| `designer/plugin.xml` | Eclipse extension points: product definition, navigator content filters, perspective extensions, UI activity bindings |
| `designer/META-INF/MANIFEST.MF` | OSGi bundle manifest with required bundles and execution environment |
| `designer/plugin_customization.ini` | Default Eclipse preference overrides for the product |
| `designer-feature/feature.xml` | Feature definition listing included plugins (M2E suite) and required imports |
| `designer-product/*.product` | Product definition: launcher args, VM args, splash config, included features, OSGi start levels |
| `.mvn/extensions.xml` | Registers Tycho build extension for Maven |
| `logback-test.xml` | Logback configuration for test execution |

## Development Environment

**Required:**
- Java 21 JDK
- Maven 3.9.9+ (or use the included `./mvnw` wrapper)

**Recommended IDE:**
- Eclipse IDE (dogfooding with Judo Designer itself) or IntelliJ IDEA
- For VS Code / Zed: IDE settings are provided in `.vscode/settings.json` and `.zed/settings.json`

## Git Workflow

- **Main Branch:** `develop`
- **Release Branch:** `master`
- **Versioning:** CI-friendly `${revision}` property (default `1.0.0-SNAPSHOT`), resolved by flatten-maven-plugin
- **Branch Naming:** `feature/JNG-xxx`, `bugfix/JNG-xxx`, `support/JNG-xxx`, `hotfix/JNG-xxx`
- **Commit Rule:** Every commit must reference a JIRA ticket number (`JNG-xxx`)
- **CI/CD:** GitHub Actions with automated build, release PR creation, version bumping, and changelog generation

## Important Notes

1. **P2 Repository Resolution:** All Eclipse/Judo dependencies are resolved from P2 repositories using `mvn:` URL schemes in the parent POM. If a dependency version property is changed, verify the corresponding P2 site URL resolves correctly.
2. **Platform-Specific Builds:** Local builds only target your current OS/architecture. To build for all platforms (as CI does), set `CI=true`.
3. **Bundled JRE:** The product ships with JustJ OpenJDK 21. The JRE is pulled from `https://download.eclipse.org/justj/jres/21/updates/release/`.
4. **Lombok as Javaagent:** The product configures `-javaagent:lombok.jar` in VM arguments for all platforms. Lombok is bundled directly in the product distribution.
5. **UI Activity Filtering:** The `plugin.xml` extensively uses Eclipse UI activities to hide features not relevant to Judo modeling (debug perspectives, search views, JDT wizards, Ant, Buildship, EGit, etc.). When adding new Eclipse features, check if they need activity pattern bindings.
6. **No Application Source Code:** This project contains no Java application source code — it is purely a product packaging project. All functional code lives in the upstream Judo ecosystem modules (judo-meta-esm, judo-jql-ide-eclipse, etc.).

## Related Documentation

- [CONTRIBUTING.md](CONTRIBUTING.md) — Contribution guidelines with build commands and project structure
- [.github/CIFLOW.md](.github/CIFLOW.md) — CI/CD pipeline documentation with workflow diagrams

<!-- dox-doctrine -->
## Documentation Update Protocol (WRITE discipline)

Per-directory `AGENTS.md` files form a tree. Each directory `AGENTS.md` is the
per-file record for the files in that directory. This module-root `AGENTS.md`
holds doctrine + architecture pointers only — never a per-file index.

**Keep the root lean.** This file loads into every agent turn — every byte costs
tokens on every turn. A verbose root file buries the rules the model must follow
(signal dilution) and measurably degrades adherence; a lean file keeps doctrine
salient. Default assumption: your update does NOT belong in the root — route it
by the table below.

**Route every doc update by kind:**

| Kind of update | Goes in |
|---|---|
| New file in a directory, or its per-file detail / change history | Nearest directory `AGENTS.md`. Add a `` | `<basename>` | <purpose> | `` row, path-alphabetical. |
| Data flow, protocol, architecture rationale | `docs/architecture.md` or a `docs/<topic>.md` |
| End-user / developer setup | `README.md` |
| Cross-cutting rule every agent needs every turn (rare) | this module-root `AGENTS.md` |

**Read before editing (chain walk).** Before editing a file, read the nearest
`AGENTS.md` chain root→leaf so you know the file's recorded purpose, contracts,
and change history. Do not edit blind.

**Update after editing (closeout pass).** After changing a file, update its row
in the nearest directory `AGENTS.md`: find the file's row, update its purpose in
place; if absent, add it in path-alphabetical order. New directory → scaffold
its `AGENTS.md`. One row per file. The purpose carries a one-line summary, key
exported symbols, contracts/invariants, and `See change: <id>` history.

**Row style (caveman).** Short declarative fragments. Drop articles. Subject →
verb → object, present tense. One fact per row. Prefer concrete tokens (paths,
symbols, env vars) over prose. Keep identifiers verbatim.

**Size rule — split an over-large directory `AGENTS.md` file-based.** pi
auto-injects a directory `AGENTS.md` on every turn when cwd sits at/below it, so
an over-large directory `AGENTS.md` is not supported. Split it file-based: a row
exceeding the length threshold promotes to a per-file `<File>.AGENTS.md`
sidecar carrying that file's full detail (including every `See change:`). The
sidecar is pull-only — its name is not `AGENTS.md`, so pi never auto-injects it
— yet it stays search-indexed (`agents` doc_type). The directory `AGENTS.md`
keeps a one-line summary plus a `→ see `<File>.AGENTS.md`` pointer. Rows within
the threshold stay verbatim (lossless).

## Finding docs (READ discipline)

`kb_*` tools are faster and cheaper than raw search — they return a one-line
purpose + key exports per file, not raw bytes. **This fires on the ACTION, not
the intent** — before you `grep`/`rg` for a symbol, `cat`/read a file to learn
what it does, or chase an import, the kb call goes first. It fires **even
mid-task when you already know the file**; knowing the file does not exempt you.
When your reflex is the left column, run the right column instead:

| You're about to… | Do this FIRST instead |
|---|---|
| `grep -rn "SymbolName" src/` — find where a fn / type / const lives | `kb_search --doc-type agents "SymbolName"` — tree indexes key exports per file |
| `grep -rn "feature\|topic" src/` — how does X work / where's X handled | `kb_search "feature topic"` |
| `cat` / read a file just to learn its purpose before editing | `kb agents <path>` — one-line purpose + exports + change history |
| chase imports / callers across files | `kb_neighbors <path\|heading>` |
| read one doc section in full | `kb_get <path> <section>` |

**Fall-through (explicit):** if the kb call returns nothing relevant, `rg` /
source read is allowed — then add the missing directory `AGENTS.md` row per the
WRITE discipline. kb does NOT replace grep; it goes first.

<!-- dox-check -->
## Pull request check for `AGENTS.md` rows

Which files need a row: files in a directory that has an `AGENTS.md`. Files in the repository root need none, and files
in an existing directory without an `AGENTS.md` need none until it gets one; never add them to this file. A new source
directory gets its own `AGENTS.md`. Without the `kb_*` tools, search with `rg` and read the files directly.

`.github/workflows/dox.yml` reports on a pull request: a changed file whose row was not updated, a deleted file that still
has a row, and in `src/` also a new file without a row, a new directory without an `AGENTS.md`, and a new row that
names a missing file. It does not ask for changes to `pom.xml` rows. With `--mode warn` in the workflow it only reports, with `--mode fail` it fails the pull request.
Run it before you push: `python3 .github/scripts/check-dox.py --base origin/develop` (`origin/master` in a repository
without `develop`).

Rows still right after the change? End a commit message with an empty line and then this line:
`Dox-Unchanged: <reason>`
It counts for every unchanged row of the pull request, so read them all first.
