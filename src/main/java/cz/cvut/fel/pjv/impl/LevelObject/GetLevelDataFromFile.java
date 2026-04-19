package cz.cvut.fel.pjv.impl.LevelObject;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.Interactables.EnergyDrinkMachine;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.Interactables.Trader;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemPickup;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

import java.util.LinkedList;
import java.util.List;

public class GetLevelDataFromFile {
    private String saveFileName;
    private final List<Room> rooms = new LinkedList<>();
    private final List<Level> levels =  new LinkedList<>();
    private Room secret;
    private Room start;
    private Room end;

    public GetLevelDataFromFile(String saveFileName) {
        this.saveFileName = saveFileName;
    }

    public Interactable createItemPickup(double posX, double posY, ImgId imgId, Item item) {
        return new ItemPickup(posX, posY, imgId, item);
    }

    public String getSaveFileName() {
        return saveFileName;
    }

    public void setSaveFileName(String saveFileName) {
        this.saveFileName = saveFileName;
    }

    public void initLevels() {
        if (saveFileName == null) return;
        List<Room> roomsLL = new LinkedList<>();

        // while (!getline(saveFileName).equals("STR")) {
        //      Read room params
        //      init room
        //      if (name == 'S') secret == room; add to all levels
        // }

        // read all structures, init levels
    }

    public void initRoom(GameUnit[] enemies, char name, Interactable[] interactables, Door[] doors) {
        rooms.add(new Room(ImgId.BGR, name, enemies, interactables, doors));
    }

    public void readRoomParams() {
    }

    public void saveRoomParams() {

    }

    public void saveRooms() {}

    public void saveLevels() {}

    public Interactable createTrader(double posX, double posY, double width, double height) {
        return new Trader(posY, posX);
    }

    public Interactable createEDM(double posX, double posY, double width, double height) {
        return new EnergyDrinkMachine(posX, posY);
    }

    public Interactable createDoor(char name, double posX, double posY) {
        return new Door(posX, posY, name);
    }
}
