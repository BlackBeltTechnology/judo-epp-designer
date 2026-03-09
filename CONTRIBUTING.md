# Contributing to judo-epp-designer

This guide covers everything you need to contribute to the Judo Designer Eclipse product — an Eclipse RCP-based IDE that packages modeling tools (Sirius, Epsilon, EMF) and Judo-specific language support (JQL, JCL) into a branded desktop application.

## Prerequisites

Judo Designer is built with **JDK 21** and **Maven 3.9.9** using the **Tycho 4.0.13** build system for Eclipse/OSGi plugins.

To verify your Java installation:

```bash
java -version
# Expected: openjdk version "21.x.x" or similar JDK 21 distribution
```

To verify Maven (or use the included Maven wrapper `./mvnw`):

```bash
mvn -version
# Expected: Apache Maven 3.9.x+
```

> **Note:** The project includes a Maven wrapper (`./mvnw`) so you don't strictly need Maven installed globally.

## Project Structure

The project is a Maven multi-module build with three modules, each using Eclipse/Tycho packaging types:

```mermaid
graph TD
    A["designer<br/><i>eclipse-plugin</i><br/>Product branding & UI"] --> B["designer-feature<br/><i>eclipse-feature</i><br/>Feature aggregation"]
    B --> C["designer-product<br/><i>eclipse-repository</i><br/>Product distribution & installers"]

    style A fill:#e1f5fe
    style B fill:#fff3e0
    style C fill:#e8f5e9
```

| Module | Packaging | Responsibility |
|--------|-----------|---------------|
| `designer/` | `eclipse-plugin` | OSGi bundle with product branding: splash screen, about dialog, icons, UI customizations, and navigator filters |
| `designer-feature/` | `eclipse-feature` | Aggregates the designer plugin with upstream Judo features (ESM, ASM, JQL, JCL, Epsilon, Sirius) |
| `designer-product/` | `eclipse-repository` | Defines the `.product` file, builds platform-specific archives (tar.gz, zip) and installers (NSIS, deb, rpm) |

## Build Commands

```bash
# Full build (for current OS/architecture only)
./mvnw clean install

# Run tests only
./mvnw clean test

# Build for all platforms (as CI does)
CI=true ./mvnw clean install
```

### Build Lifecycle

The Tycho build resolves Eclipse dependencies from P2 repositories (defined as `mvn:` URLs in the root `pom.xml`), compiles OSGi bundles, assembles features, materializes the product, and archives platform-specific distributions.

```mermaid
flowchart LR
    A[Resolve P2<br/>Dependencies] --> B[Compile<br/>OSGi Bundle]
    B --> C[Package<br/>Feature]
    C --> D[Build P2<br/>Repository]
    D --> E[Materialize<br/>Product]
    E --> F[Archive<br/>Distributions]
    F -->|"profile: build-*-installer"| G[Build Installers<br/>NSIS / deb / rpm]
```

### Key Maven Profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Activates sub-modules (enabled by default) |
| `sign-artifacts` | Signs Maven artifacts for release |
| `release-judong` | Deploys to Nexus JudoNG repository |
| `release-central` | Deploys to Maven Central via OSSRH |
| `release-p2-judong` | Uploads product archives to P2 repository |
| `target-ci` | Builds for all platforms (auto-activated when `CI=true`) |
| `mac-aarch64`, `mac-x86_64`, `linux-aarch64`, `linux-x86_64`, `windows` | OS-specific target platform configuration (auto-detected) |
| `generate-github-asciidoc-diagrams` | Generates PlantUML diagrams from AsciiDoc sources |
| `update-source-code-license` | Updates EPL-2.0 license headers in source files |

## Submitting an Issue

Before submitting, search the [issue tracker](https://github.com/BlackBeltTechnology/judo-epp-designer/issues) for existing reports. When filing a bug, include:

- Output of `java -version` and `mvn -version`
- `pom.xml` or `.flattened-pom.xml` (when applicable)
- A minimal reproduction — a use-case that fails

File new issues via the [issue form](https://github.com/BlackBeltTechnology/judo-epp-designer/issues/new/choose).

## Submitting a Pull Request

This project follows [GitHub's standard forking model](https://guides.github.com/activities/forking/). Fork the project and submit pull requests against the `develop` branch.

For details on the CI/CD pipeline, see [CIFLOW.md](.github/CIFLOW.md).

## Dependency Architecture

All Eclipse dependencies are resolved from P2 repositories. Most are Maven-hosted P2 sites using `mvn:` URL schemes. The key upstream dependency is `judo-epp-common` which provides the shared Eclipse platform base.

```mermaid
graph LR
    subgraph "External Eclipse"
        Platform[Eclipse Platform]
        JDT[Eclipse JDT]
        Sirius[Sirius Runtime]
        M2E[M2E Maven Integration]
        MPC[Eclipse Marketplace Client]
    end
    subgraph "Judo Ecosystem"
        Common[judo-epp-common]
        ESM[judo-meta-esm]
        ASM[judo-meta-asm]
        JQL[judo-jql-ide-eclipse]
        JCL[judo-jcl-ide-eclipse]
        Epsilon[epsilon-runtime-eclipse]
        Expression[judo-meta-expression]
        Measure[judo-meta-measure]
    end
    subgraph "This Project"
        Designer[designer plugin]
    end

    Designer --> Common
    Designer --> ESM
    Designer --> ASM
    Designer --> JQL
    Designer --> JCL
    Designer --> Epsilon
    Designer --> Expression
    Designer --> Measure
    Common --> Platform
    Common --> JDT
    Common --> Sirius
    Common --> M2E
    Common --> MPC
```

Upstream Judo component versions are defined as properties in the root `pom.xml` (e.g., `judo-epp-common-version`, `judo-meta-esm-version`). When updating dependencies, change these properties and ensure the corresponding P2 repository URLs still resolve.
