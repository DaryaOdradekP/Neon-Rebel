package cz.cvut.fel.pjv.save;

/**
 * Data transfer object representing one saved item.
 * <p>
 * This class is serialized to and deserialized from JSON. It stores the item
 * code name, item count and id of the owning unit.
 */
public class ItemData {

    private String codeName;
    private int count;
    private int owner;

    /**
     * Creates an empty item data object.
     * <p>
     * Required by Jackson for JSON deserialization.
     */
    public ItemData() {
    }

    public String getCodeName() {
        return codeName;
    }

    public void setCodeName(String codeName) {
        this.codeName = codeName;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public int getOwner() {
        return owner;
    }

    public void setOwner(int owner) {
        this.owner = owner;
    }
}
