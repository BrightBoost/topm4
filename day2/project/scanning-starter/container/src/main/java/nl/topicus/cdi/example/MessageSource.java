package nl.topicus.cdi.example;

import nl.topicus.cdi.ApplicationScoped;

@ApplicationScoped
public class MessageSource {

    public String greeting() {
        return "Welcome";
    }
}
