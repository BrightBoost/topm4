# Lab: Replace Ceremony with Lambdas

## Scenario / Context

The checkout team has several pricing rules, each implemented as a small anonymous class. Those rules are hard to scan in code review, even though each has only one job. The team wants to keep the rules interchangeable while making their behavior easier to read.

## Learning Goals

- Implement a custom functional interface
- Refactor anonymous classes into lambdas
- Explain lambda parameter type inference
- Diagnose why captured local variables must be effectively final
- Inspect how the compiler represents a lambda

## Prerequisites

- JDK 21 or later with `javac`, `java`, and `javap`
- Familiarity with interfaces, methods, and local variables
- Starter project in `../starter` (see its `README.md`)
- No external dependencies are required

Run `nl.topicus.day3.exercise1.Main` from the starter project after compiling it.

---

# Lab Parts

The lab contains **2 parts**.

## Part 1: Express pricing rules as behavior

### What you will do

Define a `PriceRule` functional interface that accepts a price in cents and returns an adjusted price. Implement two rules first as anonymous classes and rewrite them as lambdas. Compare the code and explain what the lambda's target type is.

### Success criteria

- `PriceRule` has exactly one abstract method
- Default and static methods do not add abstract methods
- Both anonymous implementations compile and run
- The lambda versions produce the same results
- You explain how the compiler infers the lambda parameter type

### Hints

<details>
<summary>Hint 1</summary>

A functional interface describes one operation that can vary.

</details>

<details>
<summary>Hint 2</summary>

Start with a method that takes and returns an `int`. Use cents to avoid floating-point prices.

</details>

<details>
<summary>Hint 3</summary>

Annotate the interface with `@FunctionalInterface`. Give one rule a fixed reduction and another a percentage-like calculation.

</details>

<details>
<summary>Hint 4</summary>

The lambda body supplies the interface's one abstract method. When the variable is declared as `PriceRule`, the compiler can infer the parameter type from that target type.

</details>

## Part 2: Capture only stable local values

### What you will do

Write a rule that uses a local threshold. Then change that local variable after creating the lambda and observe the compiler error. Restore a compiling version and explain the effectively-final restriction.

### Success criteria

- A lambda can compare its input with a captured threshold
- Reassigning the captured local produces a compile-time error
- The corrected version compiles without making the local mutable
- You can explain why a lambda cannot capture a changing local variable

### Hints

<details>
<summary>Hint 1</summary>

Captured local values must remain stable for the lambda's lifetime.

</details>

<details>
<summary>Hint 2</summary>

Try capturing a local `int threshold`, then assign it a second value.

</details>

<details>
<summary>Hint 3</summary>

Keep the failed example separate or comment out the reassignment while checking the compiling version.

</details>

<details>
<summary>Hint 4</summary>

Assign the threshold once before creating the lambda. A local variable that is not reassigned is effectively final.

</details>

# Bonus Challenge (Optional)

Inspect the compiled class with `javap -c -p`. Find the `invokedynamic` instruction associated with the lambda and compare it with the anonymous-class version. Explain why source-level similarity does not mean the compiler emits the same kind of class.

# Reflection Questions

### Implementation & Trade-offs

1. What did the lambda make clearer in your pricing rule, and what context did the anonymous class make more explicit?
2. When would a named class still be easier to understand than a one-line lambda?

### Production Readiness

3. If pricing rules are configured by several teams, how would you keep each rule's purpose and ownership discoverable?
4. What tests would protect the same rule behavior after a refactor from anonymous classes to lambdas?

### Debugging & Problem Solving

5. What was the compiler's exact complaint when you reassigned the captured threshold?
6. How did the target type help you understand the lambda's parameter type?

### Adaptation / Transfer

7. Where else in an application could behavior-as-a-parameter replace a class-per-variant design?
8. How would your design change if a rule needed to return a validation error as well as a price?

