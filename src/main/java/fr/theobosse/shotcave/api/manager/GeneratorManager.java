package fr.theobosse.shotcave.api.manager;

import fr.theobosse.shotcave.api.generation.generator.IGenerator;

import java.util.HashMap;

public class GeneratorManager {

    private static final HashMap<String, Class<? extends IGenerator>> generators = new HashMap<>();

    public static HashMap<String, Class<? extends IGenerator>> getGenerators() {
        return generators;
    }

    public static void addGenerator(String name, Class<? extends IGenerator> generator) {
        generators.put(name, generator);
    }

    public static Class<? extends IGenerator> getGenerator(String name) {
        return generators.get(name);
    }
}
