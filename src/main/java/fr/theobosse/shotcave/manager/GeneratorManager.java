package fr.theobosse.shotcave.manager;

import fr.theobosse.shotcave.api.generation.generator.Generator;
import fr.theobosse.shotcave.api.manager.IGeneratorManager;

import java.util.HashMap;

public class GeneratorManager implements IGeneratorManager {

    private static final HashMap<String, Class<? extends Generator>> generators = new HashMap<>();

    public static HashMap<String, Class<? extends Generator>> getGeneratorsStatic() {
        return generators;
    }

    public static void addGeneratorStatic(String name, Class<? extends Generator> generator) {
        generators.put(name, generator);
    }

    public static Class<? extends Generator> getGeneratorStatic(String name) {
        return generators.get(name);
    }

    @Override
    public Class<? extends Generator> getGenerator(String name) {
        return getGeneratorStatic(name);
    }

    @Override
    public HashMap<String, Class<? extends Generator>> getGenerators() {
        return getGeneratorsStatic();
    }

    @Override
    public void addGenerator(String name, Class<? extends Generator> generator) {
        addGeneratorStatic(name, generator);
    }
}
