package nl.topicus.day4.exercise2;

import java.util.Arrays;

public class ArraysAndStrings {

    static void fill(int[] values) {
        values[0] = 42;
    }

    static void shrink(int[] values) {
        values = new int[0];
    }

    static String shout(String text) {
        text = text.toUpperCase();
        return text;
    }

    public static void main(String[] args) {
        // TODO Bonus: Predict both lines before running this.
        int[] numbers = {1, 2, 3};
        String word = "hello";

        fill(numbers);
        shrink(numbers);
        shout(word);

        System.out.println(Arrays.toString(numbers));
        System.out.println(word);
    }
}
