package nl.topicus.cdi.example;

import nl.topicus.cdi.ApplicationScoped;

@ApplicationScoped
public class UnavailableService {
    private final UnregisteredDependency dependency;

    public UnavailableService(UnregisteredDependency dependency) {
        this.dependency = dependency;
    }

    public UnregisteredDependency dependency() {
        return dependency;
    }
}
