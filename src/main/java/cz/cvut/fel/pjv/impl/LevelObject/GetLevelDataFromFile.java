package cz.cvut.fel.pjv.impl.LevelObject;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.Interactables.*;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemPickup;
import cz.cvut.fel.pjv.impl.items.ItemService;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.*;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import cz.cvut.fel.pjv.impl.utils.Constants;


import java.io.FileReader;
import java.io.PrintWriter;
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;
import java.io.FileNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class GetLevelDataFromFile {
    private final String saveFileName;
    private final GameUnit[] players;
    private final List<Level> levels =  new LinkedList<>();
    private Room secret = null;
    private char secretNeeded = 0;
    private Room start;
    private Room end;
    private Scanner scanner;
    private PrintWriter printWriter;
    private final EnemyAI ai;
    private static final String[] codeNames = {"Secret", "Trader", "Drink", "Officer", "Security", "Chief", "Boss", "Key"};
    private final ItemService itemService;
    private final UnitManager unitManager;

    private final Logger LOG = LoggerFactory.getLogger(GetLevelDataFromFile.class);

    public GetLevelDataFromFile(String saveFileName, GameUnit[] players, EnemyAI ai, ItemService itemService, UnitManager unitManager) throws FileNotFoundException {
        this.saveFileName = saveFileName;
        this.scanner = new Scanner(new FileReader(saveFileName));
        this.players = players;
        this.ai = ai;
        this.itemService = itemService;
        this.unitManager = unitManager;
    }

    public IntractableGameItem createItemPickup(double posX, double posY, ImgId imgId, Item item) {
        return new ItemPickup(posX, posY, imgId, item, itemService);
    }

    public String getSaveFileName() {
        return saveFileName;
    }


    public Level[] initLevels() throws FileNotFoundException {
        levels.clear();
        scanner = reinit();

        while (scanner.hasNextLine() && !scanner.nextLine().equals("STR"));

        if (!scanner.hasNext()) {
            LOG.error("STR row is absent in file. Cannot find level codes. Levels init failed");
            return null;
        }
        LOG.info("STR row found. Initiating Levels via level codes");
        LinkedList<String> levelCodes = new LinkedList<>();

        while (scanner.hasNextLine()) {
            levelCodes.add(scanner.nextLine());
        }

        for (String levelCode : levelCodes) {
            levels.add(createLevel(levelCode));
            secret = null;
        }

        LOG.info("Levels initiated successfully");
        return levels.toArray(new Level[0]);
    }

    private Level createLevel(String levelCode) {
        LinkedList<Room> rooms = new LinkedList<>();
        char name = 0, prev, next;
        next = levelCode.charAt(0);
        LOG.info("Level code located: {}. Initiating this level", levelCode);
        for (int i = 1; i <= levelCode.length(); ++i) {
            prev = name;
            name = next;
            next = (i == levelCode.length() ? 0 : levelCode.charAt(i));
            rooms.add(createRoom(name, prev, next));
        }
        LOG.info("Level initiated with room count: {} . The first room {} null", rooms.size(), rooms.getFirst() == null ? "is" : "is not");

        Level level = new Level(rooms.toArray(new Room[0]), this.players);
        if (secretNeeded != 0) level.setSecret(createRoom('S',  (char) 0, secretNeeded)); // not added at the end, so the END room remains there
        level.setCurrentRoom('Z');
        secretNeeded = 0;
        return level;
    }


    public Room createRoom(char name, char prev, char next) {
        LinkedList<GameUnit> enemies = new LinkedList<>();
        LinkedList<IntractableGameItem> interactables = new LinkedList<>();
        LinkedList<Door> doors = new LinkedList<>();
        double width, height, posX, posY;
        int lastId = 3;

        LOG.info("Creating room '{}' with previous room '{}' and next room '{}'", name, prev, next);
        // skip to the room name row
        scanner = reinit();
        String liner;
        while (scanner.hasNextLine()) {
            // .trim() removes leading/trailing spaces
            liner = scanner.nextLine().trim();

            if (liner.isEmpty()) continue;

            // Fix: Ensure the line is EXACTLY the room name and only 1 char long
            if (liner.length() == 1 && liner.charAt(0) == name) {
                break;
            }
        }
        if (!scanner.hasNext()) {
            LOG.error("No {} room defined {}", name, scanner.hasNextDouble());
            return null;
        }

        LOG.info("Room with name '{}' found {}", name, scanner.hasNextDouble());


        scanner.useDelimiter("\\s+");
        width = scanner.nextDouble();
        height = scanner.nextDouble(); // read room height and width
        Constants.setRoomWidth(width); Constants.setRoomHeight(height);
        LOG.info("Rooms width and height set to: {} {}", width, height);

        // read room params and create room
        String line, type;
        String[] data;
        int contentsFound = 0;

        LOG.info("Looking for room's contents");

        line = scanner.nextLine();

        while (true) {
            line = scanner.nextLine();

            if (line.isEmpty()) {
                LOG.info("No more contents for room '{}' contents found for this room: {}", name, contentsFound);
                break;
            }

            contentsFound++;
            data = line.split(" ");

            if (data.length < 3) {
                LOG.error("ERROR: not enough info to create this object: {}", line);
                continue;
            }

            LOG.info("Line was split into: {}. {} {} {}", data.length, data[0], data[1], data[2]);

            type = data[0];

            // важно: локальные координаты комнаты
            posX = Integer.parseInt(data[1]);
            posY = Integer.parseInt(data[2]);

            if (type.equals(codeNames[0]) && secret == null) {
                LOG.info("Found object: {}", codeNames[0]);
                doors.add(new SecretDoor(posX, posY, 'S'));
                secretNeeded = name;
            }
            else if (type.equals(codeNames[1])) {
                LOG.info("Found object: {}", codeNames[1]);
                interactables.add(createTrader(posX, posY, itemService));
            }
            else if (type.equals(codeNames[2])) {
                LOG.info("Found object: {}", codeNames[2]);
                interactables.add(createEDM(posX, posY));
            }
//            else {
//                // temporary: enemy creation disabled // explanation?
//            }
            // to be changed
            else if (type.equals(codeNames[3])) {
                LOG.info("Found object: " + codeNames[3]);

                GameUnit officer = new GameUnit(posX, posY, false, lastId++, Units.OFFICER);
                officer.setAttack(new Attack(officer, Attacks.OFFICER_SHOT, unitManager));
                enemies.add(officer);
                ai.addOfficer(officer);
                lastId++;
            }
            else if (type.equals(codeNames[4])) {
                LOG.info("Found object: " + codeNames[4]);

                GameUnit security = new GameUnit(posX, posY, false, lastId++, Units.SECURITY);
                security.setAttack(new Attack(security, Attacks.SEC_ATTACK, unitManager));
                enemies.add(security);
                ai.addSecurity(security);
                lastId++;
            }
            else if (type.equals(codeNames[5])) {
                LOG.info("Found object: " + codeNames[5]);

                GameUnit chief = new GameUnit(posX, posY, false, lastId++, Units.CHIEF);
                enemies.add(chief);
                ai.addChief(chief);
                lastId++;
            }
            else if (type.equals(codeNames[6])) {
                LOG.info("Found object: " + codeNames[6]);

                GameUnit boss = new GameUnit(posX, posY, false, lastId++, Units.ELDERLY_MAN);
                enemies.add(boss);
                ai.addElder(boss);
                lastId++;
            }
            else if (type.equals(codeNames[7])) {
                LOG.info("Found object: " + codeNames[7]);
                interactables.add(createKeyPickup(posX, posY));
            }
            else {
                LOG.error("Unknown object found in '{}' skipping it. Object: {}", name, line);
            }

        }

        if (prev != 0) {
            doors.add(createDoor(
                    prev,
                    0,
                    Constants.getRoomHeight() / 2 - 32
            ));
            LOG.info("In room '" + name + "' door to previous room '" + prev + "' was created");
        }

        if (next != 0) {
            doors.add(createDoor(
                    next,
                    Constants.getRoomWidth() - 80,
                    Constants.getRoomHeight() / 2 - 32
            ));
            LOG.info("In room '" + name + "' door to next room '" + next + "' was created");
        }

        Room room = new Room(
                ImgId.BGR,
                name,
                enemies.toArray(new GameUnit[0]),
                interactables.toArray(new IntractableGameItem[]{}),
                doors.toArray(new Door[0]),
                width,
                height
        );
        room.setLastId(lastId);
        return room;
    }


    private String readRoomParams() {
        scanner = reinit();
        StringBuilder roomData = new StringBuilder();
        String line;

        while (scanner.hasNextLine()) {
            line = scanner.nextLine();

            if (line.isEmpty()) {
                break;
            }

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

        scanner.nextLine();
        printWriter.print("STR\n");

        int counter = 0;

        while (scanner.hasNext()) {
            if (++counter < currentLevelId) {
                continue;
            }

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

    public IntractableGameItem createTrader(double posX, double posY, ItemService itemService) {
        return new Trader(posY, posX, itemService);
    }

    public IntractableGameItem createEDM(double posX, double posY) {
        return new EnergyDrinkMachine(posX, posY);
    }

    public Door createDoor(char name, double posX, double posY) {
        return new Door(posX, posY, name);
    }

    private Scanner reinit() {
        scanner.close();

        try {
            return new Scanner(new FileReader(saveFileName));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
    public IntractableGameItem createKeyPickup(double posX, double posY) {
        return new ItemPickup(
                posX,
                posY,
                ImgId.SECRET_KEY,
                new Item(ItemType.SECRET_KEY, 0),
                itemService
        );
    }
}
