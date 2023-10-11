package fr.theobosse.shotcave.generation.generators;

import fr.theobosse.shotcave.api.generation.Generator;

import java.util.HashMap;

public class Generators {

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
