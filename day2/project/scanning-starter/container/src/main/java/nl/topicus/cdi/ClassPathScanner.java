package nl.topicus.cdi;

import java.util.List;

public final class ClassPathScanner {

    private ClassPathScanner() {
    }

    public static List<Class<?>> findClasses(String packageName, ClassLoader loader) {
        throw new UnsupportedOperationException("TODO: discover classes in package " + packageName);
    }
}
