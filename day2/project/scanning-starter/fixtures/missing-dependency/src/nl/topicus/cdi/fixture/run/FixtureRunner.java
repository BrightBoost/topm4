package nl.topicus.cdi.fixture.run;

import nl.topicus.cdi.BeanContainer;

public class FixtureRunner {

    public static void main(String[] args) throws ClassNotFoundException {
        try (BeanContainer container = new BeanContainer()) {
            container.scanPackage("nl.topicus.cdi.fixture");
            Class<?> beanType = Class.forName("nl.topicus.cdi.fixture.BrokenBean", false,
                    Thread.currentThread().getContextClassLoader());
            container.getBean(beanType);
        }
    }
}
