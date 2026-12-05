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
