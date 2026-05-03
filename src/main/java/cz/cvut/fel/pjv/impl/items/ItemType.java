package cz.cvut.fel.pjv.impl.items;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;

public enum ItemType {
    NEON_EMITTER("NeonEmitter", "Neon Emitter", ImgId.NEON_EMITTER),
    OVERCLOCK_CHIP("OverclockChip", "Overclock Chip", ImgId.OVERCLOCK_CHIP),
    ENERGY_CONDENSER("EnergyCondenser", "Energy Condenser", ImgId.ENERGY_CONDENSER),
    DATA_PARASITE("DataParasite", "Data Parasite", ImgId.DATA_PARASITE),
    RESONANCE_CRYSTAL("ResonanceCrystal", "Resonance Crystal", ImgId.RESONANCE_CRYSTAL),
    FRAGMENTATION_CORE("FragmentationCore", "Fragmentation Core", ImgId.FRAGMENTATION_CORE),
    AUTO_DEFIBRILLATOR("AutoDefibrillator", "Auto Defibrillator", ImgId.AUTO_DEFIBRILLATOR);

    private final String codeName;
    private final String displayName;
    private final ImgId icon;

    ItemType(String codeName, String displayName, ImgId icon) {
        this.codeName = codeName;
        this.displayName = displayName;
        this.icon = icon;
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

    public static ItemType fromCodeName(String codeName) {
        for (ItemType itemType : values()) {
            if (itemType.codeName.equals(codeName)) {
                return itemType;
            }
        }
        return null;
    }
}
