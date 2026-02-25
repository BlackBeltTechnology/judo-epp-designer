# designer-feature Specification

## Purpose

The designer feature (`hu.blackbelt.judo.eclipse.epp.package.designer.feature`) aggregates the designer plugin with all M2E (Maven integration) plugins and declares dependency imports on the Eclipse platform, EMF, P2, Sirius, and JDT bundles required by the Judo Designer IDE.

## Architecture

The feature is defined by `feature.xml` which contains:
- A single included plugin: `hu.blackbelt.judo.eclipse.epp.package.designer` (the branding plugin)
- 20+ M2E plugins bundled directly (archetype, core, JDT, editor, profiles, sourcelookup, APT, etc.)
- Import declarations for required Eclipse platform bundles with version ranges

The feature uses `org.eclipse.license` as its license feature and is provided by BlackBelt Technology.

## Requirements

### Requirement: Feature SHALL include the designer branding plugin

The feature SHALL include the `hu.blackbelt.judo.eclipse.epp.package.designer` plugin to provide product branding in the installed product.

#### Scenario: Branding plugin installed with feature
- **WHEN** the `hu.blackbelt.judo.eclipse.epp.package.designer.feature` is installed via P2
- **THEN** the `hu.blackbelt.judo.eclipse.epp.package.designer` plugin is present and resolved

### Requirement: Feature SHALL bundle M2E Maven integration plugins

The feature SHALL include all M2E plugins necessary for Maven project support: archetype handling, core functionality, JDT integration, POM editor, profiles, source lookup, and APT annotation processing.

#### Scenario: Maven project import works
- **GIVEN** the Judo Designer feature is installed
- **WHEN** the user imports a Maven project
- **THEN** M2E core (`org.eclipse.m2e.core`), JDT integration (`org.eclipse.m2e.jdt`), and editor (`org.eclipse.m2e.editor`) plugins are available

#### Scenario: APT annotation processing is available
- **GIVEN** the Judo Designer feature is installed
- **WHEN** a Maven project uses annotation processors (e.g., Lombok)
- **THEN** `org.eclipse.m2e.apt.core` and `org.eclipse.m2e.apt.ui` plugins handle annotation processing configuration

### Requirement: Feature SHALL declare compatible Eclipse platform dependencies

The feature SHALL declare import requirements on Eclipse platform bundles with minimum version constraints using `compatible` or `greaterOrEqual` match rules.

#### Scenario: Feature resolves against target platform
- **GIVEN** an Eclipse platform with EMF 2.10+, P2 2.0+, and JDT available
- **WHEN** the P2 resolver checks feature dependencies
- **THEN** all import requirements in `feature.xml` are satisfied

### Requirement: Feature SHALL use Eclipse license

The feature SHALL reference `org.eclipse.license` as its license feature to inherit the standard Eclipse licensing terms.

#### Scenario: License displayed during installation
- **WHEN** a user installs the feature via P2 update site
- **THEN** the Eclipse license terms from `org.eclipse.license` are presented for acceptance
