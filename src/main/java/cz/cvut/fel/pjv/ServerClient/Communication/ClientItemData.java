package cz.cvut.fel.pjv.ServerClient.Communication;

import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;

public record ClientItemData(ItemType item, int Id) implements Payload {
    public static final int PACKET_TYPE = 15;
    private static final Logger log = LoggerFactory.getLogger(ClientItemData.class);

    public static ClientItemData snapshot(ItemType item, GameUnit owner) {
        return new ClientItemData(item, owner.getId());
    }



    public byte[] toBytes() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);

        try {
            dos.writeInt(PACKET_TYPE);
            dos.writeUTF(item.getCodeName());
            dos.writeInt(Id);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return baos.toByteArray();
    }


    public static ClientItemData fromBytes(byte[] raw, int length) {
        ByteArrayInputStream bais = new ByteArrayInputStream(raw, 0, length);
        DataInputStream dis = new DataInputStream(bais);
        ClientItemData itemData = null;

        int packetType = 0;
        try {
            packetType = dis.readInt();
            if (packetType != PACKET_TYPE) {
                throw new IllegalArgumentException("Unexpected packet type: " + packetType);
            }
            String code = dis.readUTF();
            ItemType type = ItemType.fromCodeName(code);
            int Id = dis.readInt();
            itemData = new ClientItemData(type, Id);
        } catch (IOException e) {
            log.error("Data corrupted, Skipping\n");
        }
        return itemData;
    }
}
