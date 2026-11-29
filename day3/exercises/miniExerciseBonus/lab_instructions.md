# Optional Lab: Model Bean Definitions with Records and Sealed Types

## Scenario / Context

The container team stores bean metadata in mutable objects with fields that are meaningful only for certain bean lifecycles. A new contributor can accidentally create an invalid combination. The team wants the compiler to help make metadata immutable and restrict the known definition variants.

## Learning Goals

- Model immutable metadata with records
- Validate record data in a compact constructor
- Define a closed set of variants with a sealed interface
- Handle every permitted variant in a pattern-matching `switch`
- Explain how exhaustiveness helps during maintenance

## Prerequisites

- JDK 21 or later with `javac` and `java`
- Familiarity with interfaces, classes, and constructors
- Completion of the morning labs is recommended
- Starter project in `../starter` (see its `README.md`)
- No external dependencies are required

Run pattern-matching `switch` examples with a Java 21 compiler.
Run `nl.topicus.day3.bonus.Main` from the starter project after compiling it.

---

# Lab Parts

The lab contains **2 parts**.

## Part 1: Make bean metadata immutable

### What you will do

Create a `BeanMetadata` record with a bean class and a scope name. Add compact-constructor validation so neither component can be absent or blank. Verify equality and `toString` behavior with two equivalent values.

### Success criteria

- Equivalent metadata values compare equal
- The record components cannot be reassigned after construction
- Invalid metadata is rejected during construction
- The record's generated `toString` is useful in a diagnostic

### Hints

<details>
<summary>Hint 1</summary>

A record's components describe the data that defines its value.

</details>

<details>
<summary>Hint 2</summary>

Use `Class<?>` for the bean class and `String` for the scope name.

</details>

<details>
<summary>Hint 3</summary>

A compact constructor can validate the named components without repeating a parameter list.

</details>

<details>
<summary>Hint 4</summary>

Check the class reference for `null` and use `isBlank()` for the scope. Throw `IllegalArgumentException` for invalid metadata.

</details>

## Part 2: Close and exhaustively handle the definition variants

### What you will do

Define a sealed `BeanDefinition` interface with `SingletonDefinition` and `PrototypeDefinition` record implementations. Write a pattern-matching `switch` that describes each definition. Add a third permitted subtype and observe which handling code the compiler requires you to revisit.

### Success criteria

- Only the declared types implement `BeanDefinition`
- Both record variants carry the metadata they need
- The switch handles every permitted subtype without a catch-all `default`
- Adding a permitted type makes an incomplete switch fail compilation

### Hints

<details>
<summary>Hint 1</summary>

A sealed type expresses a closed set of alternatives.

</details>

<details>
<summary>Hint 2</summary>

Declare the permitted implementations with `permits`; records are implicitly final.

</details>

<details>
<summary>Hint 3</summary>

Use a switch expression with one case for each record type.

</details>

<details>
<summary>Hint 4</summary>

For example, `return switch (definition) { case SingletonDefinition s -> ...; case PrototypeDefinition p -> ...; };`. Add another permitted record and compile again.

</details>

# Bonus Challenge (Optional)

Add a record pattern to deconstruct a definition directly in the switch, if your course JDK supports the syntax you want to demonstrate. Compare it with binding the record and calling its accessors.

# Reflection Questions

### Implementation & Trade-offs

1. Which invalid metadata combinations did the record design make harder to represent?
2. What would be lost if the sealed hierarchy were replaced with a general interface and a `default` switch branch?

### Production Readiness

3. Which metadata belongs in diagnostic output, and which values might need to be omitted?
4. How would you evolve persisted metadata if a new bean-definition variant is introduced?

### Debugging & Problem Solving

5. What compiler message appeared when a permitted subtype was not handled?
6. Which validation failed first when you constructed invalid metadata?

### Adaptation / Transfer

7. Where else could records and sealed types represent a fixed set of application states?
8. How would you model a definition whose variants are provided by third-party plugins?

# Suggestions

- Treat this as an optional block because the outline identifies it as the first to drop.
- Flesh out the afternoon container-refactor outline before writing its project lab.
