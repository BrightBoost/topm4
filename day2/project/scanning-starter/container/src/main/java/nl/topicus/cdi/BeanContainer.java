package nl.topicus.cdi;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BeanContainer implements AutoCloseable {
    private final Map<Class<?>, Class<?>> beanTypes = new LinkedHashMap<>();
    private final Map<Class<?>, Object> instances = new LinkedHashMap<>();
    private final List<URLClassLoader> pluginLoaders = new ArrayList<>();

    public List<Class<?>> scanPackage(String basePackage) {
        throw new UnsupportedOperationException("TODO: scan package " + basePackage);
    }

    public List<Plugin> loadPluginJar(Path jarPath) {
        throw new UnsupportedOperationException("TODO: load plugin JAR " + jarPath);
    }

    public <T> T getBean(Class<T> requestedType) {
        Class<?> beanType = findBeanType(requestedType);
        return requestedType.cast(createOrGet(beanType, new LinkedHashSet<>()));
    }

    public <T> List<T> getBeans(Class<T> requestedType) {
        List<T> beans = new ArrayList<>();
        for (Class<?> beanType : beanTypes.keySet()) {
            if (requestedType.isAssignableFrom(beanType)) {
                beans.add(requestedType.cast(createOrGet(beanType, new LinkedHashSet<>())));
            }
        }
        return List.copyOf(beans);
    }

    private Class<?> findBeanType(Class<?> requestedType) {
        if (beanTypes.containsKey(requestedType)) {
            return beanTypes.get(requestedType);
        }

        List<Class<?>> matches = beanTypes.keySet().stream()
                .filter(requestedType::isAssignableFrom)
                .toList();
        if (matches.size() != 1) {
            throw new ContainerException("Expected one bean for " + requestedType.getName()
                    + " but found " + matches.size());
        }
        return beanTypes.get(matches.getFirst());
    }

    private Object createOrGet(Class<?> beanType, Set<Class<?>> creationPath) {
        Object existing = instances.get(beanType);
        if (existing != null) {
            return existing;
        }
        if (!creationPath.add(beanType)) {
            throw new ContainerException("Circular dependency: " + creationPath + " -> " + beanType.getName());
        }

        try {
            var constructors = beanType.getDeclaredConstructors();
            if (constructors.length != 1) {
                throw new ContainerException("Expected exactly one constructor for " + beanType.getName());
            }

            var constructor = constructors[0];
            Object[] arguments = new Object[constructor.getParameterCount()];
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            for (int index = 0; index < parameterTypes.length; index++) {
                Class<?> dependency = findBeanType(parameterTypes[index]);
                arguments[index] = createOrGet(dependency, creationPath);
            }

            if (!constructor.canAccess(null)) {
                throw new ContainerException("Constructor is not accessible: " + constructor);
            }
            Object instance = constructor.newInstance(arguments);
            instances.put(beanType, instance);
            return instance;
        } catch (ContainerException exception) {
            throw exception;
        } catch (ReflectiveOperationException | LinkageError exception) {
            throw new ContainerException("Could not create bean " + beanType.getName(), exception);
        } finally {
            creationPath.remove(beanType);
        }
    }

    @Override
    public void close() {
        IOException failure = null;
        for (URLClassLoader loader : pluginLoaders) {
            try {
                loader.close();
            } catch (IOException exception) {
                if (failure == null) {
                    failure = exception;
                } else {
                    failure.addSuppressed(exception);
                }
            }
        }
        pluginLoaders.clear();
        if (failure != null) {
            throw new ContainerException("Could not close plugin class loaders", failure);
        }
    }
}
