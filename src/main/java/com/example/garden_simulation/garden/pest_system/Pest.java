package com.example.garden_simulation.garden.pest_system;

/// Contains all pests possible to be released and mitigated in the garden.
public enum Pest {
    AGAVE_SNOUT_WEEVIL,
    ANTHRACNOSE_FUNGUS,
    APHIDS,
    ARMYWORMS,
    AZALEA_LACE_BUGS,
    BAGWORMS,
    BILLBUGS,
    BLACK_SPOT_FUNGUS,
    BORERS,
    BOXWOOD_LEAFMINER,
    BOXWOOD_PSYLLID,
    BROWN_PATCH_FUNGUS,
    CEDAR_APPLE_RUST,
    CHINCH_BUGS,
    CUTWORMS,
    DOLLAR_SPOT_FUNGUS,
    FUNGAL_LEAF_SPOTS,
    FUNGUS_GNATS,
    GALL_WASPS,
    GRAY_MOLD,
    GRUBS,
    GYPSY_MOTHS,
    JAPANESE_BEETLES,
    JUNIPER_WEBWORM,
    LEAF_HOPPERS,
    LEAF_MINERS,
    MEALYBUGS,
    MITES,
    NEEDLE_CAST_FUNGUS,
    PALM_WEEVILS,
    PINE_BARK_BEETLE,
    POWDERY_MILDEW,
    ROOT_ROT,
    RUST_FUNGUS,
    SCALE_INSECTS,
    SLUGS,
    SNAKE_PLANT_THRIPS,
    SPITTLEBUGS,
    SUNFLOWER_BEETLE,
    SUNFLOWER_MOTH,
    THRIPS,
    WHITE_MOLD,
    WHITEFLIES,
    LACE_BUGS,
    WEEVILS,
    SPIDER_MITES,
    LILY_BEETLES,
    CATERPILLARS,
    CINCH_BUGS,
    TAR_SPOT_FUNGUS,
    BRONZE_BIRCH_BORER,
    WILLOW_BEETLE,
    CANKER,
    PALM_WEEVIL,
    FUSARIUM_WILT,
    CHERRY_SLUG,
    BROWN_ROT,
    BARK_BEETLES,
    APPLE_MAGGOT,
    CODLING_MOTH,
    FIRE_BLIGHT,
    DOGWOOD_BORER,
    ANTHRACNOSE;

    /// Looks up Pest from name. Replaces spaces or hyphens with underscore and capitalizes name
    public static Pest getPestFromName(String name) {
        if (name == null || name.isBlank()) return null;

        // Normalize input: remove spaces, hyphens, underscores, uppercase it
        String normalized = name
                .trim()
                .replace("-", "_")
                .replace(" ", "_")
                .replace("__", "_")
                .toUpperCase();

        try {
            return Pest.valueOf(normalized);
        } catch (IllegalArgumentException ignored) {
        }
        return null; // Nothing matched
    }
    
    @Override
    public String toString() {
        return name().toLowerCase().replace('_', ' ');
    }
}
