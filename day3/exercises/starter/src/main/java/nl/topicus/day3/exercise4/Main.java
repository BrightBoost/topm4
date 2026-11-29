package nl.topicus.day3.exercise4;

import java.util.stream.Stream;

public class Main {
    public static void main(String[] args) {
        // TODO Part 1: Write down the trace before running this pipeline.
        var result = Stream.of(1, 2, 3, 4, 5)
                .peek(n -> System.out.println("source " + n))
                .filter(n -> {
                    System.out.println("filter " + n);
                    return n % 2 == 1;
                })
                .map(n -> {
                    System.out.println("map " + n);
                    return n * 10;
                })
                .limit(2)
                .toList();

        System.out.println("result " + result);

        Stream<Integer> unusedPipeline = Stream.of(1, 2, 3, 4, 5)
                .peek(n -> System.out.println("unused source " + n))
                .filter(n -> n % 2 == 1)
                .map(n -> n * 10)
                .limit(2);

        // TODO Part 2: Predict the output, then add a terminal operation
        // to a separate copy of the pipeline and compare.
    }
}
