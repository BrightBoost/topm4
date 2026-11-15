package nl.topicus.demo.host;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;

import nl.topicus.demo.plugin.Plugin;

public class PluginDemo {
    private static final String DEFAULT_PLUGIN_CLASS =
            "nl.topicus.demo.plugins.HelloPlugin";

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            throw new IllegalArgumentException(
                    "Usage: PluginDemo <plugin.jar> [plugin.binary.Name]");
        }

        Path jarPath = Path.of(args[0]).toAbsolutePath();
        String pluginClassName = args.length > 1 ? args[1] : DEFAULT_PLUGIN_CLASS;
        if (!java.nio.file.Files.isRegularFile(jarPath)) {
            throw new IllegalArgumentException("Plugin JAR does not exist: " + jarPath);
        }

        // Convert the local path to a properly escaped file URL for the loader.
        URL jarUrl = jarPath.toUri().toURL();

        // Parent delegation lets the plugin resolve the host's exact Plugin type.
        // The try-with-resources closes the JAR handle when the demo finishes.
        try (URLClassLoader pluginLoader =
                new URLClassLoader(new URL[] { jarUrl }, Plugin.class.getClassLoader())) {
            Class<?> loadedClass = Class.forName(pluginClassName, false, pluginLoader);

            // Validate assignability before constructing or invoking plugin code.
            Class<? extends Plugin> pluginType = loadedClass.asSubclass(Plugin.class);
            Plugin plugin = pluginType.getDeclaredConstructor().newInstance();

            System.out.println("Plugin: " + plugin.name());
            System.out.println("Implementation class: " + pluginType.getName());
            System.out.println("Implementation loader: " + pluginType.getClassLoader());
            System.out.println("Host API loader: " + Plugin.class.getClassLoader());
            System.out.println("Result: " + plugin.execute());
        }
    }
}
