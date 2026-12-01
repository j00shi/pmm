**Project Name**: Package Manager Manager (PMM)

**Project Description**: There is a wide variety of package managers with different purposes as well as different ways to install and manage programs/packages. Therefore, it can be difficult to keep track of all the packages that are currently installed on the system. Most PMs operate independently, and many operating systems don't offer a centralized overview. Some projects like UniGetUI, Shelly or mpm already aim to do this.

A few things should set our program apart: For one, it should help with platform and PM migration. For example, when you're using Debian and you want to migrate to Fedora you will likely need to switch from the `apt` to `dnf`. Since packages sometimes use different names on some PMs or are available on multiple PM alternatives (such as Flatpak or Snap).

It should help with bookkeeping and perhaps version control. For example, when you want to check which program you uninstalled a while ago. Maybe implement something snapshots or something.

I've also noticed some "lesser-known" PMs are missing from the list such as Go. Go has its own module management system (`go mod` / `go install`), though primarily targets project dependencies and binary tools rather than system-wide packages. Maybe add the ability for users to add custom PMs to the project.

# Requirements

- Multiplatform (Linux, macOS, Windows)
- Written in Java (Maven)
- CLI only
- Support many package managers

# Features

These are the main features that we'd like to implement.

- **PM migration**: Already explained.
- **Snapshots**: Already explained.
- **Cross-PM duplicate detection**: Identify the same software installed through multiple managers (e.g., Python installed via both `apt` and `brew`). This helps clean up redundancy and avoid version conflicts.
- **Cross-PM search**: "Where can I find package X?" — query all available package managers on the current system and surface which ones offer it. Especially useful when migrating or setting up a new machine.
- **Package name mapping**: Packages sometimes use different names. A curated database that maps the same software across PM namespaces might be needed (e.g., `python3` in apt → `python` in Homebrew → `python` in winget). Although my goal isn't to create and maintain a database. Maybe it would be easier to just query the PM and prompt the user to verify that this is the correct package.

# Other Ideas

Low priority ideas that I don't intend on implementing now, but may be worth writing down for the future.

- **Dependency visualization / orphan detection**: Show a dependency graph for installed packages and flag orphans (packages that were installed as dependencies but whose parent was later removed).
- **Security/CVE alerts**: Check installed packages against a known vulnerability database (like OSV or the NVD) and surface packages with unpatched CVEs.
- **Disk usage analysis**: Show how much disk space each PM's packages collectively consume, or break it down per package. Useful for cleanup decisions.
- **Health check mode**: Detect broken installs, conflicting packages, or dependency mismatches across managers.
- **Machine/role profiles**: Let users define named package sets ("dev machine," "server," "minimal") and apply or diff them against the current state. This pairs naturally with the migration and version-control ideas.

We received some rules and instructions (in German) that we must follow, and the grade depends on it. I added all instructions below:

---

# Programmentwurf

Ein Programmentwurf umfasst die Bearbeitung einer Aufgabenstellung mit der Auswahl geeigneter Methoden, der Formulierung der verwendeten Algorithmen in einer Programmiersprache, das Testen und Überprüfen der Ergebnisse auf Richtigkeit und die Programmdokumentation.

## Praxisprojekt

- Code und schriftliche Dokumentation
- Objektorientierte Mainstreamprogrammiersprache
    - z.B. Java, C#
- > 2.000 Zeilen Code
- > 20 Klassen
- Klar definierter (sinnvoller) Nutzen
- Desktop-, Web- oder Mobilanwendung

## Bewertung

### Programmierprinzipien

- Analyse und Begründung für
    - SOLID
    - GRASP (Kopplung und Kohäsion)
    - DRY

### Entwurfsmuster

- \>= 1 Entwurfsmuster einsetzen und begründen
- UML-Diagramm vorher und nachher

### Domain Driven Design

- Analyse der Ubiquitous Language
- Analyse und Begründung für
    - Repositories
    - Aggregates
    - Entities
    - Value Objects

### Architektur

- Schichtenarchitektur planen und begründen
- \>= 2 Schichten umsetzen

### Unit Tests

- \>= 10 Unit Tests
- ATRIP-Regeln
- Code Coverage
- Einsatz von Mocks

### Refactoring

- Code Smells identifizieren
- \>= 2 Refactorings anwenden und begründen

## Source Code

- Versionskontrolle (git)
- Vollständiges Repository abgeben (hochladen)
- Vollständiger Source Code
    - Kompilierbar
    - Testbar
    - Ausführbar
- Works on any (reasonable) machine
- Fremd-Bibliotheken als Teil des Projekts erlaubt

## Schriftliche Dokumentation

- PDF-Dokument
    - Keine Mindest- und Maximalseitenzahl
    - Kein akademischer Text
- Technische Dokumentation, keine Benutzerdokumentation
- Enthält Ergebnisse der Analysen und Begründungen der Entscheidungen
- Code-Strukturen als UML-Diagramme notieren
    - Detailgrad an die Aussage anpassen
