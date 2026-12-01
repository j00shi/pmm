# PMM — Technical Documentation

*Package Manager Manager (PMM)* — Programmentwurf
This document records the architecture of PMM and the reasoning behind its design decisions. It is
technical documentation aimed at a reader evaluating the code, not an end-user manual. All class and
file references point at the accompanying source tree.

---

## 1. Purpose and scope

PMM is a cross-platform command-line application (Java 17, Maven) that provides a unified view and
control over the many package managers present on a system (Homebrew, APT, DNF, Pacman, winget,
Flatpak, Snap), and lets users register further managers without code changes. It implements:

- **scan / list** — detect managers and enumerate installed packages;
- **snapshots / diff** — persist a package set and compare two environments;
- **search** — ask every manager which ones offer a package;
- **dedupe** — find software installed through several managers;
- **sync** — migrate a snapshot onto a new machine, resolving package names against the target.

Scale: 55 production classes, ~2,900 lines of production code, 61 unit tests.

---

## 2. Architecture

PMM uses a **layered architecture** with four layers. Dependencies point strictly inward toward the
domain; the domain depends on nothing outside itself.

```mermaid
flowchart TD
    CLI["Presentation — com.ppm.cli<br/>picocli commands, output formatting"]
    APP["Application — com.ppm.application<br/>use-case services (Scan, Diff, Search, Migration…)"]
    DOM["Domain — com.ppm.domain<br/>model (VOs, entities, aggregate), repository interfaces, domain services"]
    INF["Infrastructure — com.ppm.infrastructure<br/>PM adapters, ProcessExecutor, JSON persistence"]

    CLI --> APP
    APP --> DOM
    INF --> DOM
    CLI -.wiring only.-> INF
```

**Why layered.** The application's essential complexity is in the *domain* (what a package, a
snapshot, a duplicate, a migration is) and in the *adapters* (the quirks of each manager's CLI
output). Separating these from each other and from the presentation means each can change
independently: adding a manager touches only infrastructure; changing output formatting touches only
the CLI; the comparison and resolution rules live in pure, dependency-free domain/application code.

**The dependency rule is enforced concretely.** The domain layer references neither picocli, nor
Jackson, nor `java.lang.Runtime`. Persistence is expressed in the domain only as the interface
[`SnapshotRepository`](../src/main/java/com/ppm/domain/repository/SnapshotRepository.java); its JSON
implementation lives in infrastructure. External-process execution is expressed only through the
[`ProcessExecutor`](../src/main/java/com/ppm/infrastructure/process/ProcessExecutor.java) interface.
The single place that knows every concrete type is the composition root
[`PmmServices`](../src/main/java/com/ppm/cli/support/PmmServices.java).

Two layers were required; four are implemented.

---

## 3. Domain-Driven Design

### 3.1 Ubiquitous Language

The code uses the same vocabulary a user of package managers would:

| Term | Meaning in PMM | Type in code |
| :--- | :--- | :--- |
| Package Manager | A tool that installs packages (brew, apt…) | `PackageManagerId`, adapters |
| Package / Coordinate | A named package within one manager's namespace | `PackageName`, `PackageCoordinate` |
| Installed Package | A package + the version installed | `InstalledPackage` |
| Snapshot | A captured set of installed packages at a time | `Snapshot` |
| Diff | The difference between two package sets | `DiffResult`, `VersionChange` |
| Duplicate | The same software under several managers | `DuplicateGroup` |
| Search Hit | A package a manager offers for a query | `SearchHit` |
| Migration (Plan/Item) | A plan to reproduce packages on a target manager | `MigrationPlan`, `MigrationItem` |

### 3.2 Value Objects

Value objects are immutable and compared by value. They are implemented as Java `record`s with
validation in the compact constructor, e.g.
[`PackageManagerId`](../src/main/java/com/ppm/domain/model/PackageManagerId.java) (normalises to
lower-case; rejects blanks) and
[`PackageVersion`](../src/main/java/com/ppm/domain/model/PackageVersion.java) (treats absence as a
shared `UNKNOWN`). Others: `PackageName`, `PackageCoordinate`, `InstalledPackage`, `SearchHit`,
`DiffResult`, `VersionChange`, `DuplicateGroup`, `MigrationItem`, `MigrationPlan`.

These earn their place: they remove *primitive obsession* (a manager id is no longer a bare
`String`, so `"APT"` and `"apt"` compare equal and an empty id is impossible to construct) and give
set-semantics for free — `Snapshot` deduplicates packages purely because `InstalledPackage` has
value equality.

### 3.3 Entity and Aggregate

[`Snapshot`](../src/main/java/com/ppm/domain/model/Snapshot.java) is an **entity** — it has identity
(its `name`) and a lifecycle, and two snapshots are equal iff their names match, regardless of
contents. It is also the **aggregate root** over its `InstalledPackage` entries: the set is private,
exposed only through an unmodifiable view, and mutated only via `addPackage` / `addPackages`. Callers
cannot reach in and corrupt the invariant (no duplicate entries, no nulls), which is exactly the
aggregate's job — to be the single consistency boundary for the package set.

### 3.4 Repository

[`SnapshotRepository`](../src/main/java/com/ppm/domain/repository/SnapshotRepository.java) is a
repository in the DDD sense: a collection-like interface (`save`, `findByName`, `findAll`,
`deleteByName`) over aggregates, with the storage technology hidden. The implementation
[`JsonSnapshotRepository`](../src/main/java/com/ppm/infrastructure/persistence/JsonSnapshotRepository.java)
stores one JSON file per snapshot and maps to/from a separate `SnapshotDto` so that no serialization
concern leaks into the domain model. The directory is injected, which is what lets tests use a
temp directory.

### 3.5 Domain services

Logic that does not belong to a single entity lives in stateless domain services under
`com.ppm.domain.service`: [`DuplicateDetector`](../src/main/java/com/ppm/domain/service/DuplicateDetector.java)
(groups packages by name across managers) and
[`NameMapper`](../src/main/java/com/ppm/domain/service/NameMapper.java) (classifies a source package
as resolved / ambiguous / unresolved against a target manager's candidates). Both are pure functions
of their inputs, hence trivially testable.

---

## 4. Design pattern: Strategy / Adapter + Factory

### 4.1 Problem and decision

PMM must support many managers that differ only in *how* their CLI is invoked and parsed. The naive
design concentrates this variation in conditionals; the chosen design distributes it across
polymorphic types. We apply the **Adapter** pattern (each manager's CLI is adapted to a common
interface), used as a **Strategy** (the registry selects an implementation at runtime), with a
**Factory/Registry** performing selection and detection. (Secondary patterns in the code base:
**Command** — each picocli subcommand; **Repository** — see §3.4.)

### 4.2 Before (rejected design)

```mermaid
classDiagram
    class PackageManagerService {
        +listInstalled(PmType) List~InstalledPackage~
        +search(PmType, String) List~SearchHit~
        +install(PmType, String) boolean
    }
    class PmType {
        <<enum>>
        BREW
        APT
        DNF
        ...
    }
    PackageManagerService ..> PmType : switches on
    note for PackageManagerService "Every method is a switch over PmType.\nAdding a manager edits all three methods.\nParsing + process I/O all in one class."
```

This concentrates three code smells (see §6): a long method per operation, a repeated `switch`, and
duplicated parsing/`Runtime.exec` logic. Adding a manager forces edits across every method —
a direct violation of the Open/Closed Principle.

### 4.3 After (implemented design)

```mermaid
classDiagram
    class PackageManagerAdapter {
        <<interface>>
        +id() PackageManagerId
        +displayName() String
        +isAvailable() boolean
        +listInstalled() List~InstalledPackage~
        +search(String) List~SearchHit~
        +install(PackageName) boolean
    }
    class AbstractProcessAdapter {
        <<abstract>>
        #run(String...) ProcessResult
        #runLines(String...) List~String~
        #pkg(name, version) InstalledPackage
        +isAvailable() boolean
    }
    class HomebrewAdapter
    class AptAdapter
    class DnfAdapter
    class PacmanAdapter
    class WingetAdapter
    class FlatpakAdapter
    class SnapAdapter
    class ConfigurableAdapter
    class PackageManagerRegistry {
        +builtinAdapters(ProcessExecutor)$ List
        +available() List~PackageManagerAdapter~
        +find(PackageManagerId) Optional
    }
    class ProcessExecutor {
        <<interface>>
        +execute(List~String~) ProcessResult
    }

    PackageManagerAdapter <|.. AbstractProcessAdapter
    AbstractProcessAdapter <|-- HomebrewAdapter
    AbstractProcessAdapter <|-- AptAdapter
    AbstractProcessAdapter <|-- DnfAdapter
    AbstractProcessAdapter <|-- PacmanAdapter
    AbstractProcessAdapter <|-- WingetAdapter
    AbstractProcessAdapter <|-- FlatpakAdapter
    AbstractProcessAdapter <|-- SnapAdapter
    AbstractProcessAdapter <|-- ConfigurableAdapter
    AbstractProcessAdapter o--> ProcessExecutor
    PackageManagerRegistry o--> PackageManagerAdapter
```

Now adding a manager means adding one class; no existing code changes. The `ConfigurableAdapter`
proves the extensibility: an entire manager can be added at *runtime* from a JSON definition. The
registry is the factory that detects which managers exist (`available()`) and resolves an id to its
strategy (`find()`).

---

## 5. Programming principles

### 5.1 SOLID

- **S (Single Responsibility).** Each class has one reason to change: an adapter changes when its
  manager's output format changes; `DiffService` when comparison rules change; `TablePrinter` when
  output layout changes. Serialization lives in `JsonSnapshotRepository`/`SnapshotDto`, not in the
  `Snapshot` entity.
- **O (Open/Closed).** New managers extend behaviour by adding an adapter (or a JSON definition),
  without modifying the registry, services or commands — the central payoff of §4.
- **L (Liskov).** Every `PackageManagerAdapter` is fully substitutable; services depend only on the
  interface contract and treat all adapters identically (e.g. `SearchService` iterates
  `registry.available()` without special-casing).
- **I (Interface Segregation).** Interfaces are small and focused: `ProcessExecutor` has one method;
  `SnapshotRepository` exposes only snapshot operations.
- **D (Dependency Inversion).** High-level policy depends on abstractions: adapters depend on
  `ProcessExecutor`, not `ProcessBuilder`; the application depends on `SnapshotRepository`, not on
  Jackson. Concrete types are injected by the `PmmServices` composition root.

### 5.2 GRASP — coupling and cohesion

- **Low coupling.** The domain has zero dependencies on frameworks; the dependency rule (§2) keeps
  picocli, Jackson and process I/O at the edges. Services receive collaborators by constructor
  injection, so they are coupled to interfaces, not implementations.
- **High cohesion.** Packages group by responsibility (`domain.model`, `domain.service`,
  `infrastructure.pm`, `infrastructure.persistence`). The `ProcessExecutor` seam concentrates all
  OS-process interaction in one small type.
- **Controller / Pure Fabrication / Indirection.** The picocli commands are thin controllers;
  `PmmServices` is a pure-fabrication composition root; `ProcessExecutor` and `SnapshotRepository`
  are indirection points that decouple the core from I/O.

### 5.3 DRY

Shared behaviour is lifted into `AbstractProcessAdapter` (PATH-based availability detection, running
the executable, tokenising output, building value objects) so the seven adapters implement only what
is genuinely different — their parsing. Within `WingetAdapter`, the fixed-width table parser is
shared by both `listInstalled` and `search` via one private `parseTable` method (see §6.3).

---

## 6. Refactoring

### 6.1 Code smells identified

1. **Switch statements / type codes** — selecting behaviour by manager type in one service.
2. **Long method** — each such operation accreting per-manager parsing.
3. **Duplicated code** — the same "run executable, read lines" logic repeated per manager.
4. **Primitive obsession** — manager ids, names and versions as bare `String`s.
5. **Feature envy / untestable I/O** — business code reaching directly into `Runtime.exec`.

### 6.2 Refactoring 1 — *Replace Conditional with Polymorphism*

The `switch (managerType)` design of §4.2 was replaced by the `PackageManagerAdapter` hierarchy of
§4.3. This removes smells 1–3 and realises the design pattern. Benefit: the Open/Closed property and
isolated, per-manager testing.

### 6.3 Refactoring 2 — *Extract Class / Introduce Interface* (`ProcessExecutor`)

Direct `ProcessBuilder`/`Runtime` calls were extracted behind the `ProcessExecutor` interface, with
`DefaultProcessExecutor` as the production implementation. This removes smell 5 and is the single
most valuable refactoring for testing: every adapter is now unit-tested against a **mocked**
`ProcessExecutor` returning canned output, so no real `brew`/`apt`/… process runs in the test suite.

*Supporting refactorings:* *Introduce Parameter Object* produced `PackageCoordinate` (removing
primitive obsession, smell 4); *Extract Method* produced `WingetAdapter.parseTable`, de-duplicating
the list/search column parsing.

---

## 7. Unit tests

61 tests (`mvn test`) across 13 test classes. Highlights:

- **Mocks (required).** `ProcessExecutor` is mocked with Mockito in `AdapterParsingTest`,
  `AdapterSearchParsingTest` and `ConfigurableAdapterTest` to feed canned manager output.
  `ScanServiceTest`/`MigrationServiceTest` mock adapters and the repository and use `verify(...)` to
  assert interactions (e.g. the repository is saved to; an already-installed package is never
  re-queried).
- **ATRIP.** Tests are *Automatic* (Surefire/JUnit 5), *Thorough* (happy path plus edge cases:
  blank/unknown versions, header-line skipping, missing executable, unknown manager),
  *Repeatable/Independent* (no shared mutable state; `@TempDir` for the repository; a mocked executor
  for adapters), *Professional* (small, intention-revealing, self-validating assertions — no console
  inspection).
- **Coverage.** JaCoCo reports **84 % line coverage of the logic layers** (domain/application/
  infrastructure); `com.ppm.domain.service` is at 100 %. The thin picocli presentation layer is
  excluded from the metric and is instead validated by end-to-end runs. Report:
  `target/site/jacoco/index.html`.

---

## 8. Dependencies

Kept deliberately minimal (the product ships two runtime libraries; the other two are test-only and
never packaged):

| Library | Scope | Role | Why kept |
| :--- | :--- | :--- | :--- |
| picocli | runtime | Subcommand parsing + help | Correct, declarative CLI; alternative is ~200 LOC of hand-rolled parsing |
| Jackson (databind) | runtime | Snapshot JSON (de)serialization | Avoids hand-writing a JSON parser (error-prone) |
| JUnit 5 | test | Test runner / assertions | Standard; enables the coverage report |
| Mockito | test | Mocks + interaction verification | Directly satisfies the "mocks" requirement |

---

## 9. Build and run

```bash
mvn clean package          # compiles, tests, builds target/pmm.jar
java -jar target/pmm.jar --help
```

Build with a JDK in the 17–21 range (the project targets Java 17; JaCoCo does not yet instrument the
newest JDKs). Snapshots and the optional `custom-pms.json` live under `~/.pmm` (overridable via
`PMM_HOME`).
