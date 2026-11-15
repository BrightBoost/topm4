# Lab: Diagnose Dependencies with `jdeps` and JPMS

## Scenario / Context

A library upgrade introduced a module-access error in a small reporting application. Before changing launch flags, the platform team wants a concise view of the artifact's static dependencies and the module declarations that define its access boundaries.

## Learning Goals

- Inspect package and module dependencies with `jdeps`
- Identify the module descriptor and exported packages
- Run a small modular application on the module path
- Explain what static analysis cannot discover

## Prerequisites

- JDK 21 or later with `javac`, `java`, `jar`, and `jdeps`
- Basic package and classpath familiarity
- The starter sources in `module4/day2/exercises/miniExercise5`

## Lab Parts

The lab contains **2 parts**.

## Part 1: Analyze the packaged artifact

### What you will do

Compile the supplied modules, inspect the application module's dependencies with `jdeps`, and compare those results with its `module-info.java`.

### Success criteria

- Both modules compile into the `mods` directory
- The application starts on the module path
- `jdeps` reports the dependency from the application module to the API module
- You identify the API package exported for use by the application

### Hints

<details>
<summary>Hint 1</summary>

The source tree follows the module-source-path layout: a module directory contains its `module-info.java` and package directories.

</details>

<details>
<summary>Hint 2</summary>

Compile all modules together so `javac` can resolve the `requires` declaration.

</details>

<details>
<summary>Hint 3</summary>

Use `javac -d mods --module-source-path src $(find src -name '*.java')`, then launch with `java --module-path mods -m module/name`.

</details>

<details>
<summary>Hint 4</summary>

Try `jdeps --module-path mods --module nl.topicus.report.app` and inspect the two `module-info.java` files. On Windows, replace the `find` command with the equivalent file selection for your shell.

</details>

## Part 2: Separate module boundaries from missing artifacts

### What you will do

Inspect the `requires` and `exports` declarations. Explain whether an inaccessible type would be caused by an absent artifact, missing readability, or an unexported package. Identify one reflective or configuration-driven dependency that `jdeps` may not infer.

### Success criteria

- Your explanation distinguishes module readability from package exports
- You identify the module descriptor responsible for the app's dependency
- You name one limitation of static dependency analysis
- You do not propose `jdeps` as a Maven version-conflict resolver

### Hints

<details>
<summary>Hint 1</summary>

A class can be physically present while access is still restricted by module rules.

</details>

<details>
<summary>Hint 2</summary>

`requires` and `exports` answer different questions.

</details>

<details>
<summary>Hint 3</summary>

Check which module reads the API module and which package the API module exports.

</details>

<details>
<summary>Hint 4</summary>

Reflection using a class name assembled at runtime may not appear as a static dependency edge. Compare static results with runtime configuration and tests.

</details>

# Bonus Challenge (Optional)

Remove the API package's `exports` declaration and rebuild. Record the compiler or runtime diagnostic, restore the export, and explain why adding the JAR to the module path alone did not grant package access.

# Reflection Questions

### Implementation & Trade-offs

1. What information did the module descriptors make explicit that a classpath-only application would leave implicit?
2. Which diagnostic did `jdeps` provide more quickly than manually reading every source file?

### Production Readiness

3. What runtime tests would you add for a dependency reached only through reflection or service loading?
4. How would you keep module-path and classpath launch configuration consistent between local development and deployment?

### Debugging & Problem Solving

5. How did you tell whether the issue was a missing module, missing readability, or a package that was not exported?
6. Which `jdeps` output was useful, and what did it fail to tell you?

### Adaptation / Transfer

7. How would the investigation change for a non-modular third-party JAR?
8. When would you keep an application on the classpath rather than introduce named modules?
