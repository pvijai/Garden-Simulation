package com.example.garden_simulation.garden.pest_system;

import com.example.garden_simulation.garden.Garden;
import com.example.garden_simulation.garden.plants.Plant;
import com.example.garden_simulation.ui.PestController;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/// Handles Parasites attack and disposal logic in the garden
public class PestControlSystem {
    private static final Logger logger = LogManager.getLogger(PestControlSystem.class);

    private final Garden garden;
    private PestController pestController;

    /// Constructor that takes a reference to the garden
    public PestControlSystem(Garden garden) {
        this.garden = garden;

    }
    public void setPestController(PestController pestController) {
        this.pestController = pestController;
    }

    /// Applies a parasite attack on all the plants that are vulnerable to the given parasite
    /// @param parasite The name of the parasite that's currently attacking the garden
    public int applyParasiteAttack(String parasite) {
        logger.info("Launching parasite attack: {}", parasite);
        int countPlantsAffected = 0;
        for (Plant plant : garden.getPlantsList()) {
            List<Pest> vulnerabilities = plant.getParasites();
            if (vulnerabilities.contains(Pest.getPestFromName(parasite))) {
                logger.info("Plant {} is vulnerable to {} → marking as attacked",
                        plant.getName(), parasite);
                plant.setAffectedByParasite(parasite);
                countPlantsAffected++;
            }
        }

        logger.info("Parasite attack completed for {}", parasite);
        logger.info("-----------------------------------------------------------");
        return countPlantsAffected;
    }

    /// Clears the given parasite from all the plants that are vulnerable in the garden
    /// @param parasite The name of the parasite to kill
    public void clearParasite(String parasite) {
        logger.info("Clearing parasite from garden: {}", parasite);
        Pest pest = Pest.getPestFromName(parasite);
        releasePestKiller(pest);
        logger.info("Yay!!Parasite has been killed" +" | " +parasite );
        logger.info("-----------------------------------------------------------");
    }

    /// Gardener kills all the parasite from all the plants that are vulnerable in the garden
    public void clearAllActiveParasites() {
        Set<Pest> active = new HashSet<>();
        for (Plant plant : garden.getPlantsList()) {
            active.addAll(plant.getAttackedBy());
        }

        for (Pest pest : active) {
            clearParasite(pest.toString());
        }
    }

    /// Called at the start of each day
    /// Kills active pests in the garden
    public void tickDay() {
        logger.info("Daily pest control check started...");

        Set<Pest> activePests = new HashSet<>();

        for (Plant plant : garden.getPlantsList()) {
            activePests.addAll(new HashSet<>(plant.getAttackedBy()));
        }

        if (activePests.isEmpty()) {
            logger.info("Daily pest control: no active pests found.");
            logger.info("-----------------------------------------------------------");
            return;
        }

        logger.info("Daily pest control: found active pests: {}", activePests);

        for (Pest pest : activePests) {
            releasePestKiller(pest);
           if (pestController != null)
            pestController.playGasEffect();
        }

        logger.info("Daily pest control finished.");
        logger.info("-----------------------------------------------------------");
    }

    /// Releases a pest killer for a given pest
    /// Clears the pest off each affected plant
    public void releasePestKiller(Pest pest) {
        var killers = PestRegistry.PEST_CONTROL_MAP
                .getOrDefault(pest, Collections.emptyList());

        if (killers.isEmpty()) {
            logger.warn("No registered pest killers for {} – skipping control", pest);
            return;
        }

        logger.info("Releasing pest killers {} against {}", killers.stream().map(Enum::toString).toList().toString(), pest);

        for (Plant plant : garden.getPlantsList()) {
            if (plant.getAttackedBy().contains(pest)) {
                plant.killParasites(pest.toString());
                logger.info("  -> {} controlled on plant {}", pest, plant.getName());
            }
        }
    }

}
