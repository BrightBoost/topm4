# Day 2 Afternoon: Classpath Scanning and Plugins

This Maven reactor contains the host container and a plugin JAR built as a separate module.
The host API (`Plugin`) is in the container module; the plugin depends on that API and does
not package a second copy of it.

## Requirements

- JDK 21 or later
- Maven 3.8 or later

## Build and test

From this directory:

```bash
mvn test
```

The starter deliberately leaves package scanning and external plugin loading unimplemented.
The corresponding tests fail with explicit `TODO` exceptions until those parts are completed.

Build both modules and run the host:

```bash
mvn package
java -cp container/target/classes nl.topicus.cdi.Main \
  sample-plugin/target/sample-plugin-1.0-SNAPSHOT.jar
```

The host scans `nl.topicus.cdi.example`, loads the optional local plugin JAR, and invokes
registered `Plugin` implementations. Use `jar tf` to inspect the plugin archive. The host
interface should be supplied by the parent loader, not copied into the plugin JAR.

## Missing-dependency fixture

The fixture sources are intentionally outside the Maven reactor. After the container
module compiles, build them with:

```bash
javac -cp container/target/classes -d fixtures/out \
  $(find fixtures/missing-dependency/src -name '*.java')
mkdir -p fixtures/broken/nl/topicus/cdi/fixture/run
cp fixtures/out/nl/topicus/cdi/fixture/BrokenBean.class fixtures/broken/nl/topicus/cdi/fixture/
cp fixtures/out/nl/topicus/cdi/fixture/run/FixtureRunner.class fixtures/broken/nl/topicus/cdi/fixture/run/
java -cp "container/target/classes:fixtures/broken" nl.topicus.cdi.fixture.run.FixtureRunner
```

`MissingDependency.class` is deliberately left out of the runtime classpath. Observe
whether your implementation reports the problem during scanning or bean construction,
and keep the candidate's name and original cause in the diagnostic. On Windows, use the
platform's path separator and file-copy commands.

## Starter structure

```text
container/
  src/main/java/nl/topicus/cdi/
    ApplicationScoped.java
    BeanContainer.java
    ClassPathScanner.java
    ContainerException.java
    Main.java
    Plugin.java
    example/
  src/test/java/nl/topicus/cdi/
fixtures/missing-dependency/
sample-plugin/
  src/main/java/nl/topicus/plugin/
```

Implement `ClassPathScanner.findClasses`, `BeanContainer.scanPackage`, and
`BeanContainer.loadPluginJar`. Keep failures visible and preserve their causes. The
container is a learning project, not a fully CDI-compatible implementation or a security
sandbox.
