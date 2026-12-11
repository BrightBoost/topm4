# Lab: Predict the Lifecycle and Scope of a Bean

## Scenario / Context

The webshop team just moved a price cache and a "current user" bean into CDI. During the first test run, a developer is surprised: the `@PostConstruct` message of the cache does not show up at startup, and the user bean seems to be created again for every request. Her teammate worries that the audit helper inside these beans is being shared by accident.

Before the team changes any scope annotations, they want to understand exactly when the container creates and destroys each bean. A wrong guess here leads to stale data, duplicate resources or a nasty bug that only appears under load.

## Learning Goals

- Predict when constructors and lifecycle callbacks run for each scope
- Apply the `@Dependent`, `@ApplicationScoped` and `@RequestScoped` rules to a trace
- Explain why a client proxy delays the creation of a bean
- Evaluate which data belongs in a request-scoped bean
- Justify a scope choice for a given piece of state
- Adapt the scenario to predict what happens outside an active request

## Prerequisites

- JDK 21 or later
- Familiarity with `@PostConstruct` and `@PreDestroy`
- The scope overview from the morning session
- Starter project in `../starter` (see its `README.md`)
- No external dependencies are required

Run `nl.topicus.day4.exercise1.Main` from the starter project after compiling it.

---

# Lab Parts

The lab contains **3 parts**.

## Part 1: Predict and verify the trace

### What you will do

Open `Main.java`, `PriceCache.java`, `CurrentUser.java` and `AuditTrail.java`. Note the scope annotation on each bean and the `@Inject` fields. Before you run anything, write down the full trace you expect: every constructor, `@PostConstruct`, call and `@PreDestroy`, in order, including the instance numbers.

Then run the program, compare the actual trace with your prediction, and mark every line where you were wrong.

### Success criteria

- Your written prediction exists before the first run
- You can say when each bean is created: at startup, at first call or per request
- You can say how many instances of each bean exist at the end of the run
- You can say when each instance is destroyed
- You explain the order of the lines when a bean has an injected `@Dependent` bean
- Every mismatch between prediction and trace has a written explanation

### Hints

<details>
<summary>Hint 1</summary>

The three scopes answer two questions: how long does an instance live, and who shares it?

</details>

<details>
<summary>Hint 2</summary>

Look at what `Main` holds on to: a plain bean or a reference that stands between the caller and the instance.

</details>

<details>
<summary>Hint 3</summary>

An injected `@Dependent` bean belongs to the bean it is injected into. Think about when its owner is created and when its owner is destroyed.

</details>

<details>
<summary>Hint 4</summary>

Make a table with one row per bean and these columns: created when, `@PostConstruct` when, destroyed when, number of instances. Fill it in before you write the trace.

</details>

## Part 2: Change the scenario

### What you will do

Make two changes and predict the outcome of each before running it.

First, uncomment the last line of `Main` so that `user.accountId()` is called after the request has ended. Predict what happens and run it.

Second, decide what you would add to `Main` so that the `@PostConstruct` of `PriceCache` runs at startup instead of during the first request. Make the change and check the trace.

### Success criteria

- Your prediction for the call outside a request is written down
- The run shows an exception that names the missing request context
- You explain why the request-scoped bean cannot answer without an active request
- The trace shows the `PriceCache` callback before `== begin request 1`
- You explain why starting the application did not create the bean on its own

### Hints

<details>
<summary>Hint 1</summary>

A request-scoped bean needs a context to live in. Ask yourself which context exists after `endRequest()`.

</details>

<details>
<summary>Hint 2</summary>

The reference you hold does not contain an instance. Something has to ask a context for one.

</details>

<details>
<summary>Hint 3</summary>

An instance is created when a method is called through the reference. Think about what you could call during startup.

</details>

<details>
<summary>Hint 4</summary>

Place a single call to a `PriceCache` method between `container.startup()` and the first `beginRequest`. Check which lines appear and in which order.

</details>

## Part 3: Choose what goes in a request-scoped bean

### What you will do

The team wants to keep the following data in beans. For each item, choose `@Dependent`, `@ApplicationScoped`, `@RequestScoped` or "not in a bean field at all", and write one sentence of justification.

- The account id of the logged-in user
- A correlation id for log lines
- A cache of product prices shared by all customers
- The preferred language of the current user
- A running total of all orders placed today
- A short-lived helper that formats one report

### Success criteria

- Every item has a scope choice and a written justification
- Your choices distinguish between data per request and data per application
- You identify at least one item that is risky to keep in an application-scoped field
- You can name which of your choices would need a client proxy

### Hints

<details>
<summary>Hint 1</summary>

Ask who should see this data: only the current request, or everyone.

</details>

<details>
<summary>Hint 2</summary>

Data that differs per user is dangerous in a bean that is shared by all users.

</details>

<details>
<summary>Hint 3</summary>

A running total changes while many requests are active. Think about who reads it and who writes it at the same time.

</details>

<details>
<summary>Hint 4</summary>

Group the six items under three headings: per request, shared and read-mostly, shared and changing. Then map each heading to a scope.

</details>

# Bonus Challenge (Optional)

Add a second bean that is `@ApplicationScoped` and injects `CurrentUser`. Call it from two different requests and predict which `CurrentUser` instance it talks to each time. Then write down what would happen if the container injected the real `CurrentUser` instance directly instead of a reference that looks the instance up.

# Reflection Questions

### Implementation & Trade-offs

1. Why does the container create `PriceCache` on the first call and not at startup, and what does that save or cost?
2. Which scope did you pick for the running total, and what trade-off did you accept?

### Production Readiness

3. What could go wrong in production if a `@PostConstruct` loads a large dataset lazily on the first request?
4. Which log lines would help you see when beans are created and destroyed in a real application?

### Debugging & Problem Solving

5. Which line of the trace did you predict wrongly, and what rule did you miss?
6. How would you find out why a bean is created more often than you expect?

### Adaptation / Transfer

7. How would the trace change if `AuditTrail` were `@ApplicationScoped` instead of `@Dependent`?
8. How would you handle a background job that needs the current user but runs outside any request?
