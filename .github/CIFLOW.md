# Development Version and Branch Handling

This document describes the branching strategy, version numbering, and CI/CD pipeline for the Judo Designer project. The workflow is based on GitFlow and automated through GitHub Actions.

## Branches

The project uses a [GitFlow](https://www.atlassian.com/git/tutorials/comparing-workflows/gitflow-workflow) branching model with the following branch types:

| Branch Pattern | Base | Purpose |
|---------------|------|---------|
| `develop` | — | Main development branch; contains the latest sources of the active version |
| `feature/JNG-NUMBER_short_summary` | `develop` | New features to be included in the active version |
| `(release/)X.Y.Z` | `develop` | Release branches for stabilization before release (`release/` prefix reserved for CI) |
| `bugfix/JNG-NUMBER_short_summary` | release branch | Bug fixes applied during release testing; must be forward-merged to newer release and develop branches |
| `support/JNG-NUMBER_short_summary` | release branch | Minor enhancements to a previous release; merged back to release branch when the update ships |
| `hotfix/JNG-NUMBER_short_summary` | `master` | Urgent fixes applied to both master and develop |
| `master` | — | Contains the latest released sources |

```mermaid
gitGraph
    commit id: "initial"
    branch develop
    checkout develop
    commit id: "dev-1"
    branch feature/JNG-1
    commit id: "feat-1"
    commit id: "feat-2"
    checkout develop
    merge feature/JNG-1 id: "merge-feat"
    commit id: "dev-2"
    branch release/1.0-beta1
    commit id: "rc-1"
    branch bugfix/JNG-4
    commit id: "fix-1"
    checkout release/1.0-beta1
    merge bugfix/JNG-4 id: "merge-fix"
    checkout develop
    merge release/1.0-beta1 id: "merge-release"
    checkout master
    merge release/1.0-beta1 id: "release-1.0"
```

## Version Numbers

Version numbers follow semantic versioning with these rules:

| Action | Version Change |
|--------|---------------|
| Start a `feature/` branch | No version change |
| Start a release branch from `develop` | 2nd number (minor) of `develop` increases |
| Start a `bugfix/` branch | No version change (fixes are applied to the release branch pre-release) |
| Start a `support/` branch | 3rd number (patch) increases — used for minor updates to a previous release |
| Start a `hotfix/` branch | 4th number increases — applied to both release and master branches |

## GitHub Actions CI/CD Pipeline

The CI pipeline consists of four main workflows that trigger each other in a chain:

```mermaid
flowchart TD
    subgraph "Triggers"
        T1["Push to develop"]
        T2["PR to develop / master /<br/>increment/* / release/*"]
        T3["Manual trigger<br/>with version"]
        T4["Push to master"]
        T5["Push merge-pr/* tag"]
    end

    subgraph "Workflows"
        Build["build.yml<br/>Build & Deploy"]
        Release["release.yml<br/>Create Release PRs"]
        MergePR["merge-pr-tagged.yml<br/>Merge PR by Tag"]
        CreateRelease["create-release-on-master.yml<br/>Create GitHub Release"]
    end

    T1 --> Build
    T2 --> Build
    T3 --> Release
    T4 --> CreateRelease
    T5 --> MergePR

    Build -->|"increment/*, release/*<br/>creates merge-pr/ tag"| MergePR
    Release -->|"creates PRs,<br/>triggers build"| Build
    MergePR -->|"master merge"| CreateRelease
    MergePR -->|"develop squash"| Build
```

### build.yml

Triggered on push to `develop` or pull requests targeting `develop`, `master`, `increment/*`, or `release/*`.

```mermaid
flowchart TD
    A["Push / PR event"] --> B{"Base branch?"}
    B -->|"master, release/*"| C["Set version from pom.xml<br/>(without -SNAPSHOT)"]
    B -->|"develop, increment/*"| D["Set version:<br/>major.minor.qualifier.date_commitId_branch"]
    C --> E["Build & deploy to Nexus"]
    D --> E
    E --> F["Create git tag<br/>v&lt;version&gt;"]
    F --> G{"Base branch?"}
    G -->|"increment/*, release/*"| H["Create merge-pr/&lt;version&gt; tag"]
    H --> I["Triggers merge-pr-tagged.yml"]
    G -->|"develop"| J["Build changelog"]
    J --> K["Create GitHub prerelease"]
```

### release.yml

Triggered manually with an optional version parameter (`auto` uses the pom.xml version without `-SNAPSHOT`).

```mermaid
flowchart TD
    A["Manual trigger<br/>with version"] --> B{"Version = 'auto'?"}
    B -->|Yes| C["Read version from pom.xml<br/>(strip -SNAPSHOT)"]
    B -->|No| D["Use provided version"]
    C --> E["Set next version =<br/>qualifier + 1"]
    D --> E
    E --> F["Create PR to master<br/>with release version"]
    E --> G["Create PR to develop<br/>with next version"]
    F --> H["Triggers build.yml"]
    G --> I["Triggers build.yml"]
```

### merge-pr-tagged.yml

Triggered when a `merge-pr/*` tag is pushed (created by `build.yml`).

```mermaid
flowchart TD
    A["merge-pr/* tag pushed"] --> B["Extract version from tag"]
    B --> C{"Version format?"}
    C -->|"major.minor.qualifier<br/>(release)"| D["Merge PR to master"]
    C -->|"other<br/>(development)"| E["Squash PR to develop"]
    D --> F["Triggers create-release-on-master.yml"]
    E --> G["Triggers build.yml"]
    D --> H["Delete merge-pr/ tag"]
    E --> H
```

### create-release-on-master.yml

Triggered on push to `master` (after a release merge).

```mermaid
flowchart TD
    A["Push to master"] --> B["Get version from tag"]
    B --> C["Build changelog"]
    C --> D["Create GitHub release<br/>(latest)"]
```

## Development Rules

> **Important:** There is no commit without a ticket number. Every pull request and commit must reference a JIRA ticket in the format `JNG-xxx`.

Issue tracking is done in [JIRA](https://blackbelt.atlassian.net/jira/dashboards).
