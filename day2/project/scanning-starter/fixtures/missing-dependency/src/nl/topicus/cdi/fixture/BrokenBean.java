package nl.topicus.cdi.fixture;

import nl.topicus.cdi.ApplicationScoped;

@ApplicationScoped
public class BrokenBean {
    private final MissingDependency dependency;

    public BrokenBean(MissingDependency dependency) {
        this.dependency = dependency;
    }
}
