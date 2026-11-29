# Day 3 Functional Java Starter

This single, dependency-free starter project contains the code for all five
morning mini-exercises and the optional records-and-sealed-types lab. It
requires JDK 21 or later.

## Compile the starter

Run these commands from this directory.

macOS or Linux:

```bash
mkdir -p out
javac --release 21 -d out $(find src/main/java -name '*.java')
```

Windows PowerShell:

```powershell
New-Item -ItemType Directory -Force out
$files = Get-ChildItem src/main/java -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac --release 21 -d out $files
```

The starter is intentionally compilable before you begin. The invalid
effectively-final example in Exercise 1 is commented out; uncomment it only
when the lab asks you to observe the compiler error, then comment it again.

## Run a lab

Run the matching main class after compiling:

```bash
java -cp out nl.topicus.day3.exercise1.Main
java -cp out nl.topicus.day3.exercise2.Main
java -cp out nl.topicus.day3.exercise3.Main
java -cp out nl.topicus.day3.exercise4.Main
java -cp out nl.topicus.day3.exercise5.Main
java -cp out nl.topicus.day3.bonus.Main
```

Run only the command for the lab you are working on.

## Lab map

| Source directory | Lab instructions | Main class |
| --- | --- | --- |
| `exercise1` | `../miniExercise1/lab_instructions.md` | `nl.topicus.day3.exercise1.Main` |
| `exercise2` | `../miniExercise2/lab_instructions.md` | `nl.topicus.day3.exercise2.Main` |
| `exercise3` | `../miniExercise3/lab_instructions.md` | `nl.topicus.day3.exercise3.Main` |
| `exercise4` | `../miniExercise4/lab_instructions.md` | `nl.topicus.day3.exercise4.Main` |
| `exercise5` | `../miniExercise5/lab_instructions.md` | `nl.topicus.day3.exercise5.Main` |
| `bonus` | `../miniExerciseBonus/lab_instructions.md` | `nl.topicus.day3.bonus.Main` |

Search for `TODO` in the relevant source directory. The markers follow the
tasks and parts in the corresponding lab instructions.

## Inspect Exercise 1 bytecode

After adding lambda versions to Exercise 1, inspect the generated code:

```bash
javap -classpath out -c -p nl.topicus.day3.exercise1.Main
javap -classpath out -c -p 'nl.topicus.day3.exercise1.Main$1'
```

The first command shows the lambda's `invokedynamic` call site. The second
shows the first anonymous implementation.
