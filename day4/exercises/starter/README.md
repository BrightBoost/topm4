# Day 4 CDI Lifecycle and References Starter

This single, dependency-free starter project contains the code for the three
morning mini-exercises. It requires JDK 21 or later.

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

The starter is intentionally compilable and runnable before you begin.
Recompile after every change.

## Run a lab

Run the matching main class after compiling:

```bash
java -cp out nl.topicus.day4.exercise1.Main
java -cp out nl.topicus.day4.exercise2.Main
java -cp out nl.topicus.day4.exercise2.ArraysAndStrings
java -cp out nl.topicus.day4.exercise3.AccessPolicyCheck
java -cp out nl.topicus.day4.exercise3.ListViews
java -cp out nl.topicus.day4.exercise3.FinalField
java -cp out nl.topicus.day4.exercise3.MutableElements
```

Run only the commands for the lab you are working on.

## Lab map

| Source directory | Lab instructions | Main classes |
| --- | --- | --- |
| `exercise1` | `../miniExercise1/lab_instructions.md` | `Main` |
| `exercise2` | `../miniExercise2/lab_instructions.md` | `Main`, `ArraysAndStrings` (bonus) |
| `exercise3` | `../miniExercise3/lab_instructions.md` | `AccessPolicyCheck`, `ListViews`, `FinalField`, `MutableElements` (bonus) |

Search for `TODO` in the relevant source directory. The markers follow the
parts in the corresponding lab instructions.

## Exercise 1: how the simulator works

Exercise 1 uses a small simulation of a CDI container (`ScopeSimulator`).
It reads the scope annotations with reflection and creates beans with
JDK proxies, the same techniques you use in this afternoon's project. Write
down your prediction before you read its source.
