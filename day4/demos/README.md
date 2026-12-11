# Day 4: follow-along demos

One Maven project for the instructor demos. Requires JDK 21 or later and Maven;
Maven downloads Weld and the test dependencies on the first run. Run commands
from this directory. The examples use Jakarta CDI with Weld SE, not Spring or
the older `javax` namespace.

```bash
mvn test
```

The three mini-exercises have their own starter project in
[`../exercises/starter`](../exercises/starter); these demos do not change it.

## 1. JDK dynamic proxy

```bash
mvn compile exec:java -Dexec.mainClass=nl.topicus.day4.proxy.ProxyDemo
```

Open `proxy/ProxyDemo.java` and `proxy/RealGreetingService.java`. Predict the
logs for `greet` and `greetTwice`: the outer call crosses the proxy, but the
two calls on `this` do not. The invalid name demonstrates unwrapping
`InvocationTargetException` so the caller sees the original exception. JDK
proxies require an interface; real CDI implementations need not use JDK
proxies. Do not generalize this self-invocation result to every CDI implementation.

## 2. CDI interceptor

```bash
mvn compile exec:java -Dexec.mainClass=nl.topicus.day4.interceptor.InterceptorDemo
```

Walk through `Logged`, `OrderService`, `LoggingInterceptor` and `InterceptorDemo`.
The enabled interceptor logs before and after the target, and returns its result.
For the slide's experiments, edit `LoggingInterceptor` and rerun the command:

1. Remove `@Priority`: the binding remains, but the interceptor is not enabled;
   only the target and caller lines appear. Restore `@Priority`.
2. Replace the `context.proceed()` call and subsequent lines with `return null;`:
   the interceptor runs, but the target does not and the caller receives `null`.
   Restore the original code afterward.
3. Optional self-invocation check: uncomment the `service.placeTwoOrders("coffee")`
   call in `InterceptorDemo` to call a `@Logged` method from another method in
   `OrderService`. Self-invocation behavior differs between CDI implementations, so
   run this on the same implementation the group uses in the bonus.

The demo explicitly registers its beans, and has no `beans.xml` enabling the
interceptor. In a real application, an interceptor can instead be enabled in
`beans.xml`. Interceptor output describes method interception, not scope routing.

## 3. CDI decorator (optional)

```bash
mvn compile exec:java -Dexec.mainClass=nl.topicus.day4.decorator.DecoratorDemo
```

Compare `DiscountPaymentService` with the generic logging interceptor. The
decorator implements `PaymentService`, calls its `@Delegate` and applies a
domain-specific discount. `@Priority` enables it; remove it and rerun to see
the undecorated price. Restore the annotation afterward.

## 4. Conversation scope

```bash
mvn compile exec:java -Dexec.mainClass=nl.topicus.day4.conversation.ConversationDemo
```

Follow `ConversationDemo`, `Checkout`, then `SimulatedSession`. Compare the
printed instance IDs and lifecycle callbacks:

1. A new conversation is transient. `begin()` promotes it to a long-running
   conversation and gives it an ID.
2. A later request carrying that ID resumes the same checkout and its item.
3. A request without the ID gets a separate transient checkout, destroyed
   at request end.
4. `end()` makes the original conversation transient; it is destroyed when
   that request ends. Session shutdown also cleans up unfinished conversations.

Unlike request scope, a long-running conversation spans selected requests;
unlike session scope, a session can contain multiple separate conversations.
In a web application the web container normally activates the contexts, and
the conversation ID must be propagated to the next request (often as `cid`).
Here Weld-specific bound contexts and in-memory maps simulate that work; they
are not HTTP, a JSF navigation example, or a portable CDI API. Do not use this
helper as application infrastructure. Conversation beans must be passivation
capable; `Checkout` implements `Serializable`. Conversations can also expire
or be destroyed with their session, so do not treat them as permanent storage.

## Instructor notes

Each CDI demo starts and closes its own Weld container with explicit bean
registration. This prevents the examples from accidentally activating each
other. Container startup/shutdown messages and generated IDs vary by run.
Restore any classroom edits before running `mvn test` again.
