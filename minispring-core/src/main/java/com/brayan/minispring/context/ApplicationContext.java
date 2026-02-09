package com.brayan.minispring.context;

import com.brayan.minispring.annotations.Component;
import com.brayan.minispring.annotations.Controller;
import com.brayan.minispring.annotations.Repository;
import com.brayan.minispring.annotations.Service;
import com.brayan.minispring.scan.ClassPathScanner;

import java.lang.reflect.Constructor;
import java.util.*;

public class ApplicationContext {

    private final Map<Class<?>, Object> beans = new HashMap<>();
    private final Set<Class<?>> componentClasses = new HashSet<>();

    public ApplicationContext(String basePackage) {
        scan(basePackage);
        initializeBeans();
    }

    private boolean isComponent(Class<?> clazz) {
        return clazz.isAnnotationPresent(Component.class)
                || clazz.isAnnotationPresent(Service.class)
                || clazz.isAnnotationPresent(Repository.class)
                || clazz.isAnnotationPresent(Controller.class);
    }

    private void scan(String basePackage) {
        Set<Class<?>> classes = ClassPathScanner.scan(basePackage);

        for (Class<?> clazz : classes) {
            if (isComponent(clazz)) {
                System.out.println("Encontrada: " + clazz.getName());
                componentClasses.add(clazz);
            }
        }
    }

    private void initializeBeans() {
        for (Class<?> clazz : componentClasses) {
            createBean(clazz);
        }
    }

    public <T> T getBean(Class<T> clazz) {
        return clazz.cast(beans.get(clazz));
    }

    private Object createBean(Class<?> clazz) {
        if (beans.containsKey(clazz)) {
            return beans.get(clazz);
        }

        try {
            Constructor<?> constructor = clazz.getDeclaredConstructors()[0];
            Class<?>[] paramTypes = constructor.getParameterTypes();

            Object[] dependencies = new Object[paramTypes.length];

            for (int i = 0; i < paramTypes.length; i++) {
                dependencies[i] = createBean(paramTypes[i]); // recursivo
            }

            Object instance = constructor.newInstance(dependencies);
            beans.put(clazz, instance); // recién aquí se guarda

            return instance;

        } catch (Exception e) {
            throw new RuntimeException("Error creando bean " + clazz.getName(), e);
        }
    }

    private Constructor<?> chooseConstructor(Class<?> clazz) {
        Constructor<?>[] constructors = clazz.getConstructors();

        if (constructors.length == 1) {
            return constructors[0];
        }

        //Se elige el constructor que tenga más parametros
        return Arrays.stream(constructors)
                .max(Comparator.comparingInt(Constructor::getParameterCount))
                .orElseThrow(() ->
                        new RuntimeException("No se encontró constructor válido para " + clazz)
                );
    }
}