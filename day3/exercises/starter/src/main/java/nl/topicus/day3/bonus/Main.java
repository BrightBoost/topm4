package nl.topicus.day3.bonus;

public class Main {
    public static void main(String[] args) {
        BeanMetadata first = new BeanMetadata(String.class, "singleton");
        BeanMetadata equivalent = new BeanMetadata(String.class, "singleton");

        System.out.println("Equal metadata: " + first.equals(equivalent));
        System.out.println("Metadata: " + first);

        BeanDefinition singleton = new SingletonDefinition(first);
        BeanDefinition prototype = new PrototypeDefinition(first, 4);
        System.out.println(describe(singleton));
        System.out.println(describe(prototype));

        // TODO Part 1: Try invalid BeanMetadata values after adding validation.
        // TODO Part 2: Add a third permitted subtype and update the switch
        // only after observing the compiler's exhaustiveness error.
    }

    private static String describe(BeanDefinition definition) {
        return switch (definition) {
            case SingletonDefinition singleton ->
                    "Singleton for " + singleton.metadata().beanClass().getName();
            case PrototypeDefinition prototype ->
                    "Prototype for " + prototype.metadata().beanClass().getName()
                            + ", max instances: " + prototype.maxInstances();
        };
    }
}

record BeanMetadata(Class<?> beanClass, String scope) {
    BeanMetadata {
        // TODO Part 1: Reject a null class and a null or blank scope.
    }
}

sealed interface BeanDefinition permits SingletonDefinition, PrototypeDefinition {
}

record SingletonDefinition(BeanMetadata metadata) implements BeanDefinition {
}

record PrototypeDefinition(BeanMetadata metadata, int maxInstances) implements BeanDefinition {
}
