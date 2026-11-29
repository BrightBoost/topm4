# Lab: Make Optional Usage Intentional

## Scenario / Context

The customer support team sometimes gets a `NullPointerException` when looking up a customer's city. Recent code also passes `Optional` values between layers and uses `get()` after checking presence. The team wants missing results to be explicit while keeping the API simple for callers.

## Learning Goals

- Represent a possibly missing return value with `Optional`
- Replace unsafe `get()` and check-then-get code
- Choose between `orElse` and `orElseGet`
- Avoid `Optional` parameters, fields, and nested optionals
- Explain when `Optional` is not the right type

## Prerequisites

- JDK 21 or later
- Familiarity with lambdas, `map`, and method references
- Starter project in `../starter` (see its `README.md`)
- No external dependencies are required

The starter provides a `Customer` record with `id` and `city` fields, plus sample customers. Run `nl.topicus.day3.exercise5.Main` from the starter project after compiling it.

---

# Lab Parts

The lab contains **2 parts**.

## Part 1: Make lookup absence explicit

### What you will do

Write `findCustomerById` so it returns an `Optional<Customer>`. Use the result to get a customer's city when present and a fallback label when absent. Add a test or small `main` check for both cases.

### Success criteria

- A matching ID returns the expected customer
- A missing ID does not cause a `NullPointerException`
- Callers can handle absence without calling `get()`
- The method's return type communicates that a customer may be absent

### Hints

<details>
<summary>Hint 1</summary>

The method that searches owns the uncertainty about whether a match exists.

</details>

<details>
<summary>Hint 2</summary>

Use the list's stream lookup operation rather than returning `null`.

</details>

<details>
<summary>Hint 3</summary>

After lookup, use `map` to extract the city and `orElse` to provide a display fallback.

</details>

<details>
<summary>Hint 4</summary>

For a required customer, use `orElseThrow` with a meaningful exception. For an optional display value, chain `map(Customer::city)` and a fallback.

</details>

## Part 2: Review and repair Optional anti-patterns

### What you will do

Review five variations: `get()` without a check, `isPresent()` followed by `get()`, an `Optional` method parameter, an `Optional` field, and a method that returns `Optional<Optional<String>>`. Explain the risk in each, then refactor the call path so the lookup returns an `Optional` and callers use operations such as `filter`, `map`, `flatMap`, `orElse`, or `orElseGet`.

### Success criteria

- You can demonstrate how an unguarded `get()` fails for an empty value
- Check-then-get code is replaced with a single Optional operation
- An `Optional` parameter is replaced by a clearer API
- An `Optional` field is replaced by a suitable domain representation
- Nested optionals are flattened or removed at the source
- You explain when `Optional` is useful as a return type and when it is not

### Hints

<details>
<summary>Hint 1</summary>

An `Optional` is most useful at the boundary where a result may be absent.

</details>

<details>
<summary>Hint 2</summary>

For each anti-pattern, ask whether the caller needs a value, an absence signal, or a choice between two behaviors.

</details>

<details>
<summary>Hint 3</summary>

Use `map` for a possibly absent mapped value and `flatMap` when the mapping function already returns an `Optional`.

</details>

<details>
<summary>Hint 4</summary>

Replace check-then-get with `map`, `orElse`, or `orElseThrow`. Use `orElseGet` when computing the fallback should happen only when the Optional is empty.

</details>

# Bonus Challenge (Optional)

Use a counter in the fallback supplier to compare `orElse` and `orElseGet` for a present value and an empty value. Record when the fallback expression is evaluated.

# Reflection Questions

### Implementation & Trade-offs

1. Which lookup boundary benefited from returning `Optional<Customer>`?
2. Why did you choose `map`, `flatMap`, `orElse`, or `orElseThrow` for each caller?

### Production Readiness

3. What should the service do when a required customer is missing, and where should that failure be reported?
4. Why could storing `Optional` in an entity field complicate persistence or serialization?

### Debugging & Problem Solving

5. Which anti-pattern could fail only for a particular input, and how did you reproduce it?
6. How did you find the layer where absence should first become explicit?

### Adaptation / Transfer

7. How would you model an optional HTTP response body without returning `null` from a service?
8. When would a result type carrying an error be more useful than `Optional`?

# Suggestions

- Include a small test fixture with both matching and missing customer IDs.
- Keep the eager-versus-lazy fallback counter in the bonus section.
