package nl.topicus.day4.exercise3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ListViews {

    public static void main(String[] args) {
        List<String> source = new ArrayList<>(List.of("READ"));

        List<String> view = Collections.unmodifiableList(source);
        List<String> copy = List.copyOf(source);

        // TODO Part 3: Predict what view and copy contain after this line.
        source.add("ADMIN");

        System.out.println("view: " + view);
        System.out.println("copy: " + copy);

        // TODO Part 3: Try to add an element to view and to copy. What happens?

        // TODO Part 3: Put a null element in a list, then wrap it with both
        // approaches. Which one accepts it?
    }
}
