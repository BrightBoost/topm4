package nl.topicus.day4.proxy;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.lang.reflect.UndeclaredThrowableException;

public class ProxyDemo {
    public static GreetingService loggingProxyWithoutUnwrapping(GreetingService target) {
        return (GreetingService) Proxy.newProxyInstance(
                GreetingService.class.getClassLoader(),
                new Class<?>[]{GreetingService.class},
                (proxy, method, args) -> {
                    System.out.println("Before " + method.getName());
                    Object result = method.invoke(target, args);
                    System.out.println("After " + method.getName() + ": " + result);
                    return result;
                });
    }

    public static GreetingService loggingProxy(GreetingService target) {
        // JDK dynamic proxies implement interfaces; they cannot subclass the target.
        return (GreetingService) Proxy.newProxyInstance(
                GreetingService.class.getClassLoader(),
                new Class<?>[]{GreetingService.class},
                (proxy, method, args) -> {
                    System.out.println("Before " + method.getName());
                    try {
                        Object result = method.invoke(target, args);
                        System.out.println("After " + method.getName() + ": " + result);
                        return result;
                    } catch (InvocationTargetException e) {
                        // Reflection wraps the target's exception; callers need the original.
                        throw e.getCause();
                    }
                });
    }

    public static void main(String[] args) {
        GreetingService target = new RealGreetingService();
        GreetingService proxy = loggingProxy(target);

        System.out.println("== Step 1: direct call proxy.greet(\"Ada\")");
        proxy.greet("Ada");

        System.out.println("== Step 2: proxy.greetTwice(\"Ada\") - how many log lines do you expect?");
        proxy.greetTwice("Ada");

        System.out.println("== Step 3a: exception without unwrapping InvocationTargetException");
        GreetingService rawProxy = loggingProxyWithoutUnwrapping(target);
        try {
            rawProxy.greet("");
        } catch (UndeclaredThrowableException e) {
            System.out.println("Caller sees " + e);
            System.out.println("  wrapping " + e.getCause());
            System.out.println("  caused by " + e.getCause().getCause());
        }

        System.out.println("== Step 3b: exception unwrapped with getCause() in the handler");
        try {
            proxy.greet("");
        } catch (IllegalArgumentException e) {
            System.out.println("Caller sees " + e);
        }

        // Discussion: what would you need to change to get a log line for the inner calls?
        // Suggestions: hand the proxy to the target, or move the inner call to another bean.
        System.out.println("== Discussion: what would you need to change to log the inner greet() calls?");
    }
}
