# Lab: Predict a Lazy Stream Pipeline

## Scenario / Context

An engineer added diagnostic `peek` calls to an inventory pipeline, but the log output is shorter and differently ordered than expected. Before relying on those logs, the team wants to understand when a stream processes each value and what happens when nobody asks for a result.

## Learning Goals

- Predict intermediate-operation execution order
- Explain stream laziness and short-circuiting
- Verify a prediction with a terminal operation
- Recognize why side effects make stream pipelines harder to reason about

## Prerequisites

- JDK 21 or later
- Familiarity with `Stream`, lambdas, and `filter`
- Starter project in `../starter` (see its `README.md`)
- No external dependencies are required

Run `nl.topicus.day3.exercise4.Main` from the starter project after compiling it.

---

# Lab Parts

The lab contains **2 parts**.

## Part 1: Predict and verify element flow

### What you will do

Before running the code below, write down every line you expect it to print and the final result. Run it, compare the actual trace with your prediction, and explain why some values do not reach every operation.

```java
var result = java.util.stream.Stream.of(1, 2, 3, 4, 5)
    .peek(n -> System.out.println("source " + n))
    .filter(n -> {
        System.out.println("filter " + n);
        return n % 2 == 1;
    })
    .map(n -> {
        System.out.println("map " + n);
        return n * 10;
    })
    .limit(2)
    .toList();

System.out.println("result " + result);
```

### Success criteria

- Your written prediction is recorded before execution
- The observed trace and result are recorded
- You explain why operations run element-by-element
- You identify why `limit(2)` stops the upstream work early

### Hints

<details>
<summary>Hint 1</summary>

Streams usually pass one element through the pipeline at a time.

</details>

<details>
<summary>Hint 2</summary>

For each source value, track whether it passes the filter before moving on.

</details>

<details>
<summary>Hint 3</summary>

`limit` is downstream of `map`; count how many values must reach it before it can finish.

</details>

<details>
<summary>Hint 4</summary>

Make a table with columns for source, filter result, map output, and whether the limit has already been satisfied.

</details>

## Part 2: Remove the terminal operation

### What you will do

Create a second pipeline with the same `peek`, `filter`, `map`, and `limit` operations, but omit the terminal operation. Predict and check whether any diagnostic lines appear. Then add a terminal operation and compare the behavior.

### Success criteria

- The pipeline without a terminal operation produces no element-processing trace
- Adding a terminal operation causes the pipeline to execute
- You explain why constructing a stream is not the same as processing it
- You identify why `peek` output should not be used as production logging

### Hints

<details>
<summary>Hint 1</summary>

Intermediate operations describe work; they do not request a result.

</details>

<details>
<summary>Hint 2</summary>

Compare the pipeline before and after a call such as `toList()`.

</details>

<details>
<summary>Hint 3</summary>

Terminal operations include `toList`, `forEach`, `count`, and match/find operations.

</details>

<details>
<summary>Hint 4</summary>

Assigning the result of `filter` or `map` to a variable still leaves a stream pipeline. Add a terminal operation to consume it.

</details>

# Bonus Challenge (Optional)

Move `limit(2)` before the filter and map. Predict the new trace, run it, and explain why the same `limit` value can produce a different number of final results.

# Reflection Questions

### Implementation & Trade-offs

1. How did placing `limit` after `map` affect the amount of upstream work?
2. What information did `peek` reveal, and why is it a poor substitute for a logging strategy?

### Production Readiness

3. What could happen if a production pipeline depends on side effects inside `peek`?
4. Which metrics or structured logs would you use to observe a large data-processing job?

### Debugging & Problem Solving

5. Which element's path through the pipeline surprised you most?
6. What prediction method helped you track short-circuiting accurately?

### Adaptation / Transfer

7. How could parallel execution change the order of diagnostic output?
8. How would you redesign a pipeline that must reliably record every rejected item?


