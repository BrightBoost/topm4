package nl.topicus.cdi;

import nl.topicus.cdi.example.GreetingService;
import nl.topicus.cdi.example.InternalHelper;
import nl.topicus.cdi.example.InvalidConstructors;
import nl.topicus.cdi.example.MessageSource;
import nl.topicus.cdi.outside.OutsideBean;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BeanContainerTest {

    @Test
    void scanningRegistersOnlyApplicationScopedBeans() {
        try (BeanContainer container = new BeanContainer()) {
            List<Class<?>> discovered = container.scanPackage("nl.topicus.cdi.example");

            assertTrue(discovered.contains(GreetingService.class));
            assertTrue(discovered.contains(MessageSource.class));
            assertFalse(discovered.contains(InternalHelper.class));
            assertFalse(discovered.contains(OutsideBean.class));
            assertEquals("Welcome, Ada!", container.getBean(GreetingService.class).greet("Ada"));
        }
    }

    @Test
    void missingBeanDependencyIsReported() {
        try (BeanContainer container = new BeanContainer()) {
            container.scanPackage("nl.topicus.cdi.example");

            ContainerException exception = org.junit.jupiter.api.Assertions.assertThrows(
                    ContainerException.class,
                    () -> container.getBean(nl.topicus.cdi.example.UnavailableService.class));
            assertTrue(exception.getMessage().contains("UnregisteredDependency"));
        }
    }

    @Test
    void unusableBeanConstructorIsNotReportedAsSuccessfulCreation() {
        try (BeanContainer container = new BeanContainer()) {
            container.scanPackage("nl.topicus.cdi.example");

            ContainerException exception = org.junit.jupiter.api.Assertions.assertThrows(
                    ContainerException.class,
                    () -> container.getBean(InvalidConstructors.class));
            assertTrue(exception.getMessage().contains("InvalidConstructors"));
        }
    }
}
