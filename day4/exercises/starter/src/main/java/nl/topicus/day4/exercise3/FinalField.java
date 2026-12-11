package nl.topicus.day4.exercise3;

import java.util.ArrayList;
import java.util.List;

public class FinalField {

    static class Holder {
        private final List<String> permissions = new ArrayList<>(List.of("READ"));

        List<String> permissions() {
            return permissions;
        }
    }

    public static void main(String[] args) {
        Holder holder = new Holder();

        // TODO Part 4: Predict whether each statement compiles and what it prints.
        holder.permissions().add("ADMIN");
        System.out.println(holder.permissions());

        // holder.permissions = new ArrayList<>();

        // TODO Part 4: Change Holder so the list cannot be modified from outside.
    }
}
