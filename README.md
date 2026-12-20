> **Archive notice:** This project is an archive of experiments from 20+ years
> ago. It is not a mature project, is not maintained, and is provided as-is
> for historical reference.

# SmartMock

[![Build](https://github.com/mikehaller/smartmock/actions/workflows/build.yml/badge.svg)](https://github.com/mikehaller/smartmock/actions/workflows/build.yml)

A Java mock library similar to EasyMock or JMock, with additional
functionality for supporting developers. The **predecessor** to
[GenMock](https://github.com/mikehaller/genmock).

## What Makes It Different

### ObjectGraphDiff

Recursive, field-level comparison of two Java object graphs. Reports
differences with path precision:

```
address.city: [e] => [E]
address.zip:  [80801] => [80802]
```

### javax.mock Standardization

An ambitious attempt to define a **JCP-like standard API for mocking**
(under the `javax.mock` package). Features a pluggable `MockController`
interface with a multi-tier service-discovery chain:

1. Java 6 `ServiceLoader`
2. System properties
3. Property files
4. User preferences

SmartMock was one possible implementation behind this API, but the
standardization layer was designed to be framework-agnostic.

### Zero Dependencies

Unlike JMock which required multiple libraries in 2007, SmartMock works
with only the Java standard library and `java.lang.reflect.Proxy`.

## History

Developed in **January 2009** by Mike Haller. SmartMock was the ambitious
first cut — the `javax.mock` standardization attempt was an unusual move
for a small personal project in the Java mocking landscape of the late
2000s.

Its successor, [GenMock](https://github.com/mikehaller/genmock), dropped
the standardization layer and ObjectGraphDiff in favor of a leaner
implementation with `IMockBehaviour` hooks and Maven CI.

## Building

Requires Java 17+ and Maven:

```sh
mvn package   # build
mvn verify    # build + tests (what CI runs)
```

See [CONTRIBUTING.md](CONTRIBUTING.md) for development and pull request
guidelines, and [SECURITY.md](SECURITY.md) for vulnerability reporting.

## License

Apache License 2.0 — see [LICENSE](LICENSE).
