# Day 3 Demos

Requirements: JDK 21 or later (`java`, `javac`, and `javap`).

Run the commands below from this directory. Each source file is self-contained
and compiled into its own output directory.

## 1. Comparator: anonymous class and lambda

Compile and run both implementations, then inspect the generated class files
and bytecode:

```bash
mkdir -p build/comparator
javac -d build/comparator comparator/Demo.java
find build/comparator -maxdepth 1 -type f -print
java -cp build/comparator Demo
javap -classpath build/comparator -c -p Demo
javap -classpath build/comparator -c 'Demo$1'
```

The anonymous class produces `Demo$1.class`; the lambda does not produce an
additional class file at compile time. In `Demo`, look for `invokedynamic` and
the synthetic `lambda$...` method. The anonymous class's `compare` method is
in `Demo$1`. Exact bytecode and constant-pool indexes vary by JDK version.
Optionally inspect the `BootstrapMethods` attribute with:

```bash
javap -classpath build/comparator -v -p Demo
```

## 2. Stream execution order with `peek`

```bash
mkdir -p build/streams
javac -d build/streams streams/PeekDemo.java
java -cp build/streams PeekDemo
```

The first pipeline prints each element as it passes through the stages. The
second pipeline has no terminal operation, so it prints nothing.

## 3. Optional: `orElse` and `orElseGet`

```bash
mkdir -p build/optional
javac -d build/optional optional/OptionalDemo.java
java -cp build/optional OptionalDemo
```

With a present value, `orElse` still calls `createDefault()` because method
arguments are evaluated eagerly. `orElseGet` calls it only when the Optional
is empty.

On Windows, replace `:` with `;` if combining classpath entries.
