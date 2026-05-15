package cz.cvut.fel.pjv.impl.items;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;

public enum ItemType {
    NEON_EMITTER(
            "NeonEmitter",
            "Neon Emitter",
            ImgId.NEON_EMITTER,
            ItemUsageType.PASSIVE,
            "Increases projectile damage"
    ),

    OVERCLOCK_CHIP(
            "OverclockChip",
            "Overclock Chip",
            ImgId.OVERCLOCK_CHIP,
            ItemUsageType.PASSIVE,
            "Boosts attack speed and cooldown reduction"
    ),

    ENERGY_CONDENSER(
            "EnergyCondenser",
            "Energy Condenser",
            ImgId.ENERGY_CONDENSER,
            ItemUsageType.PASSIVE,
            "Improves energy regeneration"
    ),

    DATA_PARASITE(
            "DataParasite",
            "Data Parasite",
            ImgId.DATA_PARASITE,
            ItemUsageType.PASSIVE,
            "Slows enemies on hit"
    ),

    RESONANCE_CRYSTAL(
            "ResonanceCrystal",
            "Resonance Crystal",
            ImgId.RESONANCE_CRYSTAL,
            ItemUsageType.PASSIVE,
            "Chance to trigger area damage on hit"
    ),

    FRAGMENTATION_CORE(
            "FragmentationCore",
            "Fragmentation Core",
            ImgId.FRAGMENTATION_CORE,
            ItemUsageType.PASSIVE,
            "Projectiles split into fragments on impact"
    ),

    AUTO_DEFIBRILLATOR(
            "AutoDefibrillator",
            "Auto Defibrillator",
            ImgId.AUTO_DEFIBRILLATOR,
            ItemUsageType.AUTOMATIC,
            "Revives you once upon death"
    ),
    NEON_CHAOS(
            "NeonChaos",
            "Neon Chaos",
            ImgId.NEON_CHAOS,
            ItemUsageType.PASSIVE,
            "Set: Neon Emitter + Fragmentation Core. Creates 5 neon projectiles."
    ),
    SECRET_KEY(
            "SecretKey",
            "Secret Key",
            ImgId.SECRET_KEY,
            ItemUsageType.PASSIVE,
            "A one-use key that opens the secret room."
    ), 
    QUANTUM_OVERLOAD(
            "QuantumOverload",
            "Quantum Overload",
            ImgId.QUANTUM_OVERLOAD,
            ItemUsageType.PASSIVE,
            "Set: Overclock Chip + Energy Condenser. Every 5th projectile deals more damage and restores energy."
    );

    public enum ItemUsageType {
        PASSIVE,
        ACTIVE,
        AUTOMATIC
    }

    private final String codeName;
    private final String displayName;
    private final ImgId icon;
    private final ItemUsageType usageType;
    private final String description;

    ItemType(String codeName, String displayName, ImgId icon,
             ItemUsageType usageType, String description) {
        this.codeName = codeName;
        this.displayName = displayName;
        this.icon = icon;
        this.usageType = usageType;
        this.description = description;
    }

    public ItemUsageType getUsageType() {
        return usageType;
    }

    public String getDescription() {
        return description;
    }

    public String getCodeName() {
        return codeName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public ImgId getIcon() {
        return icon;
    }

    // Finds and returns the ItemType corresponding to the given
    // codeName string (used when loading items from saved data)
    public static ItemType fromCodeName(String codeName) {
        for (ItemType itemType : values()) {
            if (itemType.codeName.equals(codeName)) {
                return itemType;
            }
        }
        return null;
    }
}
