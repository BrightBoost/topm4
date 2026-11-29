package nl.topicus.day3.exercise3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        var orders = List.of(
                new OrderLine("BOOKS", "B-20", 2, 1_500),
                new OrderLine("TOOLS", "T-10", 1, 4_200),
                new OrderLine("BOOKS", "B-10", 4, 800),
                new OrderLine("TOOLS", "T-10", 3, 4_200),
                new OrderLine("GARDEN", "G-30", 1, 2_300)
        );

        Map<String, List<String>> loopReport = new TreeMap<>();
        for (OrderLine order : orders) {
            if (order.quantity() >= 2) {
                if (order.totalCents() >= 3_000) {
                    loopReport.computeIfAbsent(order.department(), ignored -> new ArrayList<>())
                            .add(order.sku());
                }
            }
        }

        Map<String, List<String>> streamReport = new TreeMap<>();
        // TODO Part 1: Replace the nested loop with a stream pipeline
        // that produces the same department-to-SKU mapping.

        System.out.println("Loop report: " + loopReport);
        System.out.println("Stream report: " + streamReport);

        Map<String, Integer> totalsByDepartment = new HashMap<>();
        // TODO Part 2: Group by department and sum totalCents().

        List<OrderLine> sortedForDisplay = new ArrayList<>(orders);
        // TODO Part 2: Sort by department, then SKU, using a Comparator.

        System.out.println("Totals: " + totalsByDepartment);
        System.out.println("Sorted: " + sortedForDisplay);

        String joinedDepartments = "";
        // TODO Bonus: Join distinct department names with commas.
        System.out.println("Departments: " + joinedDepartments);
    }

    record OrderLine(String department, String sku, int quantity, int unitPriceCents) {
        int totalCents() {
            return quantity * unitPriceCents;
        }
    }
}
