package nl.topicus.loading;

public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("lookup")) {
            lookup(args.length > 1 ? args[1] : "nl.topicus.loading.MissingType");
            return;
        }

        System.out.println(new Helper().message());
    }

    private static void lookup(String binaryName) {
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        try {
            Class<?> type = Class.forName(binaryName, false, loader);
            System.out.println("Loaded " + type.getName() + " with " + type.getClassLoader());
        } catch (ClassNotFoundException exception) {
            System.err.println("Could not load " + binaryName + " with " + loader);
            System.err.println(exception);
        }
    }
}
