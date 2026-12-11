package nl.topicus.day4.exercise1;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A tiny simulation of how a CDI container handles scopes and lifecycle
 * callbacks. It exists so you can observe the behavior; the exercise asks you
 * to predict that behavior first. Try not to read this class before you have
 * written down your prediction.
 */
public final class ScopeSimulator {

    public static class ContextNotActiveException extends RuntimeException {
        public ContextNotActiveException(String message) {
            super(message);
        }
    }

    private final Map<Class<?>, Class<?>> implementations = new HashMap<>();
    private final Map<Class<?>, Object> applicationContext = new LinkedHashMap<>();
    private final Map<Object, List<Object>> dependents = new IdentityHashMap<>();
    private Map<Class<?>, Object> requestContext;

    public <T> void register(Class<T> type, Class<? extends T> implementation) {
        implementations.put(type, implementation);
    }

    /** Returns a client proxy for an application-scoped or request-scoped bean. */
    public <T> T reference(Class<T> type) {
        Class<?> implementation = implementations.get(type);
        if (implementation.isAnnotationPresent(Dependent.class)) {
            throw new IllegalArgumentException(
                    type.getSimpleName() + " is @Dependent: it is only injected into other beans");
        }
        return proxyFor(type, implementation);
    }

    public void startup() {
        System.out.println("== startup");
    }

    public void beginRequest(String name) {
        System.out.println("== begin " + name);
        requestContext = new LinkedHashMap<>();
    }

    public void endRequest() {
        System.out.println("== end request");
        destroyAll(requestContext);
        requestContext = null;
    }

    public void shutdown() {
        System.out.println("== shutdown");
        destroyAll(applicationContext);
    }

    private <T> T proxyFor(Class<T> type, Class<?> implementation) {
        Object proxy = Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type},
                (p, method, args) -> invoke(type, implementation, method, args));
        return type.cast(proxy);
    }

    private Object invoke(Class<?> type, Class<?> implementation, Method method, Object[] args)
            throws Throwable {
        Map<Class<?>, Object> context;
        if (implementation.isAnnotationPresent(ApplicationScoped.class)) {
            context = applicationContext;
        } else {
            if (requestContext == null) {
                throw new ContextNotActiveException(
                        "No active request context for " + type.getSimpleName());
            }
            context = requestContext;
        }
        Object instance = context.get(type);
        if (instance == null) {
            instance = create(implementation);
            context.put(type, instance);
        }
        try {
            return method.invoke(instance, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    private Object create(Class<?> implementation) {
        try {
            Object instance = implementation.getDeclaredConstructor().newInstance();
            for (Field field : implementation.getDeclaredFields()) {
                if (field.isAnnotationPresent(Inject.class)) {
                    field.setAccessible(true);
                    field.set(instance, inject(field.getType(), instance));
                }
            }
            callLifecycle(instance, PostConstruct.class);
            return instance;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot create " + implementation.getName(), e);
        }
    }

    private Object inject(Class<?> type, Object owner) {
        Class<?> implementation = implementations.get(type);
        if (implementation.isAnnotationPresent(Dependent.class)) {
            Object dependent = create(implementation);
            dependents.computeIfAbsent(owner, key -> new ArrayList<>()).add(dependent);
            return dependent;
        }
        return proxyFor(type, implementation);
    }

    private void destroyAll(Map<Class<?>, Object> context) {
        for (Object instance : context.values()) {
            destroy(instance);
        }
        context.clear();
    }

    private void destroy(Object instance) {
        callLifecycle(instance, PreDestroy.class);
        for (Object dependent : dependents.getOrDefault(instance, List.of())) {
            destroy(dependent);
        }
        dependents.remove(instance);
    }

    private void callLifecycle(Object instance, Class<? extends java.lang.annotation.Annotation> annotation) {
        for (Method method : instance.getClass().getDeclaredMethods()) {
            if (method.isAnnotationPresent(annotation)) {
                try {
                    method.setAccessible(true);
                    method.invoke(instance);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException("Lifecycle callback failed", e);
                }
            }
        }
    }
}
