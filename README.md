# GameConsole-App

[![CI](https://github.com/Cian-Dunne06/GameConsole-App/actions/workflows/build-test-report.yml/badge.svg)](https://github.com/Cian-Dunne06/GameConsole-App/actions/workflows/build-test-report.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4.20-7F52FF?logo=kotlin&logoColor=white)
![JDK](https://img.shields.io/badge/JDK-25-orange)

A Kotlin console application for managing video games and the consoles they are available on. It was built for the
Software Development Tools module (Level 8 Software Systems Development, SETU).

## Overview

The app manages two entities, **Game** and **Console**, in a **many-to-many** relationship: a game can be on many
consoles, and a console has many games.

The relationship is stored as a separate `GameConsole` link that holds the two ids and a **price**, because the price of
a game depends on which console it is for. That gives the relationship its own create, update and delete, and it makes
reports like "value per console" possible.

## Features

- **Games:** add, list, update, delete, search by title (including the version number, so "FIFA 23" is found) and filter by genre, minimum rating or release year
- **Consoles:** add, list, update, delete, search by company and filter by supported status or cost range
- **Links:** link a game to a console at a price, unlink, change a price, and see the consoles for a game or the games for a console
- **Reports:** ten reports, including top-rated games, games per genre, games per console, library value per console, games on no console and the most expensive link
- **Storage:** data is saved on exit and loaded on start, as JSON or XML chosen at startup; if a file cannot be loaded, the app asks before continuing so a bad file is never overwritten silently
- **Input checking:** invalid input asks again for that field only, and the model rejects invalid data, including data loaded from a file
- **Colour:** coloured menu titles, messages and report headings, switched off by setting the `NO_COLOR` environment variable

## Getting started

### Requirements

- JDK 25 (developed with Microsoft OpenJDK 25)
- Git

Gradle is included through the wrapper, so it does not need to be installed.

### Run the app

```powershell
git clone https://github.com/Cian-Dunne06/GameConsole-App.git
cd GameConsole-App
./gradlew run --console=plain
```

The `--console=plain` option lets the menus read from the keyboard properly. On macOS or Linux, use `./gradlew`
as written; on Windows PowerShell it works the same way.

### Run the jar

The jar contains all its dependencies, so it runs on its own. Run it from the project folder:

```powershell
./gradlew jar
java -jar build/libs/GameConsole-App-7.0.jar
```

### Choosing a storage format

At startup the app asks for **1) JSON** or **2) XML**. Each format has its own files in a `data` folder, created in the
folder you run the app from, so data saved as JSON is not visible when XML is chosen.

### Turning colour off

```powershell
$env:NO_COLOR = 1       # PowerShell
NO_COLOR=1 ./gradlew run --console=plain    # macOS or Linux
```

## Screenshots

![Main menu](docs/screenshots/menu.png)
![A report](docs/screenshots/report.png)
![Error messages](docs/screenshots/error.png)

## Project structure

```
src/main/kotlin
├── Main.kt          wiring only: choose storage, load, start the menu, save
├── model            Game, Console, GameConsole and the shared validation rules
├── service          GameService, ConsoleService, GameConsoleService: all the logic
├── persistence      Serializer, JSONSerializer, XMLSerializer, loading and saving
├── ui               the menus, the storage prompt and the colour helpers
└── utils            keyboard input and validated input helpers
src/test/kotlin      tests mirroring the packages above
```

| Package | Responsibility |
|---|---|
| `model` | The data and the rules for what is valid. An invalid object cannot be created. |
| `service` | Add, find, update, delete, search, filters and reports. No printing or keyboard input. |
| `persistence` | Saves and loads the data as JSON or XML. |
| `ui` | Everything the user sees or types. No business rules. |
| `utils` | Reading and re-asking for input. |

The dependencies run one way: `ui` uses `service`, `service` uses
`model`, and `model` knows nothing about the others.

## Design decisions

- **The link is its own entity.** `GameConsole` stores a game id, a console id and a price. The price depends on both
  the game and the console, so it belongs to neither alone. It stores ids and not objects, so a lookup always returns the
  current game or console.
- **Invalid data cannot exist.** Every rule is checked in the model's `init`, so a bad object cannot be created by the
  menus, the tests or a hand-edited file. The menus use the same limits to ask again sooner, so each limit is defined
  once, in the model.
- **Immutable data.** The models are data classes with `val` properties. An update replaces the stored object with a new
  one, and the new object is validated like any other.
- **Expected failures return, bad values throw.** A service returns `null` or `false` for "not found" and "already
  linked", and throws `IllegalArgumentException` for a value that breaks a rule. The menus print the message.
- **Thin menus and a thin `Main.kt`.** The logic is in the services so it can be unit tested without the keyboard. All
  prompts live in `ui`.
- **Per-field re-prompting.** One shared loop, `readUntilValid`, re-asks for the invalid field only. It takes the reader as
  a parameter, so it is tested with fake input.
- **Storage that cannot silently destroy data.** `load` reads the file before it clears the current data, so a bad file
  changes nothing. If a file cannot be loaded, the app asks before continuing, because saving on exit would overwrite it.
  Each format has its own files, so JSON and XML data are separate.
- **Deleting cleans up links.** Deleting a game or console also removes its links. The menus call this, so it relies on
  the caller; the services do not depend on each other for it.
- **Prices are `Double`.** This matches the console cost and keeps the code simple. For real money, `BigDecimal` would
  avoid rounding errors, so the tests compare totals with a small tolerance.
- **Similar code is kept where merging would be harder to read.** The game and console services and menus have the same
  shape on purpose. Shared logic is extracted only where a rule would otherwise be written twice, such as `readInto`,
  `readUntilValid` and the model limits.
- **Colour without a library.** ANSI codes are plain text that the terminal draws as colour. They live in `ui`, so
  `toString()` and the model tests are unchanged, and `NO_COLOR` turns them off.

## Gradle tasks

| Task | What it does |
|---|---|
| `./gradlew run --console=plain` | Starts the app |
| `./gradlew jar` | Builds the fat jar in `build/libs`, including all dependencies |
| `./gradlew test` | Runs the unit tests, then generates the JaCoCo report |
| `./gradlew ktlintCheck` | Checks the code style |
| `./gradlew ktlintFormat` | Fixes the style problems it can fix automatically |
| `./gradlew jacocoTestReport` | HTML coverage report in `build/reports/jacoco/test/html` |
| `./gradlew jacocoTestCoverageVerification` | Fails if `model` or `service` is below 80% line coverage |
| `./gradlew dokkaGenerate` | Builds the documentation site from the KDoc comments in `build/dokka/html` |
| `./gradlew qualityCheck` | **My own task:** runs ktlint, the tests and the coverage gate together |
| `./gradlew build` | Compiles, runs the checks and builds the jar |

`qualityCheck` and the coverage gate go beyond the lab tasks. The same task runs in GitHub Actions, so a local pass and a
CI pass mean the same thing.

## Testing and coverage

- **`model` and `service`** hold the logic, and their tests cover boundaries on both sides of every limit, invalid
  values, empty data, ties and the failure cases. Several tests were checked by breaking the code on purpose to confirm
  they fail.
- **Persistence tests** save and reload every entity in both formats, including empty lists and the nullable `version`,
  and check that invalid data in a file is rejected and that existing data is kept.
- **Input and colour tests** cover the parsing rules and the re-ask loop with fake input.
- **The `ui` menus are tested by hand.** They only print and read input, and the logic they call is tested. I checked
  every menu option, including invalid input and empty data, and checked the colours in the IDE, in the terminal and
  from the jar.
- **Coverage:** `model` and `service` are at about 100% line coverage. The overall figure is lower (42%), because the untested `ui` package makes up a large share of the lines.
- **The coverage gate** fails the build if `model` or `service` drops below 80% line coverage, and I showed it working by
  adding untested code on purpose: coverage fell to 71% and the build failed.

Run everything with:

```powershell
./gradlew qualityCheck
```

## AI use
- Model: Sonnet 5.5
  
I used Claude as a pair-programming assistant in a chat, with a handover file (`CONTEXT.md`) carrying the project
context between sessions. It could not see my repository, run my code or touch my IDE. It worked from the files and
error messages I pasted, so everything it wrote was untested until I ran it.

**How we worked:** one small step at a time. For each feature I created the issue and branch myself, Claude proposed
the design and wrote the code and tests, and I pasted it in, built it, ran the tests, committed and opened the PR.

**What Claude contributed**
- Drafts of the services, models, menus and tests, following the lab patterns
- Test cases for boundaries and failures, and "break it on purpose" checks to confirm the tests can fail
- KDoc comments, Gradle and GitHub Actions configuration, PR descriptions and release notes
- Time estimates and diagnosis when a build or test failed

**What I contributed**
- The domain, the decisions and the scope: which features, which reports, which filters, JSON and XML both
- Running and verifying everything: the tests, the manual testing of every menu, and the CI runs
- Pushing back where the suggestion was wrong for this project. I rejected a `DataStore` class because the lab has
  nothing like it, kept `Main.kt` thin and all user interaction in `ui`, found that a failed load followed by an exit
  would lose data (which led to the "continue anyway?" prompt), dropped a `copy()` test, scrapped a colour box-builder
  for plain coloured text, and set the coverage gate at the lecturer's 80%
- Asking my lecturer about coverage and the project design

**How I checked the code:** I ran every command and test myself, did the breaking-it-on-purpose checks, tried the
coverage gate failing, tested the app by hand, and I can explain each class and decision in the video.

## GitHub workflow

Every feature followed the same steps:

1. An **issue** with a task list
2. A **branch** created from the issue
3. Small commits with short messages
4. A **pull request** with `Closes #N`, a description of the changes, design notes, known limitations and testing
5. The **CI check** passing on the pull request
6. A **merge commit**, then the branch deleted
7. A **tagged release** with notes for each iteration

The initial project setup (JDK and Gradle configuration) was committed straight to `main` before the workflow was in
place. Everything after it went through an issue, branch and pull request.

### Releases

| Release | What it added |
|---|---|
| v1.0 Game and Console entities | Game and Console models, services, menus and tests |
| V2.0 - Game and console linking | The `GameConsole` link with a price, link queries in both directions, link clean-up on delete |
| V3.0 - JSON and XML persistence | Saving and loading in either format, with a safe response to a file that cannot be loaded |
| V4.0 - Search and filtering | Game and console search, and filters on both |
| V5.0 - Reports | Ten reports in their own menu |
| V6.0 - Gradle tasks, quality gate and CI | Per-field re-prompting, the Gradle lab tasks, KDoc, the coverage gate, `qualityCheck` and GitHub Actions |
| V7.0 - Console colour | Coloured output with a `NO_COLOR` switch |

### Continuous integration

The workflow in `.github/workflows/build-test-report.yml` runs on every push and pull request to `main`, and can be run
by hand from the Actions tab. It sets up JDK 25, runs `./gradlew qualityCheck` (ktlint, the tests and the coverage
gate), builds the jar and generates the documentation site. It then uploads four artifacts, which can be downloaded from
the run's summary page:

| Artifact | Contents |
|---|---|
| Test report | The JUnit results |
| Code Coverage report | The JaCoCo HTML report |
| Jar with Dependencies | The runnable fat jar |
| KDoc Documentation Site | The Dokka site |

The test and coverage reports are uploaded even when the quality check fails, so a failing run still has its evidence.

## Known limitations

- **Formats are separate.** JSON and XML data are kept in different files, so data saved in one is not visible when the other is chosen.
- **Saving happens on a normal exit only.** Closing the window or a crash loses the changes from that session.
- **Failed loads.** If a file cannot be loaded, the app asks before continuing. If it loads some files and fails on another, answering yes overwrites the failed file with whatever is in memory.
- **Ids can be reused after a restart** if the newest item was deleted first. That is safe here because its links are removed with it.
- **Update asks for every field again**, with no "keep the current value" option.
- **Search and filters are simple.** Console search matches the company only, and filters cannot be combined.
- **Money is a `Double`**, which can show tiny rounding differences; `BigDecimal` would be exact.
- **The menus have no automated tests.** They were tested by hand.
- **Terminals without ANSI support** show colour codes as text; set `NO_COLOR` for plain output.
