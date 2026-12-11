# Answer Key: Day 4 Mini Exercises

For instructors only. Do not share this file with participants before the exercises are finished. All code and output below was run against the starter project in `starter/` with JDK 21 or later.

---

# Mini Exercise 1: Predict the Lifecycle and Scope of a Bean

## Part 1: Expected trace

Running `nl.topicus.day4.exercise1.Main` prints the following. The numbers are instance ids.

```text
== startup
== begin request 1
    PriceCache#1 constructor
    AuditTrail#2 constructor
    AuditTrail#2 @PostConstruct
    PriceCache#1 @PostConstruct
    PriceCache#1 lookup apple
    AuditTrail#2 record: price lookup apple
    PriceCache#1 lookup pear
    AuditTrail#2 record: price lookup pear
    CurrentUser#3 constructor
    AuditTrail#4 constructor
    AuditTrail#4 @PostConstruct
    CurrentUser#3 @PostConstruct
    CurrentUser#3 accountId
    AuditTrail#4 record: account read
== end request
    CurrentUser#3 @PreDestroy
    AuditTrail#4 @PreDestroy
== begin request 2
    PriceCache#1 lookup apple
    AuditTrail#2 record: price lookup apple
    CurrentUser#5 constructor
    AuditTrail#6 constructor
    AuditTrail#6 @PostConstruct
    CurrentUser#5 @PostConstruct
    CurrentUser#5 accountId
    AuditTrail#6 record: account read
    CurrentUser#5 accountId
    AuditTrail#6 record: account read
== end request
    CurrentUser#5 @PreDestroy
    AuditTrail#6 @PreDestroy
== shutdown
    PriceCache#1 @PreDestroy
    AuditTrail#2 @PreDestroy
```

## Part 1: Summary table

| Bean | Created | `@PostConstruct` | Destroyed | Instances in this run |
| --- | --- | --- | --- | --- |
| `PriceCache` (`@ApplicationScoped`) | On the first call, not at startup | Right after creation and injection, before the first call runs | At shutdown | 1 |
| `CurrentUser` (`@RequestScoped`) | On the first call in each request | Right after creation and injection | When the request ends | 2 (one per request) |
| `AuditTrail` (`@Dependent`) | When its owner is created | Right after its own creation, before the owner's callback | When its owner is destroyed | 3 (one for `PriceCache`, one per `CurrentUser`) |

## Part 1: Points to bring up

- **Nothing happens at startup.** `Main` holds a proxy, so no instance exists until a method is called through it. This is the surprise from the scenario.
- **Order of lines on creation.** Constructor of the owner, then injection (which creates the dependent bean, including its `@PostConstruct`), then `@PostConstruct` of the owner. That is why `AuditTrail#2 @PostConstruct` comes before `PriceCache#1 @PostConstruct`.
- **Order of lines on destruction.** The owner's `@PreDestroy` runs first, then the dependent beans are destroyed.
- **The `@Dependent` bean is not shared.** `PriceCache` and `CurrentUser` each get their own `AuditTrail`, which answers the teammate's worry in the scenario. There is no client proxy for it, because there is no context to look it up in.
- **Instance ids are not reused.** Request 2 creates `CurrentUser#5`, not a second `CurrentUser#3`, so the ids show the count of instances directly.

Common mistakes:

- Expecting `PriceCache#1 @PostConstruct` before `== begin request 1`.
- Expecting `CurrentUser` to be shared between the two requests.
- Expecting the `AuditTrail` to be one shared instance.
- Putting the dependent bean's `@PreDestroy` before the owner's.

## Part 2: Call outside a request

After the call to `container.shutdown()`, `user.accountId()` fails with:

```text
Exception in thread "main" nl.topicus.day4.exercise1.ScopeSimulator$ContextNotActiveException: No active request context for CurrentUser
```

Explanation: the reference that `Main` holds does not contain an instance. On every call it asks the request context for one, and after `endRequest()` no request context exists. In real CDI the same situation throws a `ContextNotActiveException`.

## Part 2: Create `PriceCache` at startup

Add one call to a `PriceCache` method between `container.startup()` and the first `beginRequest`:

```java
container.startup();
cache.lookup("warm-up");
```

The trace then begins with:

```text
== startup
    PriceCache#1 constructor
    AuditTrail#2 constructor
    AuditTrail#2 @PostConstruct
    PriceCache#1 @PostConstruct
    PriceCache#1 lookup warm-up
    AuditTrail#2 record: price lookup warm-up
== begin request 1
```

Explanation: starting the application does not create the bean on its own. An instance is created when a method is called through the proxy. In a real container, you would use a startup hook that is specific to the implementation, for example an observer for the startup event in Quarkus.

## Part 3: Suggested choices

| Data | Suggested choice | Justification |
| --- | --- | --- |
| Account id of the logged-in user | `@RequestScoped` | Differs per request, and is read by many beans |
| Correlation id for log lines | `@RequestScoped` | Belongs to one request and must not leak into another |
| Cache of product prices | `@ApplicationScoped` | Shared and read-mostly; one copy saves memory |
| Preferred language of the current user | `@RequestScoped` | Differs per user and is needed throughout the request |
| Running total of all orders today | `@ApplicationScoped`, with care | Shared by definition, but concurrent writes make it unsafe without thread-safe design (Day 5) |
| Short-lived helper that formats one report | `@Dependent` | Owned by one other bean and discarded with it |

Points to bring up:

- Per-user data in an application-scoped field is the classic leak: the second request overwrites the first.
- The running total is the risky item. Accept "application-scoped" or "not in a bean field at all, store it in a database or atomic counter", as long as the justification names concurrent access.
- Client proxies are needed for `@RequestScoped` and `@ApplicationScoped` beans. `@Dependent` has no client proxy.

## Bonus

An `@ApplicationScoped` bean is created once. If the container injected the real `CurrentUser` instance directly, the bean would keep the instance of the first request for its whole lifetime, and every later request would see the account of the first user. The proxy avoids this by asking the request context on every call, so the same injected reference reaches `CurrentUser#3` in request 1 and `CurrentUser#5` in request 2.

## Reflection questions: discussion pointers

1. Lazy creation avoids work for beans that are never used and speeds up startup. The cost is that the first caller pays for the creation, and that initialization errors show up late.
2. Look for a justification that mentions concurrent writes, or a different storage location.
3. The first request becomes slow, and with several simultaneous first requests, the loading may happen under contention. Preloading at startup or a separate warm-up is the usual answer.
4. Log creation and destruction in the callbacks, with the instance id and the scope, as `TracedBean` does.
5. Accept any honest answer; the typical misses are the lazy creation and the order of dependent callbacks.
6. Log in the constructor and look at the call stack, or check whether the bean is `@Dependent` and injected at several places.
7. One `AuditTrail` instance would be shared by `PriceCache` and every `CurrentUser`, created on the first call, and destroyed at shutdown. Ids `#4` and `#6` would not appear.
8. Options: pass the user explicitly into the job, or activate a request context for the job, if the container supports it.

---

# Mini Exercise 2: Predict Pass-by-Value

## Part 1: Expected output

```text
1 hello world
```

| Call | What is copied | Effect on the caller |
| --- | --- | --- |
| `changePrimitive(number)` | The value `1` | None. The parameter `x` is a separate variable |
| `changeObject(text)` | The reference to the `StringBuilder` | The object is changed, so the caller sees `hello world` |
| `replaceObject(text)` | The reference to the `StringBuilder` | None. The parameter now points to a new object, and `text` still points to the old one |

Expected sketch: in `main`, `text` points to one `StringBuilder` on the heap. During `changeObject` and `replaceObject`, the parameter `sb` is a second variable that initially points to the same object. In `replaceObject`, `sb` is then redirected to a new object, which is discarded afterwards.

Common mistakes:

- Expecting `99` for `number`. That would mean pass-by-reference for primitives.
- Expecting `other` as the final text. That would mean the method can change the caller's variable.
- Saying that "objects are passed by reference". The reference itself is passed by value.

## Part 2: `swap` and `swapContents`

An attempt that reassigns the parameters has no effect on the caller:

```java
static void swap(StringBuilder a, StringBuilder b) {
    StringBuilder tmp = a;
    a = b;
    b = tmp;
}
```

A version that exchanges the contents works, because it changes the objects themselves:

```java
static void swapContents(StringBuilder a, StringBuilder b) {
    String saved = a.toString();
    a.setLength(0);
    a.append(b);
    b.setLength(0);
    b.append(saved);
}
```

Calling `swap(first, second)` and then printing gives:

```text
first second
```

Calling `swapContents(first, second)` on the same objects and printing again gives:

```text
second first
```

Points to bring up:

- `swap` only exchanges its own two parameter variables, which are copies of the references. The caller's `first` and `second` are untouched.
- `swapContents` changes the state of the two objects, so both references now see different text, and the caller's variables still point to the same objects as before.
- Swapping variables is impossible in Java. A method can only change the objects it can reach, never the caller's variables.
- `swapContents` only works for mutable types. It would not work for `String`, and it is a bad idea for objects that other code relies on to stay constant.

## Bonus: `ArraysAndStrings`

Output:

```text
[42, 2, 3]
hello
```

- `fill` changes the array object, which the caller shares, so `42` appears.
- `shrink` assigns a new array to its own parameter, so the caller's array is unchanged.
- `shout` assigns a new `String` to its own parameter and returns it, but the result is discarded, and `String` objects cannot be modified in place anyway. The caller's `word` stays `hello`.
- `String` is immutable: every "change" creates a new object, so there is no way to modify the one the caller holds. `StringBuilder` is mutable, so changes are visible to everyone who holds a reference to it.

## Reflection questions: discussion pointers

1. A method that returns a new value has no hidden effects, so the caller sees all changes at the call site. Mutating parameters makes the effect invisible in the signature.
2. `swapContents` only works for mutable objects and changes state that other holders of the reference may rely on.
3. The caller can change the list while the service is working on it, and the service can change the caller's list. Defensive copies, as in Exercise 3, solve this.
4. Names like `appendTo`, `fill`, or documentation that states "modifies the argument". Preferably return a new value instead.
5. Accept any honest answer. A typical one: seeing that `sb` is a second reference, not the object itself.
6. Set a breakpoint, and compare the object identity shown in the variables view, or evaluate `a == b`.
7. The getter returns a copy of the reference, so the caller holds a second reference to the same internal list, and every change by the caller is a change to the bean's state.
8. "Java copies the value of every variable you pass. For an object that value is the address, so you can change the object but you cannot change which object the caller's variable points to."

---

# Mini Exercise 3: Stop References from Escaping a Shared Bean

## Starting point

Running `nl.topicus.day4.exercise3.AccessPolicyCheck` on the starter code prints:

```text
FAIL  Getter does not leak the internal list
FAIL  Setter does not keep the caller's list
PASS  Default permissions are READ
PASS  Setting new permissions still works
2 check(s) failed
```

## Parts 1 and 2: Solution

```java
public List<String> getPermissions() {
    return List.copyOf(permissions);
}

public void setPermissions(List<String> permissions) {
    this.permissions = List.copyOf(permissions);
}
```

After the fix:

```text
PASS  Getter does not leak the internal list
PASS  Setter does not keep the caller's list
PASS  Default permissions are READ
PASS  Setting new permissions still works
All checks passed
```

Points to bring up:

- The original getter returns the same list object the bean uses internally, so `getPermissions().add("ADMIN")` changes the state of the bean for every user, because the bean is shared.
- The original setter stores the caller's list. The caller still holds a reference and can change the bean's state afterwards. Fixing only the getter leaves this open.
- Copying at the point of storing breaks the link on the way in, and copying or restricting at the point of returning protects the way out.

Alternative accepted solutions:

- Return `Collections.unmodifiableList(permissions)`. This passes the checks, but the caller's `ADMIN` would show through if the bean ever changes the underlying list. Since the setter stores a copy and nothing else changes the list, it is safe here, so accept it and ask the group what happens if a later method modifies `permissions`.
- Return `new ArrayList<>(permissions)`. This passes the checks, but callers can modify their own copy without noticing that the change is lost. Throwing on modification (as `List.copyOf` does) makes the mistake visible.

## Part 3: `ListViews`

Output of the program after the solution is added:

```text
view: [READ, ADMIN]
copy: [READ]
view.add: UnsupportedOperationException
copy.add: UnsupportedOperationException
unmodifiableList: accepted
copyOf: NullPointerException
```

Code for the extra experiments:

```java
try { view.add("X"); } catch (Exception e) { System.out.println("view.add: " + e.getClass().getSimpleName()); }
try { copy.add("X"); } catch (Exception e) { System.out.println("copy.add: " + e.getClass().getSimpleName()); }

List<String> withNull = new ArrayList<>();
withNull.add("READ");
withNull.add(null);
try { Collections.unmodifiableList(withNull); System.out.println("unmodifiableList: accepted"); } catch (Exception e) { System.out.println("unmodifiableList: " + e.getClass().getSimpleName()); }
try { List.copyOf(withNull); System.out.println("copyOf: accepted"); } catch (Exception e) { System.out.println("copyOf: " + e.getClass().getSimpleName()); }
```

Points to bring up:

- `unmodifiableList` is a read-only view: it blocks changes through the view, but reflects changes in the underlying list. Use it when you want to expose a live, read-only window.
- `List.copyOf` is an immutable snapshot at the moment of the call. Use it when the result must not change afterwards, or when the source belongs to someone else.
- `List.copyOf` throws a `NullPointerException` for `null` elements, `Collections.unmodifiableList` does not.
- If the argument is already an immutable list from `List.of` or `List.copyOf`, `List.copyOf` may return the same list instead of a new one. This is safe, because the list cannot change.
- Neither approach copies the elements. This is the topic of the bonus.

## Part 4: `FinalField`

The starter prints:

```text
[READ, ADMIN]
```

Uncommenting `holder.permissions = new ArrayList<>();` gives a compiler error: `cannot assign a value to final variable permissions`.

One solution is to return a copy from the accessor:

```java
List<String> permissions() {
    return List.copyOf(permissions);
}
```

With a `try`/`catch` around `add`, the program then prints:

```text
rejected: UnsupportedOperationException
[READ]
```

Another solution is to build the field from an immutable list:

```java
private final List<String> permissions = List.of("READ");
```

This also works if the bean never needs to change the list. If the bean must change its own list, use the first solution.

Points to bring up:

- `final` fixes the variable: it always points to the same list. It says nothing about the contents of the list.
- A `final` field with a mutable object gives a false feeling of safety, especially in beans.
- Real immutability needs an immutable type, or a copy that is not connected to the field.

## Bonus: `MutableElements`

The starter prints:

```text
[ADMIN]
```

`List.copyOf` copies the list structure, not the `Permission` objects. The caller still reaches the same mutable `Permission` through the list, and `setName` changes the object inside the bean.

One solution is to make `Permission` immutable by turning it into a record:

```java
record Permission(String name) { }
```

The line `service.getPermissions().get(0).setName("ADMIN")` no longer compiles, because a record has no setter. The program prints:

```text
[Permission[name=READ]]
```

Points to bring up:

- Copying the list is a shallow copy. Protection of the elements needs immutable elements.
- What changes for the calling code: every place that used `getName()` and `setName()` needs to use `name()`, and every place that modified a permission needs to create a new one with the changed value.
- A deep copy of mutable elements is the alternative, but it is more work and easy to get wrong. Prefer immutable element types.

## Reflection questions: discussion pointers

1. An immutable list makes mistakes visible with an exception, and a copy hides them but is simple. Callers must not rely on being able to modify the result.
2. Copying a short list is cheap. For large lists it costs memory and time per call. Options: cache an immutable list in the bean and return it, since it never changes after construction or after a call to the setter.
3. One request modifies the list and later requests behave differently, so the bug depends on request order and is hard to reproduce.
4. A test like `AccessPolicyCheck`, run as part of the build, for every bean that exposes collections.
5. Accept any answer. The inbound leak is typically harder to see, because the setter looks harmless.
6. Wrap the list in a class that logs on modification, or hand out an immutable list so the first modification fails with a stack trace.
7. `Map.copyOf` and `Set.copyOf` exist. For custom objects, use immutable types or copy constructors.
8. The leak is less severe, because a request-scoped bean is not shared between requests, but a leak is still possible between beans in the same request. The fix stays the same, and the damage is smaller.
