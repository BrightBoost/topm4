package nl.topicus.day4.exercise2;

public class Main {

    static void changePrimitive(int x) {
        x = 99;
    }

    static void changeObject(StringBuilder sb) {
        sb.append(" world");
    }

    static void replaceObject(StringBuilder sb) {
        sb = new StringBuilder("other");
    }

    static void swap(StringBuilder a, StringBuilder b) {
        // TODO Part 2: Try to make the caller's variables point to each other's object.
    }

    public static void main(String[] args) {
        // TODO Part 1: Write down your prediction before running this.
        int number = 1;
        StringBuilder text = new StringBuilder("hello");

        changePrimitive(number);
        changeObject(text);
        replaceObject(text);

        System.out.println(number + " " + text);

        // TODO Part 2: Run this after you have worked on swap.
        StringBuilder first = new StringBuilder("first");
        StringBuilder second = new StringBuilder("second");

        swap(first, second);

        System.out.println(first + " " + second);
    }
}
