# Package Manager Manager (PMM)

PMM is a cross-platform command-line tool that gives a unified view and control over the many
package managers on a system. Switching distros and can't remember what you had installed? Want to
know which managers offer a package, or whether you installed the same thing twice? PMM answers
those questions across Homebrew, APT, DNF, Pacman, winget, Flatpak and Snap — and you can teach it
new managers without writing code.

## Features

| Command | What it does |
| :--- | :--- |
| `pmm scan` | Detect installed managers and save a portable snapshot of every package |
| `pmm list` | List installed packages across all managers (or one via `--manager`) |
| `pmm snapshots` | List saved snapshots (or delete one with `--delete`) |
| `pmm diff <a> [b]` | Compare a snapshot against another snapshot or the current system |
| `pmm search <query>` | Ask every detected manager which ones offer a package |
| `pmm dedupe` | Find software installed through more than one manager |
| `pmm sync --from <snap>` | Install missing packages from a snapshot (resolving names); `--dry-run` to preview |
| `pmm managers` | List known managers (built-in and custom) and their availability |

## Building

Requires a JDK (17–21) and Maven.

```bash
mvn clean package
java -jar target/pmm.jar --help
```

> Note: the build uses JaCoCo for coverage, which does not yet support very new JDKs (e.g. 27).
> Build with JDK 17–21. On this project's machine:
> `export JAVA_HOME=$(/usr/libexec/java_home -v 21)` before running Maven.

The result is a single self-contained `target/pmm.jar`.

### Running as `./pmm`

A launcher script is included so you don't have to type `java -jar` each time. After building:

```bash
./pmm --help          # macOS / Linux
pmm.cmd --help        # Windows
```

It runs the built jar with your system Java (any JDK 17+). To run `pmm` from anywhere, put it on
your `PATH`, e.g. `ln -s "$PWD/pmm" /usr/local/bin/pmm`.

## Usage

```bash
# Snapshot this machine, then see what you have
pmm scan --name my-mac
pmm list --manager brew

# Where can I get ripgrep?
pmm search ripgrep

# On a new machine, preview what migrating an old snapshot would install
pmm sync --from my-mac --dry-run
```

Snapshots and configuration live under `~/.pmm` (override with the `PMM_HOME` environment variable).

### Adding a custom package manager

Drop a `~/.pmm/custom-pms.json` file describing managers PMM does not ship an adapter for. Output is
parsed by whitespace column index (`nameIndex` / `versionIndex`); `{query}` and `{package}` are
substituted into the search/install commands.

```json
[
  {
    "id": "pip",
    "displayName": "pip (Python)",
    "command": "pip",
    "listArgs": ["list"],
    "searchArgs": ["search", "{query}"],
    "installArgs": ["install", "{package}"],
    "nameIndex": 0,
    "versionIndex": 1,
    "skipPrefix": "Package"
  }
]
```

## Development

- Architecture, design decisions and analyses live in [`docs-report/DOCUMENTATION.md`](docs-report/DOCUMENTATION.md).
- Run tests with `mvn test`; the coverage report lands in `target/site/jacoco/index.html`.
- The documentation website under `docs/` is a separate, optional nicety.
