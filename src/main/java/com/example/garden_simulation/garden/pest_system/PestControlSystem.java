package com.example.garden_simulation.garden.pest_system;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

/// Handles Parasites attack and disposal logic in the garden
public class PestControlSystem {
    private static final Logger logger = LogManager.getLogger(PestControlSystem.class);

    private final Garden garden;

    /// Constructor that takes a reference to the garden
    public PestControlSystem(Garden garden) {
        this.garden = garden;
    }
    /// Applies a parasite attack on all the plants that are vulnerable to the given parasite
    /// @param parasite The name of the parasite that's currently attacking the garden
    public void applyParasiteAttack(String parasite) {
        logger.info("Launching parasite attack: {}", parasite);

        for (Plant plant : garden.getPlantsList()) {
            List<Pest> vulnerabilities = plant.getParasites();
            if (vulnerabilities.contains(Pest.getPestFromName(parasite))) {
                logger.info("Plant {} is vulnerable to {} → marking as attacked",
                        plant.getName(), parasite);
                plant.setAffectedByParasite(parasite);
            }
        }

        logger.info("Parasite attack completed for {}", parasite);
        logger.info("-----------------------------------------------------------");
    }

    /// Clears the given parasite from all the plants that are vulnerable in the garden
    /// @param parasite The name of the parasite to kill
    public void clearParasite(String parasite) {
        logger.info("Clearing parasite from garden: {}", parasite);

        for (Plant plant : garden.getPlantsList()) {
            if (plant.getParasites().contains(Pest.getPestFromName(parasite))) {
                plant.killParasites(parasite);
                logger.info("Removed parasite {} from plant {}", parasite, plant.getName());
            }
        }

        logger.info("Yay!!Parasite has been killed" +" | " +parasite );
        logger.info("-----------------------------------------------------------");
    }
}
