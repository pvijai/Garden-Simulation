package com.example.garden_simulation.garden.pest_system;

public enum PestKiller {
    BT,
    BT_KURSTAKI,
    CHLOROTHALONIL,
    FUNGICIDE,
    GROUND_BEETLES,
    INSECTICIDAL_SOAP,
    LACEWINGS,
    LADYBUGS,
    MILKY_SPORE,
    NEEM_OIL,
    NEMATODES,
    PARASITIC_WASPS,
    PREDATORY_MITES,
    PROPICONAZOLE,
    SPINOSAD,
    SULFUR_FUNGICIDE,
    SYSTEMATIC_INSECTICIDES,
    TRICHODERMA;

    @Override
    public String toString() {
        return name().toLowerCase().replace('_', ' ');
    }
}
