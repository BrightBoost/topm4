# Lab: Predict Pass-by-Value

## Scenario / Context

In a code review, one developer claims that Java passes objects by reference. A colleague had written a helper that "replaces" a list parameter, and the caller never saw the new list. Another colleague had appended to a parameter and the caller saw the change immediately. Both behaviors surprised the team, and nobody could explain them with one rule.

This kind of confusion causes real bugs: services that silently change what callers pass in, and helper methods that seem to do nothing. The team wants one mental model that predicts both behaviors correctly.

## Learning Goals

- Predict the output of methods that receive primitives and object references
- Distinguish between reassigning a parameter and mutating an object
- Apply the pass-by-value rule to an attempt at a swap method
- Explain why a swap of two variables cannot work in Java
- Evaluate a claim about references in a code review and correct it
- Design a version that exchanges contents and judge when that is appropriate

## Prerequisites

- JDK 21 or later
- Familiarity with methods, parameters and `StringBuilder`
- Starter project in `../starter` (see its `README.md`)
- No external dependencies are required

Run `nl.topicus.day4.exercise2.Main` from the starter project after compiling it.

---

# Lab Parts

The lab contains **2 parts**.

## Part 1: Predict the output

### What you will do

Open `Main.java` and read the three helper methods. Before you run the program, write down what the first `println` prints. Draw a small sketch that shows the variables `number` and `text` in `main`, the parameters inside each helper, and the objects on the heap.

Run the program and compare it with your prediction.

### Success criteria

- Your written prediction exists before the first run
- Your sketch shows two references to one `StringBuilder` during `changeObject`
- The actual output matches your explanation of each helper call
- You explain why `changePrimitive` has no effect on the caller
- You explain why `replaceObject` has no effect on the caller

### Hints

<details>
<summary>Hint 1</summary>

Ask what exactly gets copied into the parameter when a method is called.

</details>

<details>
<summary>Hint 2</summary>

For an object variable, the value is a reference, not the object itself.

</details>

<details>
<summary>Hint 3</summary>

Go through each helper and ask two questions: did it change the object, or did it only change its own parameter variable?

</details>

<details>
<summary>Hint 4</summary>

Walk through the code line by line and track three things: the value of `number`, which object `text` points to, and which object the parameter `sb` points to inside each helper.

</details>

## Part 2: Try to write `swap`

### What you will do

Implement the `swap` method in `Main.java` so that, after the call, `first` points to the second object and `second` points to the first object. Run the program and see what happens.

Then write a second version, named `swapContents`, that exchanges the text inside the two `StringBuilder` objects. Compare both versions and explain the difference to a colleague.

### Success criteria

- You tried at least one implementation of `swap` that reassigns the parameters
- The output shows that `first` and `second` still hold their original text after `swap`
- `swapContents`, called on the original `first` and `second`, makes the output `second first`
- You explain why the first approach cannot work in Java
- You explain what `swapContents` actually changes

### Hints

<details>
<summary>Hint 1</summary>

Think about which variables the method can reach: its own parameters, and the objects they point to.

</details>

<details>
<summary>Hint 2</summary>

A method can never change which object the caller's variable points to.

</details>

<details>
<summary>Hint 3</summary>

If the caller must see a change, the method has to change the object itself.

</details>

<details>
<summary>Hint 4</summary>

For `swapContents`, read the text of one builder into a `String`, replace the content of the first with the content of the second, and then put the saved text in the second. `setLength(0)` and `append` are useful.

</details>

# Bonus Challenge (Optional)

Run `ArraysAndStrings` after predicting both printed lines. The class passes an `int[]` to two methods and a `String` to a third. Explain each line with the same rule, and explain why `String` behaves differently from `StringBuilder` even though both are objects.

# Reflection Questions

### Implementation & Trade-offs

1. Why is a method that mutates its parameter harder to reason about than one that returns a new value?
2. What did you give up by exchanging contents in `swapContents` instead of reassigning variables?

### Production Readiness

3. What could go wrong if a shared service receives a list from a caller and keeps working on that same list?
4. Which documentation or naming would make it clear that a method modifies its argument?

### Debugging & Problem Solving

5. Which part of your sketch changed your mind about how references work?
6. How would you use a debugger to confirm that two variables point to the same object?

### Adaptation / Transfer

7. How does the pass-by-value rule explain the behavior of a getter that returns an internal list?
8. How would you explain this rule to a developer who is used to languages that pass by reference?
