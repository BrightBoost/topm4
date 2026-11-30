import java.util.Optional;

public class OptionalDemo {
    public static void main(String[] args) {
        System.out.println("orElse with a present value:");
        String eagerResult = Optional.of("present").orElse(createDefault());
        System.out.println("result: " + eagerResult);

        System.out.println("\norElseGet with a present value:");
        String lazyResult = Optional.of("present").orElseGet(OptionalDemo::createDefault);
        System.out.println("result: " + lazyResult);

        System.out.println("\norElseGet with an empty Optional:");
        String emptyResult = Optional.<String>empty().orElseGet(OptionalDemo::createDefault);
        System.out.println("result: " + emptyResult);
    }

    private static String createDefault() {
        System.out.println("createDefault() called");
        return "fallback";
    }
}
