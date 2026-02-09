package com.brayan.minispring.scan;

import java.io.File;
import java.net.URL;
import java.util.HashSet;
import java.util.Set;

public final class ClassPathScanner {

    private ClassPathScanner(){}

    public static Set<Class<?>> scan(String basePackage) {
        Set<Class<?>> classes = new HashSet<>();

        String path = basePackage.replace('.', '/');
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

        URL resource = classLoader.getResource(path);
        if (resource == null) return classes;

        File directory = new File(resource.getFile());
        scanDirectory(basePackage, directory, classes);

        return classes;
    }

    private static void scanDirectory(String packageName, File directory, Set<Class<?>> classes) {
        for (File file : directory.listFiles()) {
            if (file.isDirectory()) {
                scanDirectory(
                        packageName + "." + file.getName(),
                        file,
                        classes
                );
            } else if (file.getName().endsWith(".class")) {
                String className =
                        packageName + "." + file.getName().replace(".class", "");

                try {
                    classes.add(Class.forName(className));
                } catch (ClassNotFoundException ignored) {
                }
            }
        }
    }
}