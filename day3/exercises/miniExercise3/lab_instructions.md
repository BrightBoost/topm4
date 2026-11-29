# Lab: Summarize Orders with Streams

## Scenario / Context

The warehouse team receives a flat list of order lines and needs a daily summary by department. The current report uses nested conditions and manual maps, and a second report needs a different sort order. The team wants both reports to be concise without making the data flow harder to audit.

## Learning Goals

- Refactor a nested loop into a stream pipeline
- Use `filter`, `map`, and collectors to transform data
- Group objects with `groupingBy`
- Sort by multiple fields with `Comparator`
- Distinguish a natural order from a use-case-specific order

## Prerequisites

- JDK 21 or later
- Familiarity with lambdas and basic collections
- Starter project in `../starter` (see its `README.md`)
- No external dependencies are required

The starter provides this data model and sample data:

```java
record OrderLine(String department, String sku, int quantity, int unitPriceCents) {
    int totalCents() {
        return quantity * unitPriceCents;
    }
}

var orders = List.of(
    new OrderLine("BOOKS", "B-20", 2, 1500),
    new OrderLine("TOOLS", "T-10", 1, 4200),
    new OrderLine("BOOKS", "B-10", 4, 800),
    new OrderLine("TOOLS", "T-10", 3, 4200),
    new OrderLine("GARDEN", "G-30", 1, 2300)
);
```

Add imports for `java.util.*` and `java.util.stream.Collectors`.
Run `nl.topicus.day3.exercise3.Main` from the starter project after compiling it.

---

# Lab Parts

The lab contains **2 parts**.

## Part 1: Replace a nested report loop

### What you will do

Write an imperative report that groups qualifying order lines by department. A line qualifies when its quantity is at least two and its total is at least 3,000 cents. Refactor the report into a stream pipeline that collects each department's matching SKUs.

### Success criteria

- The stream report contains exactly the same qualifying lines as the loop
- Results are grouped by department
- The pipeline has a clear source, intermediate operations, and terminal operation
- You can explain why the pipeline does no work without its terminal operation

### Hints

<details>
<summary>Hint 1</summary>

First make the loop correct. It gives you a reference result for the refactor.

</details>

<details>
<summary>Hint 2</summary>

Use one condition for the two qualification rules, then group the surviving lines.

</details>

<details>
<summary>Hint 3</summary>

Filter the stream, then use `groupingBy` with a downstream `mapping` collector to keep only SKU strings.

</details>

<details>
<summary>Hint 4</summary>

The collector shape is `groupingBy(OrderLine::department, mapping(OrderLine::sku, toList()))`. Add the two conditions before `collect`.

</details>

## Part 2: Add totals and a stable display order

### What you will do

Calculate total cents by department and display order lines by department, then SKU. Use a collector for the totals and a composed comparator for the display list. Explain why this comparator does not define the class's natural order.

### Success criteria

- Department totals match a manual calculation
- The display order is department-first, then SKU
- Sorting does not mutate the source list
- Your explanation distinguishes `Comparable` from `Comparator`

### Hints

<details>
<summary>Hint 1</summary>

Keep aggregation and display ordering as separate operations.

</details>

<details>
<summary>Hint 2</summary>

For totals, group by department and sum `totalCents()`.

</details>

<details>
<summary>Hint 3</summary>

Use `groupingBy` with `summingInt`, and build the sort with `Comparator.comparing` followed by `thenComparing`.

</details>

<details>
<summary>Hint 4</summary>

Use `Comparator.comparing(OrderLine::department).thenComparing(OrderLine::sku)`. `Comparable` belongs to the type's chosen natural order; a `Comparator` describes an external ordering.

</details>

# Bonus Challenge (Optional)

Add a report that joins the distinct department names with commas. Then compare the stream version with a loop and decide which is easier for a teammate to maintain.

# Reflection Questions

### Implementation & Trade-offs

1. Which parts of the loop became clearer in the pipeline, and which became less obvious?
2. Why is the department/SKU ordering a `Comparator` choice rather than a natural order for `OrderLine`?

### Production Readiness

3. What input validation would the report need if quantities or unit prices came from an external system?
4. How would you keep the totals correct if the number of order lines exceeded the range of `int`?

### Debugging & Problem Solving

5. How did comparing the loop result with the collector result help find mistakes?
6. Which collector's generic type was most difficult to reason about?

### Adaptation / Transfer

7. How would the pipeline change if each order line contained multiple tags that also needed grouping?
8. When would you keep the original loop because the pipeline obscures the business rules?

