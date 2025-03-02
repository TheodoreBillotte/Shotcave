package fr.ninesliced.shotcave.manager;

import fr.ninesliced.shotcave.api.generation.generator.Generator;
import fr.ninesliced.shotcave.api.manager.IGeneratorManager;

import java.util.HashMap;

public class GeneratorManager implements IGeneratorManager {
    private static GeneratorManager instance;

    public static GeneratorManager getInstance() {
        if (instance == null)
            instance = new GeneratorManager();
        return instance;
    }

    private final HashMap<String, Class<? extends Generator>> generators = new HashMap<>();

    public HashMap<String, Class<? extends Generator>> getGenerators() {
        return generators;
    }

    public void addGenerator(String name, Class<? extends Generator> generator) {
        generators.put(name, generator);
    }

    public Class<? extends Generator> getGenerator(String name) {
        return generators.get(name);
    }
}
