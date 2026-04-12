package cz.cvut.fel.pjv.impl.items;

public enum ItemType {
    NEON_EMITTER("NeonEmitter"),
    OVERCLOCK_CHIP("OverclockChip"),
    ENERGY_CONDENSER("EnergyCondenser"),
    DATA_PARASITE("DataParasite"),
    RESONANCE_CRYSTAL("ResonanceCrystal"),
    FRAGMENTATION_CORE("FragmentationCore"),
    AUTO_DEFIBRILLATOR("AutoDefibrillator");

    private final String codeName;

    ItemType(String codeName) {
        this.codeName = codeName;
    }

    public String getCodeName() {
        return codeName;
    }

    public static ItemType fromCodeName(String codeName) {
        for (ItemType itemType : values()) {
            if (itemType.codeName.equals(codeName)) {
                return itemType;
            }
        }
        return null;
    }
}
