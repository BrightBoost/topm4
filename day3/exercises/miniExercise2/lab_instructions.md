# Lab: Choose the Right Functional Interface

## Scenario / Context

The checkout service has started defining tiny interfaces for every callback: one to test a value, one to transform it, and one to log it. The team wants to reduce that interface clutter where Java already provides a clear standard type, without losing names that carry real domain meaning.

## Learning Goals

- Match behavior to interfaces in `java.util.function`
- Refactor a custom interface to a built-in interface
- Compose functions and predicates
- Write static, bound, unbound, and constructor references
- Evaluate when a domain-specific interface is clearer

## Prerequisites

- JDK 21 or later
- Completion of Mini Exercise 1, or familiarity with a single-method interface
- Familiarity with generic types and method calls
- Starter project in `../starter` (see its `README.md`)
- No external dependencies are required

Run `nl.topicus.day3.exercise2.Main` from the starter project after compiling it.

---

# Lab Parts

The lab contains **2 parts**.

## Part 1: Match the interface to the behavior

### What you will do

Create small examples for validating a SKU, normalizing a SKU, printing a message, supplying a fallback SKU, combining two stock counts, and transforming a value of one type into the same type. Replace any equivalent custom interfaces with `Predicate`, `Function`, `Consumer`, `Supplier`, `BiFunction`, and `UnaryOperator`. Compare `andThen` with `compose`, and use a primitive specialization for an integer test.

### Success criteria

- Each behavior is represented by the appropriate built-in interface
- A composed predicate accepts and rejects the intended values
- `andThen` and `compose` produce the expected order of transformations
- A primitive-specialized predicate tests an `int` without boxing
- You identify one case where a named domain interface adds useful meaning

### Hints

<details>
<summary>Hint 1</summary>

Choose an interface by its input and output shape.

</details>

<details>
<summary>Hint 2</summary>

Ask whether the behavior consumes a value, returns one, tests one, or creates one.

</details>

<details>
<summary>Hint 3</summary>

`Predicate<T>` returns `boolean`; `Function<T, R>` changes type; `UnaryOperator<T>` returns the same type it receives. Use `and` or `negate` to combine tests.

</details>

<details>
<summary>Hint 4</summary>

Use an `IntPredicate` for an `int` test when you want to avoid boxing. Try `Function<String, String>.andThen(...)` and compare it with calling both functions separately.

</details>

## Part 2: Replace suitable lambdas with method references

### What you will do

Use method references for several SKU operations: a static normalization helper, a `String` instance method, a method on a particular logger instance, and a constructor that creates a `StringBuilder`. Keep a lambda wherever the reference would hide useful logic.

### Success criteria

- The examples compile with the intended functional-interface types
- You demonstrate static, unbound instance, bound instance, and constructor references
- The method-reference and lambda forms behave equivalently
- You justify at least one choice to keep as a lambda

### Hints

<details>
<summary>Hint 1</summary>

A method reference names existing behavior; it does not add new behavior.

</details>

<details>
<summary>Hint 2</summary>

Check whether the receiver is supplied later as an argument or already exists.

</details>

<details>
<summary>Hint 3</summary>

Try `ClassName::staticMethod`, `String::trim`, `logger::accept`, and `StringBuilder::new` with matching interface shapes.

</details>

<details>
<summary>Hint 4</summary>

An unbound reference such as `String::toLowerCase` takes the receiver as its first functional argument. A bound reference such as `logger::accept` already has its receiver.

</details>

# Bonus Challenge (Optional)

Replace a custom `PriceRule` from Mini Exercise 1 with a built-in interface. Then decide whether its domain name is valuable enough to keep as a wrapper or named interface.

# Reflection Questions

### Implementation & Trade-offs

1. Which behaviors fit a built-in interface cleanly, and where would a domain name improve call-site readability?
2. When did a method reference make the code easier to scan, and when did a lambda explain more?

### Production Readiness

3. How would you prevent a composed validation predicate from silently omitting a business-critical check?
4. Where would you document the contract of a `Consumer` used for logging or auditing?

### Debugging & Problem Solving

5. Which method reference was hardest to match to a functional-interface signature?
6. How did checking the input/output types help you find a type error?

### Adaptation / Transfer

7. How could primitive-specialized interfaces change a high-volume numeric pipeline?
8. How would you expose a callback API to clients who need richer names than `Function` or `Predicate`?

