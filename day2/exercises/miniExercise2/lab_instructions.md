# Lab: Diagnose Classpath and Class-Loading Failures

## Scenario / Context

A release candidate compiles in CI but fails only after deployment. One code path calls a helper class directly; another looks up a configured class name at runtime. The on-call engineer needs to distinguish an ordinary linkage failure from a failed explicit lookup before changing the deployment.

## Learning Goals

- Compare compile-time and runtime classpaths
- Reproduce a missing referenced class at runtime
- Distinguish `NoClassDefFoundError` from `ClassNotFoundException`
- Use error context and class-loader evidence to justify a diagnosis
- Evaluate when lazy class resolution can defer a failure

## Prerequisites

- JDK 21 or later with `javac` and `java`
- Familiarity with packages, classpaths, and exceptions
- The starter sources in `module4/day2/exercises/miniExercise2`

Run from the starter directory:

```bash
javac -d out src/main/java/nl/topicus/loading/*.java
java -cp out nl.topicus.loading.Main
java -cp out nl.topicus.loading.Main lookup nl.topicus.loading.DoesNotExist
```

## Lab Parts

The lab contains **2 parts**.

## Part 1: Break an ordinary class reference

### What you will do

Compile `Main` and `Helper`, then create a runtime output containing only `Main.class`. Run the direct-reference path and capture the error. Restore `Helper.class` and confirm the path works.

Keep the package directory when staging the reduced runtime:

```bash
mkdir -p runtime-missing/nl/topicus/loading
cp out/nl/topicus/loading/Main.class runtime-missing/nl/topicus/loading/
java -cp runtime-missing nl.topicus.loading.Main
```

### Success criteria

- Both sources compile when `Helper` is available
- The reduced runtime output does not contain `Helper.class`
- Running the direct-reference path fails when it needs the missing definition
- Restoring the helper makes the same launch succeed
- Your explanation distinguishes compile-time availability from runtime availability

### Hints

<details>
<summary>Hint 1</summary>

Do not delete your only compiled copy. Make a separate directory for the intentionally incomplete runtime.

</details>

<details>
<summary>Hint 2</summary>

The program's default mode makes an ordinary bytecode reference to `Helper`.

</details>

<details>
<summary>Hint 3</summary>

Compile with `javac -d out ...`, copy only `Main.class` into its package path under `runtime-missing`, and launch with that directory as the classpath.

</details>

<details>
<summary>Hint 4</summary>

Use `java -cp runtime-missing nl.topicus.loading.Main` for the failing run and `java -cp out nl.topicus.loading.Main` for the successful run. Resolution timing can vary, so describe when your chosen code path requires the class.

</details>

## Part 2: Compare explicit name lookup

### What you will do

Run the explicit-lookup mode with a class name that does not exist. Catch and report the exception. Compare the operation and exception with Part 1, then investigate the class loader used for the lookup.

### Success criteria

- The explicit lookup handles an absent binary name
- The failure is reported as `ClassNotFoundException`
- The report includes the requested name and loader
- You explain why this differs from an ordinary unresolved bytecode reference

### Hints

<details>
<summary>Hint 1</summary>

Explicit lookup receives a string, so the requested type does not need to appear in a Java source expression.

</details>

<details>
<summary>Hint 2</summary>

The starter accepts `lookup` followed by a binary class name.

</details>

<details>
<summary>Hint 3</summary>

Try a name such as `nl.topicus.loading.DoesNotExist`. Print the exception type and the loader that attempted the lookup.

</details>

<details>
<summary>Hint 4</summary>

Use `Class.forName(name, false, loader)` inside a `try` block. Handle `ClassNotFoundException` explicitly and include `loader` in the diagnostic.

</details>

# Bonus Challenge (Optional)

Add a static initializer to a separate helper class that fails deliberately. Observe the first active-use failure and a later attempt to use the same class. Explain why this is a different failure history from a missing class file.

# Reflection Questions

### Implementation & Trade-offs

1. Why does explicit lookup use a checked exception while a missing ordinary class reference can surface as a linkage error?
2. What did passing the loader explicitly make clearer than using a convenience lookup?

### Production Readiness

3. Which details would you log when a framework cannot load a configured class, without logging sensitive configuration values?
4. Why should an application avoid treating every `NoClassDefFoundError` as proof that one JAR is absent?

### Debugging & Problem Solving

5. At what operation did the direct-reference failure appear in your run, and why might another JVM resolve it at a different point?
6. Which evidence helped you tell a lookup failure from a later linkage failure?

### Adaptation / Transfer

7. How would the diagnosis change if a child class loader could not see a class that the application loader could see?
8. How could a plugin manager report a missing plugin dependency while continuing to load unrelated plugins safely?
