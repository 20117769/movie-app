# Movie App

A console app in Kotlin for managing movies and actors. It was made for the Software Development Tools module at SETU.

A movie has many actors and an actor plays in many movies. The link between them is a role, which also stores the name of the character.

## Features

- Add, list, update and delete movies and actors.
- Add and remove roles, and list the roles of a movie or an actor.
- Search movies by title, genre or year, actors by name or nationality, and roles by character name.
- Reports: a summary, movies per genre, actors per nationality and the busiest actors.
- Save and load all data as XML files.
- Input checks: the app asks again if a value is empty or out of range.
- Deleting a movie or an actor also deletes their roles.

## Menus

The main menu has six options: Movies, Actors, Roles, Search, Reports and Save / Load. In each menu, 0 goes back.

## Requirements

- JDK 25. The Gradle toolchain is set to 25.
- The Gradle wrapper is included, so you do not need to install Gradle.

## How to run

In IntelliJ IDEA, open the project, wait for Gradle to finish and run the main function in Main.kt.

From the terminal, build the jar and run it:

```
./gradlew build
java -jar build/libs/movie-app-1.0.jar
```

On Windows PowerShell use `.\gradlew build` and `java -jar build\libs\movie-app-1.0.jar`.

The data is saved in movies.xml, actors.xml and roles.xml in the folder where the app runs.

## Project structure

```
src/main/kotlin
    Main.kt            console menus and user interface
    model              Movie, Actor and Role
    service            MovieService, ActorService and RoleService
    persistence        Serializer interface, XMLSerializer and JSONSerializer
    utils              UserInput, functions for reading and checking input
src/test/kotlin
    service            JUnit tests for the three services
```

The app uses a service based architecture. The services hold the logic and use the Serializer interface to save and load data, so the file format can change without changing the services.

## Gradle tasks

```
./gradlew build                run the build, the tests and the checks
./gradlew test                 run the JUnit tests and create the Jacoco report
./gradlew ktlintCheck          check the code style
./gradlew ktlintFormat         fix the code style
./gradlew dokkaGenerateHtml    create the KDoc documentation
```

The Jacoco coverage report is in build/reports/jacoco/test/html/index.html. The documentation is in build/dokka/html. The build creates a fat jar in build/libs that includes all dependencies.

## Tests

There are 141 JUnit tests for the three services. They cover normal cases, edge cases and error cases.

## GitHub Actions

The workflow in .github/workflows/build-test-report.yml runs on every push and pull request to main. It has three jobs: build, test and documentation. It uploads four artifacts: the jar with dependencies, the test report, the code coverage report and the KDoc documentation site.

## Libraries

- Jackson (databind, Kotlin module and XML) for saving and loading data.
- kotlin-logging and slf4j-simple for logging.
- JUnit 5 for tests.
- Dokka, Jacoco and ktlint as Gradle plugins.

## Author

Yehor Savin, student number 20117769, Software System Development Year 2, SETU.