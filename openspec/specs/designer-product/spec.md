# designer-product Specification

## Purpose

The designer product module builds the final Judo Designer application by materializing the Eclipse product definition into platform-specific distributions and installers. It produces a fully self-contained IDE with a bundled JDK 21 runtime.

## Architecture

The module uses `eclipse-repository` packaging and consists of:
- `hu.blackbelt.judo.eclipse.epp.package.designer.product` — Eclipse product definition file specifying included features, launcher configuration, VM arguments, and OSGi start levels
- `pom.xml` — Maven/Tycho build configuration with profiles for NSIS, deb, and rpm installer generation
- `icons/` — Platform-specific launcher icons (xpm, icns, ico)

The product is built in phases: P2 repository assembly → product materialization → archive creation → optional installer packaging.

Key included features:
- `org.eclipse.justj.openjdk.hotspot.jre.full.stripped` (bundled JRE, root install mode)
- `hu.blackbelt.judo.eclipse.epp.package.designer.feature` (this project's feature, root install mode)
- `hu.blackbelt.judo.meta.esm.feature` + `hu.blackbelt.judo.meta.esm.designer.feature` (ESM metamodel and designer)
- `org.eclipse.platform`, `org.eclipse.jdt` (Eclipse base)
- `org.eclipse.sirius.runtime.ide.ui`, `org.eclipse.sirius.properties.feature` (Sirius modeling)
- `hu.blackbelt.judo.jql.ide.eclipse.feature`, `hu.blackbelt.judo.jcl.ide.eclipse.feature` (language IDEs)
- `hu.blackbelt.judo.meta.expression.feature`, `hu.blackbelt.judo.meta.measure.feature` (expression and measure support)
- `org.eclipse.m2e.logback.feature`, `org.eclipse.m2e.pde.feature` (M2E extras)
- `org.eclipse.epp.mpc` (Eclipse Marketplace Client)

## Requirements

### Requirement: Product SHALL include a bundled JDK 21 runtime

The product SHALL install `org.eclipse.justj.openjdk.hotspot.jre.full.stripped` as a root feature so that the IDE ships with its own Java runtime and does not depend on the system JDK.

#### Scenario: Product runs without system JDK
- **GIVEN** a machine with no JDK installed
- **WHEN** the user launches `judo-designer` from the extracted archive
- **THEN** the application starts using the bundled JustJ OpenJDK 21 runtime

### Requirement: Product SHALL configure appropriate JVM arguments

The product SHALL specify VM arguments for memory, garbage collection, and Java module access.

#### Scenario: Default JVM settings applied
- **WHEN** the Judo Designer product launches
- **THEN** the JVM is configured with `-Xms512m -Xmx2048m -XX:+UseG1GC -XX:+UseStringDeduplication --add-modules=ALL-SYSTEM -Dosgi.requiredJavaVersion=21`

#### Scenario: Lombok javaagent configured per platform
- **GIVEN** the product is running on Linux
- **WHEN** the JVM starts
- **THEN** `-javaagent:lombok.jar` is passed as a VM argument

### Requirement: Product SHALL set default workspace location

The product SHALL configure `osgi.instance.area.default` to `@user.home/judo-designer-workspace` so that new users get a predictable workspace location.

#### Scenario: First launch uses default workspace
- **GIVEN** the user has never launched Judo Designer before
- **WHEN** the product starts
- **THEN** the workspace is created at `~/judo-designer-workspace`

### Requirement: Product SHALL build platform-specific distributions

The build SHALL produce archives for five platform/architecture combinations: Linux GTK x86_64, Linux GTK aarch64, macOS Cocoa x86_64, macOS Cocoa aarch64, and Windows x86_64.

#### Scenario: CI build produces all platform archives
- **GIVEN** the build runs with `CI=true`
- **WHEN** the `designer-product` module completes the `verify` phase
- **THEN** tar.gz archives are produced for Linux and macOS, and a zip archive is produced for Windows

### Requirement: Product SHALL support native installer generation

Build profiles SHALL exist to produce native installers: NSIS (.exe) for Windows, .deb packages for Debian/Ubuntu, and .rpm packages for Red Hat/Fedora.

#### Scenario: Windows installer built with NSIS profile
- **GIVEN** the `build-windows-installer` profile is activated
- **WHEN** the build completes
- **THEN** an NSIS-based `.exe` installer is produced for the Judo Designer product

### Requirement: Product SHALL configure OSGi start levels

The product SHALL define start levels for core OSGi bundles to ensure proper framework initialization order.

#### Scenario: OSGi framework boots correctly
- **WHEN** the product starts
- **THEN** `org.eclipse.equinox.simpleconfigurator` starts at level 1, `org.apache.felix.scr` and `org.eclipse.equinox.common` start at level 2, and `org.eclipse.core.runtime` starts at level 4

### Requirement: Product SHALL include all Judo modeling features

The product SHALL include ESM metamodel, ESM designer, JQL IDE, JCL IDE, expression support, and measure support features to provide a complete Judo modeling environment.

#### Scenario: Judo model creation available
- **GIVEN** the Judo Designer product is installed
- **WHEN** the user opens the New wizard
- **THEN** Judo ESM model creation wizards from `hu.blackbelt.judo.meta.esm.designer.feature` are available
