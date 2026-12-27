# MyOneNote

A desktop notes application: sections, pages inside them, plain text.
The main goal of the project is to practise working with AI.

## Requirements

- JDK 21
- Maven 3.9 or newer, running on the same JDK 21

## Build

```
mvn clean verify
```

## Run

From the project root:

```
mvn compile exec:java
```

In IntelliJ IDEA: open `Main` in the `app` module and press Run.
The working directory must be the project root, because the config is read from `config/app.properties`.

## Documentation

- [MVP spec](docs/mvp-spec.md): use cases, storage, modules
- [Roadmap](docs/roadmap.md): versions and order of work
- [Architecture decisions](docs/adr/)
- [Journal](docs/journal.md): observations about working with AI
