# Lab: Stop References from Escaping a Shared Bean

## Scenario / Context

A support ticket reports that a regular customer suddenly saw the admin menu. The root cause is traced to `AccessPolicy`, an application-scoped bean that all users share. One request added `"ADMIN"` to the list it got from the bean, and from that moment every other user received the same extended list.

The security team wants the bean fixed, and they want the team to understand why `final` and "we never modify that list" were not enough. Nobody wants to explain a privilege escalation to the customer a second time.

## Learning Goals

- Demonstrate how a getter leaks the internal state of a shared bean
- Apply defensive copying to a setter and a getter
- Compare `Collections.unmodifiableList` with `List.copyOf` in a prediction
- Evaluate the trade-offs between a read-only view and an immutable snapshot
- Justify why `final` does not make an object immutable
- Redesign a bean so that its state cannot be changed from outside

## Prerequisites

- JDK 21 or later
- Familiarity with `List`, `ArrayList` and `final`
- The pass-by-value discussion from the previous exercise
- Starter project in `../starter` (see its `README.md`)
- No external dependencies are required

Run `nl.topicus.day4.exercise3.AccessPolicyCheck` from the starter project after compiling it. At the start, two checks fail. That is the point of the exercise.

---

# Lab Parts

The lab contains **4 parts**.

## Part 1: Close the leak on the way out

### What you will do

Run `AccessPolicyCheck` and read the failing check about the getter. Study `AccessPolicy` and explain to yourself how a caller can change the bean's state. Change the bean so that a caller can no longer modify the internal permissions through the getter.

### Success criteria

- The check "Getter does not leak the internal list" passes
- The check "Default permissions are READ" still passes
- You can show with a small caller that a second user still sees only `READ`
- You can explain which line of the original code allowed the leak

### Hints

<details>
<summary>Hint 1</summary>

The getter hands out the same object the bean uses for its own state.

</details>

<details>
<summary>Hint 2</summary>

Think about what a caller receives: a reference to the bean's list, not a copy.

</details>

<details>
<summary>Hint 3</summary>

You can hand out an immutable list or a separate copy. Both stop the leak, but they behave differently when the caller tries to modify the result.

</details>

<details>
<summary>Hint 4</summary>

`List.copyOf(permissions)` produces an immutable list that no longer shares anything with the bean's own list. Decide where in the getter to use it.

</details>

## Part 2: Close the leak on the way in

### What you will do

Read the failing check about the setter. A caller passes in a list and keeps a reference to it. Change the bean so that later changes to the caller's list do not reach the bean.

### Success criteria

- The check "Setter does not keep the caller's list" passes
- The check "Setting new permissions still works" still passes
- `AccessPolicyCheck` reports that all checks passed
- You can explain why the setter leaks even though the getter is fixed

### Hints

<details>
<summary>Hint 1</summary>

The caller who passed the list still holds a reference to it.

</details>

<details>
<summary>Hint 2</summary>

Look at the assignment in the setter. Two variables now point to one list.

</details>

<details>
<summary>Hint 3</summary>

Make a copy at the moment you store the value, not at the moment you read it.

</details>

<details>
<summary>Hint 4</summary>

Replace the assignment in the setter by a copy of the argument. Then run the checks again to confirm that nothing else broke.

</details>

## Part 3: Compare a view with a snapshot

### What you will do

Open `ListViews.java`. Before you run it, predict what `view` and `copy` contain after the source list changes. Run it, then follow the `TODO` markers: try to add an element to each list, and wrap a list that contains a `null` element with both approaches.

### Success criteria

- Your written prediction exists before the first run
- You can explain why `view` reflects the new element and `copy` does not
- You observed which of the two lists rejects `add`
- You observed which approach throws an exception for a `null` element
- You can state in one sentence when you would choose each approach

### Hints

<details>
<summary>Hint 1</summary>

One of the two lists is a window onto the original list, and the other is a photo of it.

</details>

<details>
<summary>Hint 2</summary>

Ask who can still change the data behind each list.

</details>

<details>
<summary>Hint 3</summary>

For the `null` experiment, create an `ArrayList`, add `"READ"` and `null`, and pass it to both approaches. Run each in its own try block and print the outcome.

</details>

<details>
<summary>Hint 4</summary>

Wrap each call in `try` and `catch (Exception e)` and print `e.getClass().getSimpleName()`, so you see which one fails and with what exception.

</details>

## Part 4: Check what `final` really protects

### What you will do

Open `FinalField.java`. Predict whether `holder.permissions().add("ADMIN")` compiles and what is printed. Then uncomment the assignment to the field and observe the compiler message. Finally, change `Holder` so that nobody outside the class can modify the permissions.

### Success criteria

- Your written prediction exists before you run the program
- You observe that the `add` works even though the field is `final`
- You observe that reassigning the field does not compile
- After your change, modifying the result from `permissions()` has no effect or throws an exception
- You can explain what `final` guarantees and what it does not

### Hints

<details>
<summary>Hint 1</summary>

`final` is about the variable, not about the object it points to.

</details>

<details>
<summary>Hint 2</summary>

Compare "this field always points to the same list" with "this list never changes".

</details>

<details>
<summary>Hint 3</summary>

To protect the contents, you need a list that does not allow changes, or a copy that is not connected to the field.

</details>

<details>
<summary>Hint 4</summary>

You can either build the field from an immutable list in the first place, or return a protected list from `permissions()`. Compare the two options.

</details>

# Bonus Challenge (Optional)

Open `MutableElements.java`. The bean copies its list with `List.copyOf`, yet a caller can still change a permission. Explain why the copy does not help here, then change `Permission` so that the attack no longer works. Consider what a `record` would give you, and what you would have to change in the code that uses it.

# Reflection Questions

### Implementation & Trade-offs

1. Why did you return an immutable list or a copy from the getter, and what does each option mean for callers?
2. What is the cost of copying the list on every call to a getter in a bean that many requests use?

### Production Readiness

3. How could a leaked reference in an application-scoped bean show up as an intermittent bug in production?
4. Which test would you add to the project so that a future change cannot reintroduce the leak?

### Debugging & Problem Solving

5. Which of the two leaks, in or out, was harder to spot, and why?
6. How would you find out who modified a list that was shared between requests?

### Adaptation / Transfer

7. How would you protect a bean that holds a `Map` or a custom object instead of a `List`?
8. How does the fix change if the bean is `@RequestScoped` instead of `@ApplicationScoped`?
