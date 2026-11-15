package nl.topicus.demo.plugins;

import nl.topicus.demo.plugin.Plugin;

public class HelloPlugin implements Plugin {
    // This class is compiled against the host API, but the API is not copied into the JAR.
    @Override
    public String name() {
        return "hello-plugin";
    }

    @Override
    public String execute() {
        return "Hello from a class loaded out of a separate JAR.";
    }
}
