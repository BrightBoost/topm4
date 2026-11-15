# Lab: Maven Dependency Mediation and Runtime Drift

## Scenario / Context

Two teams upgraded a shared catalog library independently. Their clients compile, but the assembled application may run with a version that no longer provides a method one client needs. You are responsible for finding which version Maven selects and reproducing the difference between module compile inputs and the final runtime classpath.

## Learning Goals

- Read direct and transitive paths in `mvn dependency:tree`
- Explain Maven's nearest-definition and declaration-order mediation
- Compare client compile dependencies with the resolved application graph
- Reproduce and diagnose a runtime linkage failure
- Design a version-alignment strategy and justify its trade-offs

## Prerequisites

- JDK 21 or later and Maven 3.8+
- Basic POM and Java class familiarity
- The reactor starter project in `module4/day2/exercises/miniExercise3`
- Ability to run shell commands from the project root

Build and inspect from that project root:

```bash
mvn -pl application -am package
mvn -pl application -am dependency:tree -Dverbose
```

On macOS/Linux, the manually assembled classpaths in Part 2 use `:` between entries.
On Windows, use `;`.

## Lab Parts

The lab contains **3 parts**.

## Part 1: Inspect the dependency graph

### What you will do

Build the reactor and inspect the dependency tree. Identify the two paths to `nl.topicus.lab:catalog`, the requested versions, and the version selected for the application.

### Success criteria

- All reactor modules compile and package
- The dependency tree shows both client paths
- You identify the selected and omitted catalog versions
- You justify the result using path depth and declaration order

### Hints

<details>
<summary>Hint 1</summary>

Maven resolves each artifact's dependency graph from the application module's point of view.

</details>

<details>
<summary>Hint 2</summary>

The clients deliberately depend on different versions of the same artifact coordinates.

</details>

<details>
<summary>Hint 3</summary>

Run `mvn -pl application -am package`, then `mvn -pl application -am dependency:tree`. Find the `catalog` entries under both clients.

</details>

<details>
<summary>Hint 4</summary>

For equal-depth paths, Maven uses the first declaration in the consuming POM. An explicit managed version can override that mediation.

</details>

## Part 2: Reproduce compile/runtime drift

### What you will do

Run the app with a manually assembled classpath that places one catalog version before the other. Observe which client works and which fails. Reverse the catalog order and explain the changed result.

Run both clients with these classpaths from the reactor root:

```bash
java -cp "application/target/classes:legacy-client/target/classes:modern-client/target/classes:catalog-v2/target/classes:catalog-v1/target/classes" nl.topicus.lab.application.Main
java -cp "application/target/classes:legacy-client/target/classes:modern-client/target/classes:catalog-v1/target/classes:catalog-v2/target/classes" nl.topicus.lab.application.Main
```

The first run should fail in the legacy client; the reversed order should print its legacy result and then fail in the modern client. Both failures should be `NoSuchMethodError`.

### Success criteria

- The legacy client works with its compatible catalog version
- A mismatched runtime produces a method linkage error
- Reversing the classpath order changes which `Catalog` definition is loaded
- You state the selected class file and missing method involved

### Hints

<details>
<summary>Hint 1</summary>

Classpath order can choose a runtime class independently of the dependency each client used to compile.

</details>

<details>
<summary>Hint 2</summary>

The v1 client calls `format(String)`. The v2 API intentionally provides a different signature.

</details>

<details>
<summary>Hint 3</summary>

Build first, then include `application/target/classes`, both client output directories, and both catalog output directories in the runtime classpath.

</details>

<details>
<summary>Hint 4</summary>

Put `catalog-v2/target/classes` before `catalog-v1/target/classes`, run `nl.topicus.lab.application.Main`, then reverse only those two entries and run again.

</details>

## Part 3: Align the version policy

### What you will do

Change the application dependency policy so all clients resolve one intentional compatible version. Rebuild, inspect the tree, and explain whether the chosen API supports every client.

### Success criteria

- The selected catalog version is explicit and visible in the effective POM or dependency tree
- The version policy does not rely on accidental declaration order
- The application has a documented compatibility decision
- You identify any client that still needs a source or dependency update

### Hints

<details>
<summary>Hint 1</summary>

The nearest-version rule is deterministic, but it does not guarantee API compatibility.

</details>

<details>
<summary>Hint 2</summary>

Consider centralizing the catalog version in `dependencyManagement`.

</details>

<details>
<summary>Hint 3</summary>

Use the root POM's managed version or the application's dependency declaration to make the desired version explicit.

</details>

<details>
<summary>Hint 4</summary>

After changing policy, rerun the dependency tree and application. If a client requires a removed method, aligning Maven alone cannot restore that API; upgrade or adapt that client.

</details>

# Bonus Challenge (Optional)

Add an Enforcer rule for dependency convergence, or add a compatibility test that exercises both clients against the selected catalog. Explain what the check catches and what it cannot prove.

# Reflection Questions

### Implementation & Trade-offs

1. Why did the original declaration order select that version, and what did `dependencyManagement` change?
2. Would you prefer upgrading the old client, maintaining an adapter, or choosing the old library version? What trade-off governs your choice?

### Production Readiness

3. What should CI verify beyond successful compilation when clients use different library releases?
4. How would you ensure the packaged artifact and production launch use the same resolved dependency set?

### Debugging & Problem Solving

5. Which `dependency:tree` line best explained the selected version?
6. How did reversing classpath order connect the `NoSuchMethodError` to a specific runtime class?

### Adaptation / Transfer

7. How would this investigation differ for a shaded JAR or a container image with bundled libraries?
8. How could a large team make compatibility decisions visible across many Maven modules?
