import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Demo {
    public static void main(String[] args) {
        Comparator<String> anonymousComparator = new Comparator<>() {
            @Override
            public int compare(String first, String second) {
                return Integer.compare(first.length(), second.length());
            }
        };


        Comparator<String> lambdaComparator =
                (first, second) -> Integer.compare(first.length(), second.length());

        List<String> names = List.of("Charlie", "Ada", "Grace", "Linus");

        List<String> anonymousSorted = new ArrayList<>(names);
        anonymousSorted.sort(anonymousComparator);

        List<String> lambdaSorted = new ArrayList<>(names);
        lambdaSorted.sort(lambdaComparator);

        System.out.println("Anonymous class: " + anonymousSorted);
        System.out.println("Lambda:          " + lambdaSorted);
    }
}
