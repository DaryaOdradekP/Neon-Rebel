package cz.cvut.fel.pjv.ServerClient.Server;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.ServerClient.Communication.*;
import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemService;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.*;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.Dash;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.DoubleHold;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.Heal;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.ReactiveShield;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Listens for UDP packets sent from clients to the server.
 * <p>
 * This class receives client connection requests, movement/action payloads,
 * interaction requests, loadout updates, item pickup updates and skill usage
 * requests. Received data is applied to the server-side game model.
 */
public class ServerListen implements Runnable {
    private final DatagramSocket socket;
    private final Model model;
    private final ClientManager clientManager;
    private final byte[] buffer = new byte[1024];
    private boolean is_running = true;
    private final ServerClientCom com;
    private final UnitManager unitManager;

    private static final Logger log = LoggerFactory.getLogger(ServerListen.class);

    /**
     * Creates a server listener.
     *
     * @param model server-side game model
     * @param socket UDP socket used for receiving packets
     * @param clientManager manager of connected clients
     * @param com server communication controller
     * @param unitManager unit manager used to find and update units
     */
    public ServerListen(Model model,
                        DatagramSocket socket,
                        ClientManager clientManager,
                        ServerClientCom com,
                        UnitManager unitManager) {
        this.com = com;
        this.socket = socket;
        this.model = model;
        this.clientManager = clientManager;
        this.unitManager = unitManager;
    }

    /**
     * Runs the server listener loop.
     * <p>
     * The loop receives UDP packets and delegates packet processing to
     * request-specific handlers.
     */
    @Override
    public void run() {
        while (is_running) {
            DatagramPacket request = new DatagramPacket(this.buffer, this.buffer.length);

            try {
                socket.receive(request);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            manageRequest(request);
        }
    }

    /**
     * Applies item pickup data received from a client.
     *
     * @param payload item pickup payload
     */
    public void addItemToClient(ClientItemData payload) {
        GameUnit unit = model.findAmongPlayers(payload.Id());

        if (unit == null) {
            log.error("Got a Action payload with a nonexistent player Id. Skipping packet");
            return;
        }

        ItemService itemService = com.getItemService();

        log.info("Item added {}", payload.item().getCodeName());
        itemService.tryObtainItem(unit, new Item(payload.item(), 0));
    }

    /**
     * Applies movement and action data received from a client.
     *
     * @param payload game action payload
     */
    public void applyActionToModel(GameActionPayload payload) {
        GameUnit unit = model.findAmongPlayers(payload.Id());

        if (unit == null) {
            log.error("Got a Action payload with a nonexistent unit Id. Skipping packet");
            return;
        }

        unit.setVx(payload.vX());
        unit.setVy(payload.vY());
        unit.setDirection(payload.direction());

        if (payload.Shooting()) {
            unit.onAttack();
        }
    }

    /**
     * Applies an interaction request received from a client.
     * <p>
     * If the interaction changes the room through a door, a confirmation
     * request is created for connected clients.
     *
     * @param payload interaction request payload
     */
    public void applyInteractionRequest(InteractionRequest payload) {
        GameUnit unit = unitManager.findById(payload.Id());

        if (unit == null) {
            log.error("Got a Action payload with a nonexistent unit Id. Skipping packet");
            return;
        }

        Interactable interactable = model.interact(unit);

        if (interactable instanceof Door door) {
            ConfirmRequest request = new ConfirmRequest(ConfirmRequest.ROOM_INIT, door.getName());
            com.putConfirmRequest(request);
        }
    }

    /**
     * Applies confirmation received from a client.
     *
     * @param clientData confirming client
     */
    public void applyConfirmRequest(ClientData clientData) {
        com.removeConfirmRequest(clientData);
    }

    /**
     * Applies loadout data received from a client.
     * <p>
     * This updates unit stats, attack and skill on the server-side model.
     *
     * @param payload client loadout payload
     */
    public void applyClientUnitLoadout(ClientUnitLoadoutPayload payload) {
        GameUnit unit = unitManager.findById(payload.id());

        if (unit == null) {
            log.error("Got a loadout payload with a nonexistent unit Id. Skipping packet");
            return;
        }

        unit.setMaxHealth(payload.maxHealth());
        unit.setHealth(payload.health());
        unit.setMaxConcentrationPoints(payload.maxConcentrationPoints());
        unit.setConcentrationPoints(payload.concentrationPoints());
        unit.setSpeed(payload.speed());
        unit.setReach(payload.reach());
        unit.setCoins(payload.coins());
        unit.setAttack(buildAttack(payload, unit));
        unit.setSkill(buildSkill(payload, unit));
    }

    /**
     * Uses a skill requested by a client.
     *
     * @param payload skill usage payload
     */
    public void useUnitSkill(ClientSkillUseData payload) {
        GameUnit unit = unitManager.findById(payload.userId());
        Skill unitSkill = unit.getSkill();

        if (unitSkill == null) {
            return;
        }

        if (unitSkill instanceof TargetSkill targetSkill) {
            GameUnit target = unitManager.findById(payload.targetId());
            targetSkill.executeSkill(target);
        } else {
            unitSkill.executeSkill();
        }
    }

    /**
     * Changes the running state of the server listener.
     *
     * @param is_running new running state
     */
    public void setIs_running(boolean is_running) {
        this.is_running = is_running;
    }

    /**
     * Sends a payload to all connected clients.
     *
     * @param payload payload bytes to broadcast
     */
    public void broadcast(byte[] payload) {
        if (payload == null || payload.length == 0) {
            return;
        }

        for (ClientData client : clientManager.getData()) {
            DatagramPacket packet = new DatagramPacket(
                    payload,
                    payload.length,
                    client.clientAddress(),
                    client.clientPort()
            );

            try {
                socket.send(packet);
            } catch (IOException e) {
                log.error("Unable to send unit payload to {}:{}", client.clientAddress(), client.clientPort(), e);
            }
        }
    }

    private void manageRequest(DatagramPacket request) {
        byte[] data = request.getData();
        int length = request.getLength();

        if (length == 0) {
            log.error("Len is zero");
            return;
        }

        if (length < Integer.BYTES) {
            log.error("Len is less then 4");
            return;
        }

        int typeCode = ByteBuffer.wrap(data, 0, Integer.BYTES)
                .order(ByteOrder.BIG_ENDIAN)
                .getInt();

        switch (typeCode) {
            case ClientManager.START_CODE -> {
                if (clientManager.addClient(request)) {
                    try {
                        socket.send(request);
                    } catch (IOException e) {
                        log.error(e.getMessage());
                    }
                }
            }
            case ClientManager.END_CODE -> clientManager.disconnectClient(request);
            case GameActionPayload.PACKET_TYPE -> applyActionToModel(GameActionPayload.fromBytes(data, length));
            case InteractionRequest.PACKET_TYPE -> applyInteractionRequest(InteractionRequest.fromBytes(data, length));
            case ConfirmRequest.PACKET_TYPE -> applyConfirmRequest(new ClientData(request.getAddress(), request.getPort()));
            case ClientUnitLoadoutPayload.PACKET_TYPE -> applyClientUnitLoadout(ClientUnitLoadoutPayload.fromBytes(data, length));
            case ClientItemData.PACKET_TYPE -> addItemToClient(ClientItemData.fromBytes(data, length));
            case ClientSkillUseData.PACKET_TYPE -> useUnitSkill(ClientSkillUseData.fromBytes(data, length));
            default -> log.error("unknown package type {}", typeCode);
        }
    }

    private Attack buildAttack(ClientUnitLoadoutPayload payload, GameUnit unit) {
        log.info("Building attack: {}", payload.attackType());

        return switch (payload.attackType()) {
            case ClientUnitLoadoutPayload.ATTACK_FIRE_BALL -> new FireBall(
                    unit,
                    payload.attackDamage(),
                    payload.attackWidth(),
                    payload.attackCd(),
                    payload.attackOption1(),
                    payload.attackOption2(),
                    unitManager
            );
            case ClientUnitLoadoutPayload.ATTACK_CHAIN_LIGHTNING -> new ChainLighting(
                    unit,
                    payload.attackDamage(),
                    payload.attackWidth(),
                    payload.attackOption1(),
                    payload.attackCd(),
                    unitManager
            );
            case ClientUnitLoadoutPayload.ATTACK_BASIC -> new Attack(
                    unit,
                    payload.attackDamage(),
                    payload.attackWidth(),
                    payload.attackCd(),
                    unitManager
            );
            default -> null;
        };
    }

    private Skill buildSkill(ClientUnitLoadoutPayload payload, GameUnit unit) {
        return switch (payload.skillType()) {
            case ClientUnitLoadoutPayload.SKILL_DASH -> new Dash(
                    unit,
                    payload.skillOption1(),
                    payload.skillCd()
            );
            case ClientUnitLoadoutPayload.SKILL_DOUBLE_HOLD -> new DoubleHold(
                    unit,
                    payload.skillCd(),
                    payload.skillOption1()
            );
            case ClientUnitLoadoutPayload.SKILL_HEAL -> new Heal(
                    unit,
                    payload.skillOption1(),
                    payload.skillCd(),
                    unitManager
            );
            case ClientUnitLoadoutPayload.SKILL_REACTIVE_SHIELD -> new ReactiveShield(
                    payload.skillCd(),
                    payload.skillOption1(),
                    unit,
                    unitManager
            );
            default -> null;
        };
    }
}
