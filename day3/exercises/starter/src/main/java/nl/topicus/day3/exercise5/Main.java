package nl.topicus.day3.exercise5;

import java.util.List;
import java.util.Optional;

public class Main {
    public static void main(String[] args) {
        var customers = List.of(
                new Customer("C-101", "Delft"),
                new Customer("C-202", "Utrecht")
        );

        Optional<Customer> found = findCustomerById(customers, "C-101");
        Optional<Customer> missing = findCustomerById(customers, "C-999");

        String foundCity = found.map(Customer::city).orElse("Unknown");
        String missingCity = missing.map(Customer::city).orElse("Unknown");
        System.out.println("Found city: " + foundCity);
        System.out.println("Missing city: " + missingCity);

        // TODO Part 1: Try filter and orElseThrow for a required customer.
        // TODO Part 2: Explain why get() can fail for an empty Optional.
        // Uncomment this to observe the failure, then comment it out again.
        // System.out.println("Unchecked get: " + getWithoutCheck(missing));

        // TODO Part 2: Explain why check-then-get is less direct than one Optional
        // operation, then refactor the caller.
        System.out.println("Check-then-get (found): " + checkThenGet(found));
        System.out.println("Check-then-get (missing): " + checkThenGet(missing));

        // TODO Part 2: Explain why Optional parameters make the API less clear.
        // Replace the parameter with a clearer API and update these callers to
        // handle absence at the lookup boundary.
        System.out.println("Optional parameter (found): "
                + optionalParameter(found.map(Customer::city)));
        System.out.println("Optional parameter (missing): "
                + optionalParameter(missing.map(Customer::city)));

        // TODO Part 2: Explain the nested Optional risk, then flatten or remove it.
        System.out.println("Nested Optional: " + nestedOptional(found));

        // TODO Part 2: Explain why Optional is usually not a field type and
        // replace it with a suitable domain representation.
        System.out.println("Optional field: " + new OptionalFieldExample().city);

        // TODO Bonus: Compare eager and lazy fallback evaluation.
    }

    private static Optional<Customer> findCustomerById(List<Customer> customers, String id) {
        // TODO Part 1: Search the customers and return the matching customer, if present.
        return Optional.empty();
    }

    private static String getWithoutCheck(Optional<Customer> customer) {
        return customer.get().city();
    }

    private static String checkThenGet(Optional<Customer> customer) {
        if (customer.isPresent()) {
            return customer.get().city();
        }
        return "Unknown";
    }

    private static String optionalParameter(Optional<String> city) {
        return city.orElse("Unknown");
    }

    private static Optional<Optional<String>> nestedOptional(Optional<Customer> customer) {
        return customer.map(value -> Optional.ofNullable(value.city()));
    }

    private record Customer(String id, String city) {
    }

    private static class OptionalFieldExample {
        private final Optional<String> city = Optional.empty();
    }
}
