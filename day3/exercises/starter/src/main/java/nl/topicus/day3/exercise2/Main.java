package nl.topicus.day3.exercise2;

import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        SkuTest customSkuTest = sku -> sku != null && !sku.isBlank();
        SkuFormatter customSkuFormatter =
                sku -> sku.trim().toUpperCase(Locale.ROOT);
        System.out.println("Custom test: " + customSkuTest.test("B-20"));
        System.out.println("Custom format: " + customSkuFormatter.format(" b-20 "));

        // TODO Part 1: Replace the custom interfaces above with
        //              Predicate<String> and Function<String, String>.
        // TODO Part 1: Add a Consumer<String> that prints a message.
        // TODO Part 1: Add a Supplier<String> that provides a fallback SKU.
        // TODO Part 1: Add a BiFunction<Integer, Integer, Integer> that combines
        //              two stock counts.
        // TODO Part 1: Add a UnaryOperator<String> that transforms a SKU.
        // TODO Part 1: Compose SKU validation checks and try a primitive
        //              specialization for testing an int.
        // TODO Part 1: Compare andThen with compose using transformations whose
        //              order is observable.
        // TODO Part 1: Identify a case where a named domain interface is clearer.

        // TODO Part 2: Replace suitable lambdas with method references:
        //              static, unbound instance, bound instance, and constructor.
        // TODO Part 2: Compare a method reference with an equivalent lambda.
        // TODO Part 2: Keep a lambda where it makes the behavior clearer.

        // TODO Bonus: Consider whether a built-in interface or a named
        //             domain interface better represents a price rule.
    }

    private static String normalizeSku(String sku) {
        return sku.trim().toUpperCase(Locale.ROOT);
    }
}
