package nl.topicus.day4;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.UndeclaredThrowableException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import nl.topicus.day4.conversation.Checkout;
import nl.topicus.day4.conversation.SimulatedSession;
import nl.topicus.day4.decorator.DiscountPaymentService;
import nl.topicus.day4.decorator.PaymentService;
import nl.topicus.day4.decorator.StandardPaymentService;
import nl.topicus.day4.interceptor.LoggingInterceptor;
import nl.topicus.day4.interceptor.OrderService;
import nl.topicus.day4.proxy.GreetingService;
import nl.topicus.day4.proxy.ProxyDemo;
import nl.topicus.day4.proxy.RealGreetingService;
import org.jboss.weld.environment.se.Weld;
import org.jboss.weld.environment.se.WeldContainer;
import org.junit.jupiter.api.Test;

class DemosTest {
    @Test
    void jdkProxySkipsSelfCallsAndUnwrapsTargetExceptions() {
        GreetingService proxy = ProxyDemo.loggingProxy(new RealGreetingService());
        String output = captureOutput(() ->
                assertEquals("Hello, Ada / Hello, Ada", proxy.greetTwice("Ada")));
        assertTrue(output.contains("Before greetTwice"));
        assertFalse(output.contains("Before greet" + System.lineSeparator()));
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> proxy.greet(""));
        assertEquals("A name is required", error.getMessage());

        GreetingService rawProxy = ProxyDemo.loggingProxyWithoutUnwrapping(new RealGreetingService());
        UndeclaredThrowableException wrapped = assertThrows(UndeclaredThrowableException.class,
                () -> rawProxy.greet(""));
        InvocationTargetException invocationError =
                assertInstanceOf(InvocationTargetException.class, wrapped.getCause());
        IllegalArgumentException original =
                assertInstanceOf(IllegalArgumentException.class, invocationError.getCause());
        assertEquals("A name is required", original.getMessage());
    }

    @Test
    void cdiInterceptorAndDecoratorRunAroundTheirTargets() {
        Weld weld = new Weld().disableDiscovery().addBeanClasses(
                OrderService.class, LoggingInterceptor.class,
                StandardPaymentService.class, DiscountPaymentService.class);
        try (WeldContainer container = weld.initialize()) {
            String output = captureOutput(() -> assertEquals("Order: coffee",
                    container.select(OrderService.class).get().placeOrder("coffee")));
            assertTrue(output.contains("Interceptor before"));
            assertTrue(output.contains("Target places"));
            assertTrue(output.contains("Interceptor after"));
            assertTrue(output.indexOf("Interceptor before") < output.indexOf("Target places"));
            assertTrue(output.indexOf("Target places") < output.indexOf("Interceptor after"));
            assertEquals(new BigDecimal("90.0000"),
                    container.select(PaymentService.class).get().price(new BigDecimal("100.00")));
        }
    }

    @Test
    void conversationResumesOnlyWithIdAndIsDestroyedAfterEnd() {
        Weld weld = new Weld().disableDiscovery().addBeanClass(Checkout.class);
        try (WeldContainer container = weld.initialize();
             SimulatedSession session = new SimulatedSession(container)) {
            String[] original = session.request(null, checkout -> {
                checkout.addItem("coffee");
                return new String[]{checkout.begin(), checkout.instanceId()};
            });
            session.request(original[0], checkout -> {
                assertEquals(original[1], checkout.instanceId());
                assertEquals("coffee", checkout.item());
                return null;
            });
            session.request(null, checkout -> {
                assertNotEquals(original[1], checkout.instanceId());
                assertNull(checkout.item());
                return null;
            });
            String output = captureOutput(() -> session.request(original[0], checkout -> {
                checkout.end();
                return null;
            }));
            assertTrue(output.contains("Checkout destroyed: " + original[1]));
        }
    }

    @Test
    void closingSessionDestroysUnfinishedConversation() {
        Weld weld = new Weld().disableDiscovery().addBeanClass(Checkout.class);
        try (WeldContainer container = weld.initialize()) {
            SimulatedSession session = new SimulatedSession(container);
            String instanceId = session.request(null, checkout -> {
                checkout.begin();
                return checkout.instanceId();
            });
            String output = captureOutput(session::close);
            assertTrue(output.contains("Checkout destroyed: " + instanceId));
        }
    }

    private static String captureOutput(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream captured = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(captured);
            action.run();
        } finally {
            System.setOut(original);
        }
        return bytes.toString(StandardCharsets.UTF_8);
    }
}
