package fr.gaetanraynaud.euv.parser.io;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class BinarySaveReader {

    private static final Logger LOGGER = LoggerFactory.getLogger(BinarySaveReader.class);

    private final DataInputStream input;

    private final List<String> lookupTable;

    public BinarySaveReader(InputStream stream) {
        this(stream, List.of());
    }

    public BinarySaveReader(InputStream stream, List<String> lookupTable) {
        this.input = new DataInputStream(stream);
        this.lookupTable = lookupTable;
    }

    public List<Object> parse() throws IOException {
        List<Object> values = new ArrayList<>(1000);
        while (this.input.available() > 0) {
            short tokenId = readShortLE();

            JominiTokenType type = JominiTokenType.fromId(tokenId);
            Object value = null;

            switch (type) {
                case EQUALS:
                    break;
                case OPEN_OBJECT:
                    break;
                case CLOSE_OBJECT:
                    break;
                case BOOLEAN:
                    value = this.input.readByte() != 0;
                    break;
                case INT_32:
                    value = readIntLE();
                    break;
                case UINT_32:
                    value = Integer.toUnsignedLong(readIntLE());
                    break;
                case UINT_64:
                case INT_64:
                    value = readLongLE();
                    break;
                case FLOAT_32:
                    value = readFloatLE();
                    break;
                case FLOAT_64:
                    value = readDoubleLE();
                    break;
                case UNQUOTED_STRING:
                    value = readString();
                    break;
                case QUOTED_STRING:
                    value = '"' + readString() + '"';
                    break;
                case RGB:
                    break;
                case LOOKUP_UINT_8:
                case LOOKUP_UINT_8_BIS:
                    value = this.lookupTable.get(this.input.readByte() & 0xFF);
                    break;
                case LOOKUP_UINT_16:
                case LOOKUP_UINT_16_BIS:
                    value = this.lookupTable.get(readUnsignedShortLE());
                    break;
                case LOOKUP_UINT_24:
                    value = this.lookupTable.get((int) readBytesLE(3));
                    break;
                case CONST_0:
                    readLongLE();
                    value = 0;
                    break;
                case INT_8_5:
                    value = readBytesLE(1);
                    break;
                case INT_16_5:
                    value = readBytesLE(2);
                    break;
                case INT_24_5:
                    value = readBytesLE(3);
                    break;
                case INT_32_5:
                    value = readBytesLE(4);
                    break;
                case INT_40_5:
                    value = readBytesLE(5);
                    break;
                case INT_48_5:
                    value = readBytesLE(6);
                    break;
                case INT_56_5:
                    value = readBytesLE(7);
                    break;
                case N_INT_8_5:
                    value = readNegativeBytesLE(1);
                    break;
                case N_INT_16_5:
                    value = readNegativeBytesLE(2);
                    break;
                case N_INT_24_5:
                    value = readNegativeBytesLE(3);
                    break;
                case N_INT_32_5:
                    value = readNegativeBytesLE(4);
                    break;
                case N_INT_40_5:
                    value = readNegativeBytesLE(5);
                    break;
                case N_INT_48_5:
                    value = readNegativeBytesLE(6);
                    break;
                case N_INT_56_5:
                    value = readNegativeBytesLE(7);
                    break;
                case UNKNOWN:
                default:
                    LOGGER.debug("Unknown token: {}", tokenId);
                    break;
            }

            values.add(value);
        }

        return values;
    }

    public String parseAsString() throws IOException {
        StringBuilder values = new StringBuilder();
        while (this.input.available() > 0) {
            short tokenId = readShortLE();

            JominiTokenType type = JominiTokenType.fromId(tokenId);
            Object value = null;

            switch (type) {
                case EQUALS:
                    value = '=';
                    break;
                case OPEN_OBJECT:
                    value = '{';
                    break;
                case CLOSE_OBJECT:
                    value = '}';
                    break;
                case BOOLEAN:
                    value = this.input.readByte() != 0;
                    break;
                case INT_32:
                    value = readIntLE();
                    break;
                case UINT_32:
                    value = Integer.toUnsignedLong(readIntLE());
                    break;
                case UINT_64:
                case INT_64:
                    value = readLongLE();
                    break;
                case FLOAT_32:
                    value = readFloatLE();
                    break;
                case FLOAT_64:
                    value = readDoubleLE();
                    break;
                case UNQUOTED_STRING:
                    value = readString();
                    break;
                case QUOTED_STRING:
                    value = '"' + readString() + '"';
                    break;
                case RGB:
                    break;
                case LOOKUP_UINT_8:
                case LOOKUP_UINT_8_BIS:
                    value = this.lookupTable.get(this.input.readByte() & 0xFF);
                    break;
                case LOOKUP_UINT_16:
                case LOOKUP_UINT_16_BIS:
                    value = this.lookupTable.get(readUnsignedShortLE());
                    break;
                case LOOKUP_UINT_24:
                    value = this.lookupTable.get((int) readBytesLE(3));
                    break;
                case CONST_0:
                    readLongLE();
                    value = 0;
                    break;
                case INT_8_5:
                    value = readBytesLE(1);
                    break;
                case INT_16_5:
                    value = readBytesLE(2);
                    break;
                case INT_24_5:
                    value = readBytesLE(3);
                    break;
                case INT_32_5:
                    value = readBytesLE(4);
                    break;
                case INT_40_5:
                    value = readBytesLE(5);
                    break;
                case INT_48_5:
                    value = readBytesLE(6);
                    break;
                case INT_56_5:
                    value = readBytesLE(7);
                    break;
                case N_INT_8_5:
                    value = readNegativeBytesLE(1);
                    break;
                case N_INT_16_5:
                    value = readNegativeBytesLE(2);
                    break;
                case N_INT_24_5:
                    value = readNegativeBytesLE(3);
                    break;
                case N_INT_32_5:
                    value = readNegativeBytesLE(4);
                    break;
                case N_INT_40_5:
                    value = readNegativeBytesLE(5);
                    break;
                case N_INT_48_5:
                    value = readNegativeBytesLE(6);
                    break;
                case N_INT_56_5:
                    value = readNegativeBytesLE(7);
                    break;
                case UNKNOWN:
                default:
                    value = Ids.IDS.get(tokenId);

                    if (value == null) {
                        LOGGER.debug("Unknown token: {}", tokenId);
                        value = "0x" + String.format("%04x", tokenId).toUpperCase();
                    }
                    break;
            }

            values.append(value);
        }

        return values.toString();
    }

    public byte readByte() throws IOException {
        return this.input.readByte();
    }

    public short readShortLE() throws IOException {
        byte[] bytes = new byte[2];
        this.input.readFully(bytes);
        return (short) ((bytes[0] & 0xFF) | ((bytes[1] & 0xFF) << 8));
    }

    public int readUnsignedShortLE() throws IOException {
        byte[] bytes = new byte[2];
        input.readFully(bytes);
        return (bytes[0] & 0xFF) | ((bytes[1] & 0xFF) << 8);
    }

    public int readIntLE() throws IOException {
        byte[] bytes = new byte[4];
        this.input.readFully(bytes);
        return ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).getInt();
    }

    public String readString() throws IOException {
        int length = readUnsignedShortLE();
        byte[] bytes = new byte[length];
        this.input.readFully(bytes);
        return new String(bytes, StandardCharsets.ISO_8859_1);
    }

    public int readLongLE() throws IOException {
        byte[] bytes = new byte[8];
        this.input.readFully(bytes);
        return ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).getInt();
    }

    public float readFloatLE() throws IOException {
        return Float.intBitsToFloat(readIntLE());
    }

    public double readDoubleLE() throws IOException {
        return Double.longBitsToDouble(readLongLE());
    }

    public long readNegativeBytesLE(int numberOfBytes) throws IOException {
        return -readBytesLE(numberOfBytes);
    }

    public long readBytesLE(int numberOfBytes) throws IOException {
        long result = 0;

        for (int i = 0; i < numberOfBytes; i++) {
            long byteVal = this.input.readByte() & 0xFF;
            result |= (byteVal << (i * 8));
        }

        return result;
    }
}
