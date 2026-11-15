package nl.topicus.cdi.example;

import nl.topicus.cdi.ApplicationScoped;

@ApplicationScoped
public class InvalidConstructors {

    public InvalidConstructors() {
    }

    public InvalidConstructors(String ignored) {
    }
}
