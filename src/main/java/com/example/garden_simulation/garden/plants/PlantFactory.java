package com.example.garden_simulation.garden.plants;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;

/// Handles plant creation from plant names and
/// keeps a registry of all plants already created
public final class PlantFactory {

    private static final Logger logger = LogManager.getLogger(PlantFactory.class);
    private static final Map<String, Map<String, BiFunction<Integer, Integer, Plant>>> plantRegistry = new HashMap<>();
    private static final String[] PLANT_PACKAGES = {
            "com.example.garden_simulation.garden.plants.flowers",
            "com.example.garden_simulation.garden.plants.trees",
            "com.example.garden_simulation.garden.plants.bushes",
            "com.example.garden_simulation.garden.plants.grass",
            "com.example.garden_simulation.garden.plants.succulents"
    };

    private PlantFactory() {
        // utility class, no instances
    }

    /// Registers a plant to the internal registry map
    public static void register(String type, String subtypeName, BiFunction<Integer, Integer, Plant> creator) {
        plantRegistry
                .computeIfAbsent(type, t -> new HashMap<>())
                .put(subtypeName, creator);

    }

    /// Gets all plants currently in the registry
    public static Set<String> getPlantTypes() {
        return plantRegistry.keySet();
    }

    /// Gets all subtypes of a plant type (bush, tree, flower, etc.)
    public static Set<String> getSubtypes(String type) {
        Map<String, BiFunction<Integer, Integer, Plant>> m = plantRegistry.get(type);
        return (m == null) ? Collections.emptySet() : m.keySet();
    }

    /// creates the plant from the data saved in the registry
    public static Plant create(String type, String subtypeName, int x, int y) { //used in add plant dialog
        Map<String, BiFunction<Integer, Integer, Plant>> m = plantRegistry.get(type);
        if (m == null) return null;
        BiFunction<Integer, Integer, Plant> creator = m.get(subtypeName);
        if (creator == null) return null;
        return creator.apply(x, y);
    }

    /// creates the plant by going through all the packages' names and searching for the specific class name
    public static Plant create(String plantName, int x, int y) {
        // "Aloe Vera" -> "AloeVera"
        String simpleName = plantName.replaceAll("\\s+", "");

        for (String pkg : PLANT_PACKAGES) {
            String fqcn = pkg + "." + simpleName;

            try {
                Class<?> clazz = Class.forName(fqcn);

                // Expect: public static <Subclass> create(int x, int y)
                Method m = clazz.getMethod("create", int.class, int.class);
                Object result = m.invoke(null, x, y);

                if (result == null) {
                    // Found the class, but validation failed in isValid()
                    logger.warn("Validation failed for plant '{}' in class {}", plantName, fqcn);
                    return null;
                }

                return (Plant) result;

            } catch (ClassNotFoundException e) {
                // Not in this package, try next one
            } catch (NoSuchMethodException e) {
                logger.error("Class {} does not have create(int,int) method", fqcn);
                return null;
            } catch (Exception e) {
                logger.error("Error creating {} using {}: {}", plantName, fqcn, e.getMessage());
                return null;
            }
        }

        logger.error("No plant class found for name '{}'", plantName);
        return null;
    }
}
