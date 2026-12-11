package nl.topicus.day4.exercise1;

/**
 * Base class that prints every lifecycle event together with a unique
 * instance id, so you can tell instances of the same bean apart.
 */
public abstract class TracedBean {

    private static int nextId = 1;

    private final int id = nextId++;

    protected TracedBean() {
        log("constructor");
    }

    protected void log(String event) {
        String bean = getClass().getEnclosingClass().getSimpleName();
        System.out.println("    " + bean + "#" + id + " " + event);
    }
}
