package cz.cvut.fel.pjv.ServerClient.Communication;

/**
 * Represents a network payload that can be converted to bytes.
 * <p>
 * Implementations use this interface to define packets sent between
 * the client and the server.
 */
public interface Payload {

     /**
      * Serializes this payload into a byte array.
      *
      * @return byte representation of the payload
      */
     byte[] toBytes();
}
