package cz.cvut.fel.pjv.impl.LevelObject;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.Interactables.EnergyDrinkMachine;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.Interactables.Trader;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemPickup;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import cz.cvut.fel.pjv.impl.utils.Constants;


import java.io.FileReader;
import java.io.PrintWriter;
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;
import java.io.File;
import java.io.FileNotFoundException;

public class GetLevelDataFromFile {
    private final String saveFileName;
    private final GameUnit[] players;
    private final List<Level> levels =  new LinkedList<>();
    private Room secret = null;
    //    private boolean currentLevelHasSecret = false;
    private Room start;
    private Room end;
    private final Scanner scanner;
    private final PrintWriter printWriter;
    private static final String[] codeNames = {"Secret", "Trader", "Drink", "Officer", "Security", "Chief", "Boss"};

    public GetLevelDataFromFile(String saveFileName, GameUnit[] players) throws FileNotFoundException {
        this.saveFileName = saveFileName;
        this.scanner = new Scanner(new FileReader(saveFileName));
        this.players = players;
        this.printWriter = new PrintWriter(saveFileName);
    }


    public Interactable createItemPickup(double posX, double posY, ImgId imgId, Item item) {
        return new ItemPickup(posX, posY, imgId, item);
    }

    public String getSaveFileName() {
        return saveFileName;
    }


    public Level[] initLevels() {
        levels.clear();
        scanner.reset();
        while (scanner.hasNext() && !scanner.hasNext("STR")); // skip to level structures
        scanner.nextLine();
        LinkedList<String> levelCodes = new LinkedList<>();

        while (scanner.hasNextLine()) {
            levelCodes.add(scanner.nextLine());
        }

        for (String levelCode : levelCodes) {
            levels.add(createLevel(levelCode));
            secret = null;
        }

        return levels.toArray(new Level[0]);
    }

    private Level createLevel(String levelCode) {
        LinkedList<Room> rooms = new LinkedList<>();
        char name = 0, prev, next;

        next = levelCode.charAt(0);
        for (int i = 1; i <= levelCode.length(); ++i) {
            prev = name;
            name = next;
            next = (i == levelCode.length() ? 0 : levelCode.charAt(i));
            rooms.add(createRoom(name, prev, next));
        }
        Level level = new Level(rooms.toArray(new Room[0]), this.players);
        if (secret != null) level.setSecret(secret); // not added at the end, so the END room remains there

        return level;
    }


    public Room createRoom(char name, char prev, char next) {
        LinkedList<GameUnit> enemies = new LinkedList<>();
        LinkedList<Interactable> interactables = new LinkedList<>();
        LinkedList<Door> doors = new LinkedList<>();
        double width, height, posX, posY;
        int lastId = 0;

        // skip to the room name row
        scanner.reset();
        scanner.useDelimiter("\n");
        StringBuilder sb = new StringBuilder().append(name);
        while (!scanner.hasNext(sb.toString()) && scanner.hasNext()) {
            scanner.next();
        }
        if (!scanner.hasNext(sb.toString())) return null; // check if not at the EOF
        scanner.next(sb.toString()); // Consume room Name


        scanner.useDelimiter("\\s+");
        width = scanner.nextDouble(); height = scanner.nextDouble(); // read room height and width
        Constants.setRoomWidth(width); Constants.setRoomHeight(height);

        // read room params and create room
        String line, type;
        String[] Data;
        while (!(line = scanner.nextLine()).isEmpty()) {
            Data = line.split(" \n");
            type = Data[0];
            posX = Constants.getRoomXmin() + Integer.getInteger(Data[1]);
            posY = Constants.getRoomYmin() + Integer.getInteger(Data[2]);

            // to be changed
            if (type.equals(codeNames[0]) && secret == null) {
                doors.add(createDoor('S', posX, posY));
                secret = createRoom('S', name, (char) 0);
            }
            if (type.equals(codeNames[1])) {
                interactables.add(createTrader(posX, posY));
            }
            if (type.equals(codeNames[2])) {
                interactables.add(createEDM(posX, posY));
            }
            // to be changed
            else {
                enemies.add(new GameUnit(posX, posY, false, lastId++, Units.OFFICER));
            }

        }
        // add doors
        if(name != 'Z' || prev == 0) doors.add(createDoor(prev, Constants.getRoomXmin(), Constants.getRoomYmin() + Constants.getWindowHeight()/2));
        if(name != 'F' || next == 0)doors.add(createDoor(prev, Constants.getRoomXmax(), Constants.getRoomYmin() + Constants.getWindowHeight()/2));

        return new Room(ImgId.BGR, name, enemies.toArray(new GameUnit[0]), interactables.toArray(new Interactable[0]), doors.toArray(new Door[0]), width, height);
    }


    private String readRoomParams() {
        scanner.reset();
        StringBuilder roomData = new StringBuilder();
        String line;
        while (scanner.hasNextLine()) {
            line = scanner.nextLine();
            if (line.isEmpty()) break;

            roomData.append(line).append('\n');
        }

        return roomData.toString();
    }

    private void saveRoomParams(String roomData) {
        printWriter.print(roomData);
    }

    private String saveRooms() {
        StringBuilder stringBuilder = new StringBuilder();
        while (scanner.hasNext() && !scanner.hasNext("STR")) {
            stringBuilder.append(this.readRoomParams()).append('\n');
        }
        return stringBuilder.toString();
    }

    private String saveLevels(int currentLevelId) {
        StringBuilder stringBuilder = new StringBuilder();
        String line;
        scanner.nextLine(); // skip STR
        printWriter.print("STR\n");
        int counter = 0;
        while (scanner.hasNext()) {
            if (++counter < currentLevelId) continue; // skip completed levels
            line = scanner.nextLine();
            stringBuilder.append(line);
        }
        return stringBuilder.toString();
    }

    public void saveData(int currentLevelID) {
        scanner.reset();
        this.saveRooms();
        this.saveLevels(currentLevelID);
    }

    public Interactable createTrader(double posX, double posY) {
        return new Trader(posY, posX);
    }

    public Interactable createEDM(double posX, double posY) {
        return new EnergyDrinkMachine(posX, posY);
    }

    public Door createDoor(char name, double posX, double posY) {
        return new Door(posX, posY, name);
    }
}
