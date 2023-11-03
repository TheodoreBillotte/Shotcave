package fr.theobosse.shotcave.api.manager;

import fr.theobosse.shotcave.api.generation.generator.Generator;

import java.util.HashMap;

public class GeneratorManager {

    private static final HashMap<String, Class<? extends Generator>> generators = new HashMap<>();

    public static HashMap<String, Class<? extends Generator>> getGenerators() {
        return generators;
    }

    public static void addGenerator(String name, Class<? extends Generator> generator) {
        generators.put(name, generator);
    }

    public static Class<? extends Generator> getGenerator(String name) {
        return generators.get(name);
    }
}
