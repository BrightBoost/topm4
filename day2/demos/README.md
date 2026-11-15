# Day 2 Demos

Requirements: JDK 21 or later (`java`, `javac`, `javap`, and `jar`).

## 1. Inspect bytecode

From this directory, compile the example into a separate output directory:

```bash
javac -d build/bytecode bytecode/src/main/java/nl/topicus/demo/bytecode/BytecodeDemo.java
java -cp build/bytecode nl.topicus.demo.bytecode.BytecodeDemo
javap -classpath build/bytecode -c -p nl.topicus.demo.bytecode.BytecodeDemo
```

Identify the field access, method call, arithmetic and branch
instructions. Instruction sequences can differ across compiler versions; focus
on the relationship between the source operations and the bytecode.

## 2. Load a plugin from a local JAR

Compile the host API and runner first, then compile the plugin against the host
API. Package only the plugin classes so the host interface is not duplicated:

```bash
mkdir -p build/plugin-host build/plugin-classes
javac -d build/plugin-host \
  plugin/src/host/java/nl/topicus/demo/plugin/Plugin.java \
  plugin/src/host/java/nl/topicus/demo/host/PluginDemo.java
javac -cp build/plugin-host -d build/plugin-classes \
  plugin/src/plugin/java/nl/topicus/demo/plugins/HelloPlugin.java
jar --create --file build/hello-plugin.jar -C build/plugin-classes .
jar tf build/hello-plugin.jar
java -cp build/plugin-host nl.topicus.demo.host.PluginDemo build/hello-plugin.jar
```

The runner takes an optional plugin binary class name; by default it loads
`nl.topicus.demo.plugins.HelloPlugin`. To try another name, pass it after the
JAR path. A missing JAR or class produces a visible error.

The plugin loader delegates to the host API's loader. Both host and plugin must
therefore use the same `Plugin` class identity. Closing a `URLClassLoader`
releases resources such as open JAR files; it does not immediately unload
classes already defined by that loader. Loading a JAR is not a security
sandbox, so use only a known local artifact in this demo.

On Windows, use `;` instead of `:` if you combine multiple classpath entries.
