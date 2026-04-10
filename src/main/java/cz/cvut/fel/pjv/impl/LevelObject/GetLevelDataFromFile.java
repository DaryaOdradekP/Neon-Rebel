package cz.cvut.fel.pjv.impl.LevelObject;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class GetLevelDataFromFile {
    private String saveFileName;
    private final List<Room> rooms = new LinkedList<>();
    private final List<Level> levels =  new LinkedList<>();

    public GetLevelDataFromFile(String saveFileName) {
        this.saveFileName = saveFileName;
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
        // }
    }

    public void initRoom(GameUnit[] enemies, Interactable[] interactables) {
        rooms.add(new Room(ImgId.BGR, enemies, interactables));
    }

    public void readRoomParams() {
        return;
    }

}
