# Contributing to SmartMock

Thanks for your interest in SmartMock!

Please note that this project is an **archived experiment** from 2009. It is
not actively maintained, and its successor is
[GenMock](https://github.com/mikehaller/genmock). That said, bug reports,
documentation fixes, and small improvements are welcome.

## Building

Requires **Java 17+** and **Maven**:

```sh
mvn package
```

## Running Tests

```sh
mvn test
```

Notes:

- Tests are timezone-sensitive; the Surefire configuration pins
  `user.timezone=Europe/Berlin`. Keep this in mind if you touch code that
  depends on date/time formatting.
- Some tests use deep reflection and require the `--add-opens` JVM flags
  already configured in `pom.xml` (Surefire). Don't remove them.

## Pull Requests

1. Fork the repository and create a branch from `main`.
2. Make sure `mvn verify` passes locally (this matches CI).
3. Keep changes minimal and focused; this codebase is intentionally
   dependency-free (JDK only, plus JUnit 4 for tests).
4. Open a pull request against `main`. CI (GitHub Actions) will run
   `mvn verify` on JDK 17.

## License

By contributing, you agree that your contributions will be licensed under the
[Apache License 2.0](LICENSE).
