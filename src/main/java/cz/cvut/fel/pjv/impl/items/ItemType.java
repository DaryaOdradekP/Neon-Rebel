package cz.cvut.fel.pjv.impl.items;

import cz.cvut.fel.pjv.GraphicsModel.Graphics.ImgId;

/**
 * Defines all item types available in the game.
 * <p>
 * Each item type contains a stable code name for saving and loading,
 * a display name for UI, an icon, usage type and short description.
 */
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

    /**
     * Describes how an item effect is activated.
     */
    public enum ItemUsageType {
        /**
         * Item effect is always active after the item is obtained.
         */
        PASSIVE,

        /**
         * Item effect must be activated manually.
         */
        ACTIVE,

        /**
         * Item effect activates automatically when its condition is met.
         */
        AUTOMATIC
    }

    private final String codeName;
    private final String displayName;
    private final ImgId icon;
    private final ItemUsageType usageType;
    private final String description;

    /**
     * Creates item type metadata.
     *
     * @param codeName stable code name used for saving and loading
     * @param displayName name shown to the player
     * @param icon item icon image id
     * @param usageType type of item activation
     * @param description short item description
     */
    ItemType(String codeName,
             String displayName,
             ImgId icon,
             ItemUsageType usageType,
             String description) {
        this.codeName = codeName;
        this.displayName = displayName;
        this.icon = icon;
        this.usageType = usageType;
        this.description = description;
    }

    /**
     * Returns the item usage type.
     *
     * @return item usage type
     */
    public ItemUsageType getUsageType() {
        return usageType;
    }

    /**
     * Returns the item description.
     *
     * @return item description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns stable item code name used in save files.
     *
     * @return item code name
     */
    public String getCodeName() {
        return codeName;
    }

    /**
     * Returns item name shown in UI.
     *
     * @return display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns item icon image id.
     *
     * @return item icon
     */
    public ImgId getIcon() {
        return icon;
    }

    /**
     * Finds an item type by its save-file code name.
     *
     * @param codeName code name stored in save data
     * @return matching item type, or {@code null} if no item type matches
     */
    public static ItemType fromCodeName(String codeName) {
        for (ItemType itemType : values()) {
            if (itemType.codeName.equals(codeName)) {
                return itemType;
            }
        }

        return null;
    }
}
