package cz.cvut.fel.pjv.save;

import java.util.List;

/**
 * Data transfer object representing one saved player.
 * <p>
 * This class is serialized to and deserialized from JSON. It stores player
 * identity, unit type, owner id, stats, inventory items and position.
 */
public class PlayerData {

    private int id;
    private String unitType;
    private int ownerId;
    private StatsData stats;
    private List<ItemData> items;
    private double posX;
    private double posY;

    /**
     * Creates an empty player data object.
     * <p>
     * Required by Jackson for JSON deserialization.
     */
    public PlayerData() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUnitType() {
        return unitType;
    }

    public void setUnitType(String unitType) {
        this.unitType = unitType;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    public StatsData getStats() {
        return stats;
    }

    public void setStats(StatsData stats) {
        this.stats = stats;
    }

    public List<ItemData> getItems() {
        return items;
    }

    public void setItems(List<ItemData> items) {
        this.items = items;
    }

    public double getPosX() {
        return posX;
    }

    public void setPosX(double posX) {
        this.posX = posX;
    }

    public double getPosY() {
        return posY;
    }

    public void setPosY(double posY) {
        this.posY = posY;
    }
}
