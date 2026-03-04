# designer-plugin Specification

## Purpose

The designer plugin (`hu.blackbelt.judo.eclipse.epp.package.designer`) is an Eclipse/OSGi bundle that provides product branding, UI customizations, and navigator content filtering for the Judo Designer IDE.

## Architecture

The plugin is defined by three key files:
- `META-INF/MANIFEST.MF` — OSGi bundle manifest declaring required bundles (Eclipse Platform, EMF, P2, Sirius, JDT)
- `plugin.xml` — Eclipse extension points for product definition, navigator filters, perspective extensions, and UI activity bindings
- `plugin_customization.ini` — Default Eclipse preference overrides

The plugin contributes to four extension points:
1. `org.eclipse.core.runtime.products` — Product definition with branding properties
2. `org.eclipse.ui.navigator.navigatorContent` — Common filter to hide `*.aird` files
3. `org.eclipse.ui.navigator.viewer` — Binds the aird filter to the Sirius Model Explorer
4. `org.eclipse.ui.perspectiveExtensions` — Adds launch action set to the Sirius modeling perspective
5. `org.eclipse.ui.activities` — Disables irrelevant Eclipse UI contributions

## Requirements

### Requirement: Product branding SHALL define the Judo Designer identity

The product extension SHALL configure application name, splash screen, about dialog image, intro branding, and CSS theme properties.

#### Scenario: Application startup displays Judo branding
- **GIVEN** the Judo Designer product is launched
- **WHEN** the splash screen is displayed
- **THEN** it uses the splash from `hu.blackbelt.judo.eclipse.epp.package.designer` with foreground color `#FF5800`, progress rect `2,290,448,10`, and message rect `7,265,320,20`

#### Scenario: About dialog shows product information
- **GIVEN** the user opens Help > About Judo Designer
- **WHEN** the about dialog renders
- **THEN** it displays the `images/about.png` image and the `%productAbout` text from plugin.properties

### Requirement: Navigator SHALL hide Sirius representation files

The `*.aird` files (Sirius analysis/representation files) SHALL be hidden by default in the Sirius Model Explorer to reduce clutter.

#### Scenario: Aird files hidden in Model Explorer
- **GIVEN** a project contains `*.aird` files
- **WHEN** the user views the project in the Sirius Model Explorer (`org.eclipse.sirius.ui.tools.views.model.explorer`)
- **THEN** `*.aird` files are not visible (filter `hideAird` is active by default)

### Requirement: Modeling perspective SHALL include launch actions

The Sirius modeling perspective (`org.eclipse.sirius.ui.tools.perspective.modeling`) SHALL include the debug launch action set to enable Run/Debug capabilities within the modeling perspective.

#### Scenario: Run menu available in modeling perspective
- **GIVEN** the user is in the Sirius Modeling perspective
- **WHEN** the user looks at available action sets
- **THEN** `org.eclipse.debug.ui.launchActionSet` is available

### Requirement: UI activities SHALL hide non-modeling Eclipse features

The plugin SHALL use Eclipse UI activity bindings to disable contributions from plugins irrelevant to Judo modeling, presenting a focused IDE experience.

#### Scenario: Debug perspective is hidden
- **GIVEN** the Judo Designer product is running
- **WHEN** the user opens the perspective switcher
- **THEN** the Debug perspective (`org.eclipse.debug.ui.DebugPerspective`), Java perspective (`org.eclipse.jdt.ui.JavaPerspective`), and PDE perspective (`org.eclipse.pde.ui.PDEPerspective`) are not listed

#### Scenario: Irrelevant wizards are hidden
- **GIVEN** the Judo Designer product is running
- **WHEN** the user opens File > New
- **THEN** generic wizards like New Project, New File, New Folder, and XML/HTML/CSS wizards are not shown

### Requirement: Bundle SHALL declare JavaSE-21 execution environment

The OSGi bundle manifest SHALL specify `Bundle-RequiredExecutionEnvironment: JavaSE-21` to ensure the plugin runs on JDK 21.

#### Scenario: Bundle resolves on JDK 21 runtime
- **GIVEN** the Eclipse runtime has JustJ OpenJDK 21 available
- **WHEN** the OSGi framework resolves bundle `hu.blackbelt.judo.eclipse.epp.package.designer`
- **THEN** the bundle resolves successfully against the JavaSE-21 execution environment
