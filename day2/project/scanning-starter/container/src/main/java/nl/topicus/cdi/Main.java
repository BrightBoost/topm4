package nl.topicus.cdi;

import nl.topicus.cdi.example.GreetingService;

import java.nio.file.Path;

public class Main {

    public static void main(String[] args) {
        try (BeanContainer container = new BeanContainer()) {
            container.scanPackage("nl.topicus.cdi.example");
            System.out.println(container.getBean(GreetingService.class).greet("Ada"));

            if (args.length > 0) {
                for (Plugin plugin : container.loadPluginJar(Path.of(args[0]))) {
                    System.out.println(plugin.name() + ": " + plugin.execute());
                }
            }
        }
    }
}
