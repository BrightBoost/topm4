package nl.topicus.cdi.example;

import nl.topicus.cdi.ApplicationScoped;

@ApplicationScoped
public class GreetingService {
    private final MessageSource messageSource;

    public GreetingService(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String greet(String name) {
        return messageSource.greeting() + ", " + name + "!";
    }
}
