import java.util.stream.Stream;

public class PeekDemo {
    public static void main(String[] args) {
        System.out.println("With a terminal operation:");
        Stream.of("alpha", "beta", "gamma", "delta", "epsilon").parallel()
                .peek(value -> System.out.println("source:   " + value))
                .filter(value -> value.length() > 4)
                .peek(value -> System.out.println("filtered: " + value))
                .map(String::toUpperCase)
                .forEach(value -> System.out.println("result:   " + value));

        System.out.println("\nWithout a terminal operation:");
        Stream<String> unusedPipeline = Stream.of("alpha", "beta", "gamma", "delta", "epsilon")
                .peek(value -> System.out.println("source:   " + value))
                .filter(value -> value.length() > 4)
                .peek(value -> System.out.println("filtered: " + value))
                .map(String::toUpperCase);
    }
}
