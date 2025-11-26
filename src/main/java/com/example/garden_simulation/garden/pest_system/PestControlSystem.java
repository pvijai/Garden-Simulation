package com.example.garden_simulation.garden.pest_system;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class PestControlSystem {
    private static final Logger logger = LogManager.getLogger(PestControlSystem.class);

    private final Garden garden;

    public PestControlSystem(Garden garden) {
        this.garden = garden;
    }


    public void applyParasiteAttack(String parasite) {
        logger.info("Launching parasite attack: {}", parasite);

        for (Plant plant : garden.getPlantsList()) {
            List<String> vulnerabilities = plant.getParasites();
            if (vulnerabilities.contains(parasite)) {
                logger.info("Plant {} is vulnerable to {} → marking as attacked",
                        plant.getName(), parasite);
                plant.setAffectedByParasite(parasite);
            }
        }

        logger.info("Parasite attack completed for {}", parasite);
        logger.info("-----------------------------------------------------------");
    }

    /**
     * Clear a parasite from all plants.
     * This simulates pesticide / pest control removing that parasite.
     *
     * @param parasite parasite to remove
     */
    public void clearParasite(String parasite) {
        logger.info("Clearing parasite from garden: {}", parasite);

        for (Plant plant : garden.getPlantsList()) {
            if (plant.getParasites().contains(parasite)) {
                plant.killParasites(parasite);
                logger.info("Removed parasite {} from plant {}", parasite, plant.getName());
            }
        }

        logger.info("Yay!!Parasite has been killed" +" | " +parasite );
        logger.info("-----------------------------------------------------------");
    }
}
