package nl.topicus.day3.exercise1;

public class Main {
    public static void main(String[] args) {
        PriceRule fixedReduction = new PriceRule() {
           // @Override
            public int apply(int priceCents) {
                return priceCents - 500;
            }
        };

        PriceRule percentageReduction = new PriceRule() {
         //   @Override
            public int apply(int priceCents) {
                return priceCents * 90 / 100;
            }
        };

        System.out.println("Fixed: " + fixedReduction.apply(5_000));
        System.out.println("Percentage: " + percentageReduction.apply(5_000));

        // TODO Part 1: Rewrite both anonymous implementations as lambdas.
        // Keep both forms temporarily so you can compare their results.

        int threshold = 10_000;

        // TODO Part 2: Uncomment this line and compile to observe the error.
        // threshold = 12_000;
    }
}
