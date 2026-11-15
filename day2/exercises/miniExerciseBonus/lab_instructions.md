# Lab: Test a Classpath Scanner

## Scenario / Context

The mini-CDI container has outgrown its hand-maintained bean registry. A new service was added to the application, but nobody remembered to register it. The team wants a scanner limited to a clear package boundary and needs predictable behavior for ordinary classes, broken classes, and classes outside that boundary.

## Learning Goals

- Discover class names from a package on the runtime classpath
- Load candidates with an explicitly chosen class loader
- Register only classes marked `@ApplicationScoped`
- Report invalid candidates without hiding the cause
- Test package-boundary behavior and missing dependencies

## Prerequisites

- JDK 21 and Maven
- Familiarity with runtime annotations and reflection
- Completed Day 1 mini-CDI container, or the provided `scanning-starter`
- The starter project in `module4/day2/project/scanning-starter`

## Lab Parts

The lab contains **2 parts**.

## Part 1: Discover scoped beans

### What you will do

Implement package scanning for the application's agreed base package. Convert discovered class-file paths into binary names, load candidates, select only `@ApplicationScoped` classes, and register them with the container.

### Success criteria

- Scanning `nl.topicus.cdi.example` discovers both provided beans
- `InternalHelper` is not registered as a bean
- `getBean(GreetingService.class)` returns a usable service
- A class in `nl.topicus.outside` is not discovered by the scan
- Tests pass with `mvn -pl container test`

### Hints

<details>
<summary>Hint 1</summary>

The scanner needs to map a package name to a resource path, then map each `.class` path back to a binary name.

</details>

<details>
<summary>Hint 2</summary>

Ask the chosen class loader for resources under the package path. Directory resources and JAR resources need different traversal.

</details>

<details>
<summary>Hint 3</summary>

Ignore `module-info.class` and `package-info.class`. Load classes without initialization where possible, then inspect the runtime annotation.

</details>

<details>
<summary>Hint 4</summary>

Keep the scan boundary as an input. For each matching class, use `Class.forName(binaryName, false, loader)` and register only classes carrying `ApplicationScoped`.

</details>

## Part 2: Make scan failures observable

### What you will do

Exercise the broken candidate fixture and the no-argument-constructor requirement. Improve the scan result or exception so an operator can identify the class and failure reason. Confirm that non-beans remain ordinary skips.

The starter also includes `../../project/scanning-starter/fixtures/missing-dependency`. Compile its classes, then stage `BrokenBean.class` without `MissingDependency.class` on the runtime classpath. Scan `nl.topicus.cdi.fixture` and record whether failure occurs during discovery, inspection, or bean creation.

### Success criteria

- A missing dependency is reported with the candidate class name and underlying cause
- An annotated class without a usable constructor is not reported as successfully registered
- Non-annotated classes are skipped without being mislabeled as errors
- Tests distinguish discovered beans, skipped classes, and failures

### Hints

<details>
<summary>Hint 1</summary>

There are three different outcomes: a valid bean, an expected non-bean, and a candidate that could not be loaded or constructed.

</details>

<details>
<summary>Hint 2</summary>

Some missing dependencies surface as `LinkageError`, not only as `ClassNotFoundException`.

</details>

<details>
<summary>Hint 3</summary>

Include the binary name, package boundary, and original exception as diagnostic context. Do not silently turn every failure into an empty scan result.

</details>

<details>
<summary>Hint 4</summary>

Track failures separately from skipped classes. Preserve the cause with `new ContainerException("Could not load " + name, cause)` or expose a scan report with equivalent detail.

</details>

# Bonus Challenge (Optional)

Add JAR-resource scanning to the package scanner, then compare the results with the exploded-classes scan. Consider how duplicate binary names from multiple classpath entries should be reported.

# Reflection Questions

### Implementation & Trade-offs

1. Why did you choose the thread context loader or the container's defining loader for package discovery?
2. Which classes should count as skips, and which failures should stop or fail the scan?

### Production Readiness

3. What diagnostic information would help operations understand a missing dependency without exposing sensitive data?
4. How would you keep a broad scan from slowing startup or loading unrelated application code?

### Debugging & Problem Solving

5. Which class-loading failure appeared at a different stage than you initially expected?
6. How did you prove a package outside the configured boundary was not registered?

### Adaptation / Transfer

7. How would your scanner change for nested JARs or a module-path application?
8. How could a framework avoid rescanning the same classes on every application startup?
