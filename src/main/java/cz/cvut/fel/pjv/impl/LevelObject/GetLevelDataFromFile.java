package cz.cvut.fel.pjv.impl.LevelObject;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.Interactables.EnergyDrinkMachine;
import cz.cvut.fel.pjv.impl.Interactables.IntractableGameItem;
import cz.cvut.fel.pjv.impl.Interactables.SecretDoor;
import cz.cvut.fel.pjv.impl.Interactables.Trader;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemPickup;
import cz.cvut.fel.pjv.impl.items.ItemService;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.Attacks;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import cz.cvut.fel.pjv.impl.utils.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.PrintWriter;
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;

/**
 * Loads level and room data from a text file.
 * <p>
 * This class parses room definitions, level codes and room contents from the
 * configured file. It creates rooms, doors, secret doors, traders, energy drink
 * machines, item pickups and enemy units. Created enemy units are also
 * registered in {@link EnemyAI}.
 */
public class GetLevelDataFromFile {
    private static final Logger LOG = LoggerFactory.getLogger(GetLevelDataFromFile.class);

    private static final String[] CODE_NAMES = {
            "Secret",
            "Trader",
            "Drink",
            "Officer",
            "Security",
            "Chief",
            "Boss",
            "Key"
    };

    private final String saveFileName;
    private final GameUnit[] players;
    private final List<Level> levels = new LinkedList<>();
    private final EnemyAI ai;
    private final ItemService itemService;
    private final UnitManager unitManager;

    private Room secret = null;
    private char secretNeeded = 0;
    private Room start;
    private Room end;
    private Scanner scanner;
    private PrintWriter printWriter;

    /**
     * Creates a level loader for the given file.
     *
     * @param saveFileName level data file name
     * @param players players used when creating levels
     * @param ai enemy AI where created enemies are registered
     * @param itemService service used for item pickups and traders
     * @param unitManager unit manager used by enemy attacks
     * @throws FileNotFoundException if the level file cannot be opened
     */
    public GetLevelDataFromFile(String saveFileName,
                                GameUnit[] players,
                                EnemyAI ai,
                                ItemService itemService,
                                UnitManager unitManager) throws FileNotFoundException {
        this.saveFileName = saveFileName;
        this.scanner = new Scanner(new FileReader(saveFileName));
        this.players = players;
        this.ai = ai;
        this.itemService = itemService;
        this.unitManager = unitManager;
    }

    /**
     * Creates an item pickup object.
     *
     * @param posX pickup x position
     * @param posY pickup y position
     * @param imgId pickup image id
     * @param item item stored in the pickup
     * @return created item pickup
     */
    public IntractableGameItem createItemPickup(double posX, double posY, ImgId imgId, Item item) {
        return new ItemPickup(posX, posY, imgId, item, itemService);
    }

    /**
     * Returns the level file name used by this loader.
     *
     * @return level file name
     */
    public String getSaveFileName() {
        return saveFileName;
    }

    /**
     * Initializes all levels from the level file.
     * <p>
     * The method searches for the {@code STR} marker and then treats all
     * following lines as level codes.
     *
     * @return initialized levels, or {@code null} if the file does not contain level codes
     * @throws FileNotFoundException if the level file cannot be reopened
     */
    public Level[] initLevels() throws FileNotFoundException {
        levels.clear();
        scanner = reinit();

        while (scanner.hasNextLine() && !scanner.nextLine().equals("STR")) {
            // Skip lines until the level-code section marker is found.
        }

        if (!scanner.hasNext()) {
            LOG.error("STR row is absent in file. Cannot find level codes. Levels init failed");
            return null;
        }

        LOG.info("STR row found. Initiating levels via level codes");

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

    /**
     * Creates a room by name and links it with previous and next room names.
     *
     * @param name room name
     * @param prev previous room name, or {@code 0} if there is no previous room
     * @param next next room name, or {@code 0} if there is no next room
     * @return created room, or {@code null} if the room definition cannot be found
     */
    public Room createRoom(char name, char prev, char next) {
        LinkedList<GameUnit> enemies = new LinkedList<>();
        LinkedList<IntractableGameItem> interactables = new LinkedList<>();
        LinkedList<Door> doors = new LinkedList<>();

        double width;
        double height;
        double posX;
        double posY;
        int lastId = 3;

        LOG.debug("Creating room '{}' with previous room '{}' and next room '{}'", name, prev, next);

        scanner = reinit();

        String liner;
        while (scanner.hasNextLine()) {
            liner = scanner.nextLine().trim();

            if (liner.isEmpty()) {
                continue;
            }

            if (liner.length() == 1 && liner.charAt(0) == name) {
                break;
            }
        }

        if (!scanner.hasNext()) {
            LOG.error("No {} room defined {}", name, scanner.hasNextDouble());
            return null;
        }

        LOG.debug("Room with name '{}' found {}", name, scanner.hasNextDouble());

        scanner.useDelimiter("\\s+");
        width = scanner.nextDouble();
        height = scanner.nextDouble();

        Constants.setRoomWidth(width);
        Constants.setRoomHeight(height);

        LOG.debug("Room width and height set to: {} {}", width, height);

        String line;
        String type;
        String[] data;
        int contentsFound = 0;

        LOG.debug("Looking for room contents");

        line = scanner.nextLine();

        while (true) {
            line = scanner.nextLine();

            if (line.isEmpty()) {
                LOG.debug("No more contents for room '{}'. Contents found: {}", name, contentsFound);
                break;
            }

            contentsFound++;
            data = line.split(" ");

            if (data.length < 3) {
                LOG.error("Not enough info to create this object: {}", line);
                continue;
            }

            LOG.debug("Line was split into: {}. {} {} {}", data.length, data[0], data[1], data[2]);

            type = data[0];
            posX = Integer.parseInt(data[1]);
            posY = Integer.parseInt(data[2]);

            if (type.equals(CODE_NAMES[0]) && secret == null) {
                LOG.debug("Found object: {}", CODE_NAMES[0]);
                doors.add(new SecretDoor(posX, posY, 'S'));
                secretNeeded = name;
            } else if (type.equals(CODE_NAMES[1])) {
                LOG.debug("Found object: {}", CODE_NAMES[1]);
                interactables.add(createTrader(posX, posY, itemService));
            } else if (type.equals(CODE_NAMES[2])) {
                LOG.debug("Found object: {}", CODE_NAMES[2]);
                interactables.add(createEDM(posX, posY));
            } else if (type.equals(CODE_NAMES[3])) {
                LOG.debug("Found object: {}", CODE_NAMES[3]);

                GameUnit officer = new GameUnit(posX, posY, false, lastId++, Units.OFFICER);
                officer.setAttack(new Attack(officer, Attacks.OFFICER_SHOT, unitManager));
                enemies.add(officer);
                ai.addOfficer(officer);
                lastId++;
            } else if (type.equals(CODE_NAMES[4])) {
                LOG.debug("Found object: {}", CODE_NAMES[4]);

                GameUnit security = new GameUnit(posX, posY, false, lastId++, Units.SECURITY);
                security.setAttack(new Attack(security, Attacks.SEC_ATTACK, unitManager));
                enemies.add(security);
                ai.addSecurity(security);
                lastId++;
            } else if (type.equals(CODE_NAMES[5])) {
                LOG.debug("Found object: {}", CODE_NAMES[5]);

                GameUnit chief = new GameUnit(posX, posY, false, lastId++, Units.CHIEF);
                enemies.add(chief);
                ai.addChief(chief);
                lastId++;
            } else if (type.equals(CODE_NAMES[6])) {
                LOG.debug("Found object: {}", CODE_NAMES[6]);

                GameUnit boss = new GameUnit(posX, posY, false, lastId++, Units.ELDERLY_MAN);
                enemies.add(boss);
                ai.addElder(boss);
                lastId++;
            } else if (type.equals(CODE_NAMES[7])) {
                LOG.debug("Found object: {}", CODE_NAMES[7]);
                interactables.add(createKeyPickup(posX, posY));
            } else {
                LOG.error("Unknown object found in '{}' skipping it. Object: {}", name, line);
            }
        }

        if (prev != 0) {
            doors.add(createDoor(
                    prev,
                    0,
                    Constants.getRoomHeight() / 2 - 32
            ));
            LOG.debug("In room '{}' door to previous room '{}' was created", name, prev);
        }

        if (next != 0) {
            doors.add(createDoor(
                    next,
                    Constants.getRoomWidth() - 80,
                    Constants.getRoomHeight() / 2 - 32
            ));
            LOG.debug("In room '{}' door to next room '{}' was created", name, next);
        }

        Room room = new Room(
                ImgId.BGR,
                name,
                enemies.toArray(new GameUnit[0]),
                interactables.toArray(new IntractableGameItem[0]),
                doors.toArray(new Door[0]),
                width,
                height
        );

        room.setLastId(lastId);
        return room;
    }

    /**
     * Saves level data.
     *
     * @param currentLevelID current level id
     */
    public void saveData(int currentLevelID) {
        scanner.reset();
        saveRooms();
        saveLevels(currentLevelID);
    }

    /**
     * Creates a trader object.
     *
     * @param posX trader x position
     * @param posY trader y position
     * @param itemService item service used by the trader
     * @return created trader
     */
    public IntractableGameItem createTrader(double posX, double posY, ItemService itemService) {
        return new Trader(posY, posX, itemService);
    }

    /**
     * Creates an energy drink machine.
     *
     * @param posX machine x position
     * @param posY machine y position
     * @return created energy drink machine
     */
    public IntractableGameItem createEDM(double posX, double posY) {
        return new EnergyDrinkMachine(posX, posY);
    }

    /**
     * Creates a door.
     *
     * @param name target room name
     * @param posX door x position
     * @param posY door y position
     * @return created door
     */
    public Door createDoor(char name, double posX, double posY) {
        return new Door(posX, posY, name);
    }

    /**
     * Creates a secret key pickup.
     *
     * @param posX key x position
     * @param posY key y position
     * @return created key pickup
     */
    public IntractableGameItem createKeyPickup(double posX, double posY) {
        return new ItemPickup(
                posX,
                posY,
                ImgId.SECRET_KEY,
                new Item(ItemType.SECRET_KEY, 0),
                itemService
        );
    }

    private Level createLevel(String levelCode) {
        LinkedList<Room> rooms = new LinkedList<>();

        char name = 0;
        char prev;
        char next = levelCode.charAt(0);

        LOG.info("Level code located: {}. Initiating this level", levelCode);

        for (int i = 1; i <= levelCode.length(); ++i) {
            prev = name;
            name = next;
            next = (i == levelCode.length() ? 0 : levelCode.charAt(i));

            rooms.add(createRoom(name, prev, next));
        }

        LOG.info(
                "Level initiated with room count: {}. The first room {} null",
                rooms.size(),
                rooms.getFirst() == null ? "is" : "is not"
        );

        Level level = new Level(rooms.toArray(new Room[0]), players);

        if (secretNeeded != 0) {
            level.setSecret(createRoom('S', (char) 0, secretNeeded));
        }

        level.setCurrentRoom('Z');
        secretNeeded = 0;

        return level;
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
            stringBuilder.append(readRoomParams()).append('\n');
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

    private Scanner reinit() {
        scanner.close();

        try {
            return new Scanner(new FileReader(saveFileName));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}
