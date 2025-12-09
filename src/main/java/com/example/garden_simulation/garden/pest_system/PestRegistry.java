package com.example.garden_simulation.garden.pest_system;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/// Maps all pests to their possible pest killers
public final class PestRegistry {
    /// Immutable map of pests and what kills them
    public static final Map<Pest, List<PestKiller>> PEST_CONTROL_MAP;

    static {
        EnumMap<Pest, List<PestKiller>> map = new EnumMap<>(Pest.class);

        map.put(Pest.AGAVE_SNOUT_WEEVIL,
                List.of(PestKiller.NEMATODES, PestKiller.SYSTEMATIC_INSECTICIDES));

        map.put(Pest.APHIDS,
                List.of(PestKiller.LADYBUGS, PestKiller.LACEWINGS, PestKiller.INSECTICIDAL_SOAP, PestKiller.NEEM_OIL));

        map.put(Pest.ANTHRACNOSE_FUNGUS,
                List.of(PestKiller.FUNGICIDE, PestKiller.CHLOROTHALONIL));

        map.put(Pest.ARMYWORMS,
                List.of(PestKiller.BT_KURSTAKI, PestKiller.SPINOSAD));

        map.put(Pest.AZALEA_LACE_BUGS,
                List.of(PestKiller.INSECTICIDAL_SOAP, PestKiller.NEEM_OIL));

        map.put(Pest.BAGWORMS,
                List.of(PestKiller.PARASITIC_WASPS, PestKiller.BT_KURSTAKI, PestKiller.SPINOSAD));

        map.put(Pest.BILLBUGS,
                List.of(PestKiller.NEMATODES, PestKiller.MILKY_SPORE));

        map.put(Pest.BLACK_SPOT_FUNGUS,
                List.of(PestKiller.SULFUR_FUNGICIDE, PestKiller.NEEM_OIL));

        map.put(Pest.BORERS,
                List.of(PestKiller.SYSTEMATIC_INSECTICIDES));

        map.put(Pest.BOXWOOD_LEAFMINER,
                List.of(PestKiller.PARASITIC_WASPS, PestKiller.SPINOSAD));

        map.put(Pest.BOXWOOD_PSYLLID,
                List.of(PestKiller.LADYBUGS, PestKiller.NEEM_OIL));

        map.put(Pest.BROWN_PATCH_FUNGUS,
                List.of(PestKiller.PROPICONAZOLE, PestKiller.FUNGICIDE));

        map.put(Pest.CEDAR_APPLE_RUST,
                List.of(PestKiller.SULFUR_FUNGICIDE));

        map.put(Pest.CHINCH_BUGS,
                List.of(PestKiller.NEMATODES));

        map.put(Pest.CUTWORMS,
                List.of(PestKiller.NEMATODES, PestKiller.GROUND_BEETLES, PestKiller.BT));

        map.put(Pest.DOLLAR_SPOT_FUNGUS,
                List.of(PestKiller.SULFUR_FUNGICIDE, PestKiller.FUNGICIDE));

        map.put(Pest.FUNGAL_LEAF_SPOTS,
                List.of(PestKiller.FUNGICIDE, PestKiller.CHLOROTHALONIL));

        map.put(Pest.FUNGUS_GNATS,
                List.of(PestKiller.NEMATODES, PestKiller.TRICHODERMA));

        map.put(Pest.GALL_WASPS,
                List.of(PestKiller.PARASITIC_WASPS));

        map.put(Pest.GRAY_MOLD,
                List.of(PestKiller.TRICHODERMA, PestKiller.FUNGICIDE));

        map.put(Pest.GRUBS,
                List.of(PestKiller.MILKY_SPORE, PestKiller.NEMATODES));

        map.put(Pest.GYPSY_MOTHS,
                List.of(PestKiller.BT_KURSTAKI, PestKiller.SPINOSAD));

        map.put(Pest.JAPANESE_BEETLES,
                List.of(PestKiller.MILKY_SPORE, PestKiller.NEMATODES));

        map.put(Pest.JUNIPER_WEBWORM,
                List.of(PestKiller.BT_KURSTAKI, PestKiller.PARASITIC_WASPS));

        map.put(Pest.LEAF_HOPPERS,
                List.of(PestKiller.LADYBUGS, PestKiller.NEEM_OIL));

        map.put(Pest.LEAF_MINERS,
                List.of(PestKiller.PARASITIC_WASPS, PestKiller.SPINOSAD));

        map.put(Pest.MEALYBUGS,
                List.of(PestKiller.INSECTICIDAL_SOAP, PestKiller.LADYBUGS));

        map.put(Pest.MITES,
                List.of(PestKiller.PREDATORY_MITES, PestKiller.INSECTICIDAL_SOAP));

        map.put(Pest.NEEDLE_CAST_FUNGUS,
                List.of(PestKiller.PROPICONAZOLE, PestKiller.FUNGICIDE));

        map.put(Pest.PALM_WEEVILS,
                List.of(PestKiller.SYSTEMATIC_INSECTICIDES));

        map.put(Pest.PINE_BARK_BEETLE,
                List.of(PestKiller.NEMATODES, PestKiller.PARASITIC_WASPS));

        map.put(Pest.POWDERY_MILDEW,
                List.of(PestKiller.SULFUR_FUNGICIDE, PestKiller.NEEM_OIL));

        map.put(Pest.ROOT_ROT,
                List.of(PestKiller.TRICHODERMA, PestKiller.FUNGICIDE));

        map.put(Pest.RUST_FUNGUS,
                List.of(PestKiller.CHLOROTHALONIL, PestKiller.FUNGICIDE));

        map.put(Pest.SCALE_INSECTS,
                List.of(PestKiller.PARASITIC_WASPS, PestKiller.NEEM_OIL));

        map.put(Pest.SLUGS,
                List.of(PestKiller.GROUND_BEETLES));

        map.put(Pest.SNAKE_PLANT_THRIPS,
                List.of(PestKiller.SPINOSAD));

        map.put(Pest.SPITTLEBUGS,
                List.of(PestKiller.LACEWINGS, PestKiller.INSECTICIDAL_SOAP));

        map.put(Pest.SUNFLOWER_BEETLE,
                List.of(PestKiller.NEMATODES, PestKiller.GROUND_BEETLES));

        map.put(Pest.SUNFLOWER_MOTH,
                List.of(PestKiller.BT_KURSTAKI, PestKiller.SPINOSAD));

        map.put(Pest.THRIPS,
                List.of(PestKiller.PREDATORY_MITES, PestKiller.SPINOSAD));

        map.put(Pest.WHITE_MOLD,
                List.of(PestKiller.FUNGICIDE, PestKiller.CHLOROTHALONIL));

        map.put(Pest.WHITEFLIES,
                List.of(PestKiller.NEEM_OIL));

        map.put(Pest.LACE_BUGS,
                List.of(PestKiller.INSECTICIDAL_SOAP, PestKiller.NEEM_OIL));

        map.put(Pest.WEEVILS,
                List.of(PestKiller.NEMATODES, PestKiller.PARASITIC_WASPS));

        map.put(Pest.SPIDER_MITES,
                List.of(PestKiller.PREDATORY_MITES, PestKiller.INSECTICIDAL_SOAP, PestKiller.NEEM_OIL));

        map.put(Pest.LILY_BEETLES,
                List.of(PestKiller.INSECTICIDAL_SOAP, PestKiller.SPINOSAD));

        map.put(Pest.CATERPILLARS,
                List.of(PestKiller.BT_KURSTAKI, PestKiller.SPINOSAD));

        map.put(Pest.CINCH_BUGS,
                List.of(PestKiller.INSECTICIDAL_SOAP, PestKiller.NEMATODES));

        map.put(Pest.TAR_SPOT_FUNGUS,
                List.of(PestKiller.FUNGICIDE, PestKiller.CHLOROTHALONIL));

        map.put(Pest.BRONZE_BIRCH_BORER,
                List.of(PestKiller.PARASITIC_WASPS, PestKiller.SYSTEMATIC_INSECTICIDES));

        map.put(Pest.WILLOW_BEETLE,
                List.of(PestKiller.INSECTICIDAL_SOAP, PestKiller.SPINOSAD));

        map.put(Pest.CANKER,
                List.of(PestKiller.FUNGICIDE, PestKiller.PROPICONAZOLE));

        map.put(Pest.PALM_WEEVIL,
                List.of(PestKiller.SYSTEMATIC_INSECTICIDES, PestKiller.PARASITIC_WASPS));

        map.put(Pest.FUSARIUM_WILT,
                List.of(PestKiller.TRICHODERMA, PestKiller.FUNGICIDE));

        map.put(Pest.CHERRY_SLUG,
                List.of(PestKiller.INSECTICIDAL_SOAP, PestKiller.SPINOSAD));

        map.put(Pest.BROWN_ROT,
                List.of(PestKiller.FUNGICIDE, PestKiller.PROPICONAZOLE));

        map.put(Pest.BARK_BEETLES,
                List.of(PestKiller.PARASITIC_WASPS, PestKiller.SYSTEMATIC_INSECTICIDES));

        map.put(Pest.APPLE_MAGGOT,
                List.of(PestKiller.SPINOSAD, PestKiller.PARASITIC_WASPS));

        map.put(Pest.CODLING_MOTH,
                List.of(PestKiller.BT_KURSTAKI, PestKiller.SPINOSAD));

        map.put(Pest.FIRE_BLIGHT,
                List.of(PestKiller.CHLOROTHALONIL, PestKiller.FUNGICIDE));

        map.put(Pest.DOGWOOD_BORER,
                List.of(PestKiller.PARASITIC_WASPS, PestKiller.SYSTEMATIC_INSECTICIDES));

        map.put(Pest.ANTHRACNOSE,
                List.of(PestKiller.FUNGICIDE, PestKiller.CHLOROTHALONIL));

        PEST_CONTROL_MAP = Map.copyOf(map);
    }

    private PestRegistry() {}
}
