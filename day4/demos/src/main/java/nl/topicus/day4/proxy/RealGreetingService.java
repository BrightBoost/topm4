package nl.topicus.day4.proxy;

public class RealGreetingService implements GreetingService {
    @Override
    public String greet(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A name is required");
        }
        return "Hello, " + name;
    }

    @Override
    public String greetTwice(String name) {
        // These calls are on the target's this, not on the JDK proxy.
        return greet(name) + " / " + greet(name);
    }
}
