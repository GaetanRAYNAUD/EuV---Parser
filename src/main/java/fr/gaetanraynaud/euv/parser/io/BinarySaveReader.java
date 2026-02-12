package fr.gaetanraynaud.euv.parser.io;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class BinarySaveReader {

    private static final Logger LOGGER = LoggerFactory.getLogger(BinarySaveReader.class);

    private final InputStream input;

    private final byte[] buffer;

    private final List<String> lookupTable;

    private int bufferPtr;

    private int bufferLimit;

    public BinarySaveReader(InputStream stream) {
        this(stream, List.of());
    }

    public BinarySaveReader(InputStream stream, List<String> lookupTable) {
        this.input = stream;
        this.lookupTable = lookupTable;
        this.buffer = new byte[65536];
        this.bufferPtr = 0;
        this.bufferLimit = 0;
    }

    public List<Object> parse() throws IOException {
        fillBuffer(1);

        List<Object> values = new ArrayList<>(1000);
        while (this.bufferLimit > this.bufferPtr || this.input.available() > 0) {
            if (this.bufferLimit - this.bufferPtr < 2) {
                try {
                    fillBuffer(2);
                } catch (IOException e) {
                    // Could be end of stream if fillBuffer throws unexpected end exception
                    // Or just check if bufferLimit - bufferPtr < 2 and break
                }

                if (this.bufferLimit - this.bufferPtr < 2) {
                    break;
                }
            }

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
                    value = readByte() != 0;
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
                    value = this.lookupTable.get(readByte() & 0xFF);
                    break;
                case LOOKUP_UINT_16:
                case LOOKUP_UINT_16_BIS:
                    value = this.lookupTable.get(readUnsignedShortLE());
                    break;
                case LOOKUP_UINT_24:
                    value = this.lookupTable.get((int) readBytesLE(3));
                    break;
                case CONST_0:
                    readLongLE(); // Consume 8 bytes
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

            // Ensure we have data for the next loop iteration check
            if (this.bufferLimit - this.bufferPtr == 0) {
                try {
                    fillBuffer(1);
                } catch (IOException e) {
                    break;
                }
            }
        }

        return values;
    }

    public String parseAsString() throws IOException {
        StringBuilder values = new StringBuilder(300_000_000);

        // Initial buffer fill
        try {
            fillBuffer(1);
        } catch (IOException e) {
            return "";
        }

        while (this.bufferLimit > this.bufferPtr || this.input.available() > 0) {
            if (this.bufferLimit - this.bufferPtr < 2) {
                try {
                    fillBuffer(2);
                } catch (IOException e) {
                    // End of stream likely
                }

                if (this.bufferLimit - this.bufferPtr < 2) {
                    break;
                }
            }

            short tokenId = readShortLE();

            JominiTokenType type = JominiTokenType.fromId(tokenId);

            switch (type) {
                case EQUALS:
                    values.append('=');
                    break;
                case OPEN_OBJECT:
                    values.append('{');
                    break;
                case CLOSE_OBJECT:
                    values.append('}');
                    break;
                case BOOLEAN:
                    values.append(readByte() != 0);
                    break;
                case INT_32:
                    values.append(readIntLE());
                    break;
                case UINT_32:
                    values.append(Integer.toUnsignedLong(readIntLE()));
                    break;
                case UINT_64:
                case INT_64:
                    values.append(readLongLE());
                    break;
                case FLOAT_32:
                    values.append(readFloatLE());
                    break;
                case FLOAT_64:
                    values.append(readDoubleLE());
                    break;
                case UNQUOTED_STRING:
                    readString(values);
                    break;
                case QUOTED_STRING:
                    values.append('"');
                    readString(values);
                    values.append('"');
                    break;
                case RGB:
                    break;
                case LOOKUP_UINT_8:
                case LOOKUP_UINT_8_BIS:
                    values.append(this.lookupTable.get(readByte() & 0xFF));
                    break;
                case LOOKUP_UINT_16:
                case LOOKUP_UINT_16_BIS:
                    values.append(this.lookupTable.get(readUnsignedShortLE()));
                    break;
                case LOOKUP_UINT_24:
                    values.append(this.lookupTable.get((int) readBytesLE(3)));
                    break;
                case CONST_0:
                    readLongLE();
                    values.append(0);
                    break;
                case INT_8_5:
                    values.append(readBytesLE(1));
                    break;
                case INT_16_5:
                    values.append(readBytesLE(2));
                    break;
                case INT_24_5:
                    values.append(readBytesLE(3));
                    break;
                case INT_32_5:
                    values.append(readBytesLE(4));
                    break;
                case INT_40_5:
                    values.append(readBytesLE(5));
                    break;
                case INT_48_5:
                    values.append(readBytesLE(6));
                    break;
                case INT_56_5:
                    values.append(readBytesLE(7));
                    break;
                case N_INT_8_5:
                    values.append(readNegativeBytesLE(1));
                    break;
                case N_INT_16_5:
                    values.append(readNegativeBytesLE(2));
                    break;
                case N_INT_24_5:
                    values.append(readNegativeBytesLE(3));
                    break;
                case N_INT_32_5:
                    values.append(readNegativeBytesLE(4));
                    break;
                case N_INT_40_5:
                    values.append(readNegativeBytesLE(5));
                    break;
                case N_INT_48_5:
                    values.append(readNegativeBytesLE(6));
                    break;
                case N_INT_56_5:
                    values.append(readNegativeBytesLE(7));
                    break;
                case UNKNOWN:
                default:
                    String value = Ids.NAMED_TOKENS[tokenId];

                    if (value == null) {
                        LOGGER.debug("Unknown token: {}", tokenId);
                        value = "0x" + String.format("%04x", tokenId).toUpperCase();
                    }
                    values.append(value);
                    break;
            }

            if (this.bufferLimit - this.bufferPtr == 0) {
                try {
                    fillBuffer(1);
                } catch (IOException e) {
                    break;
                }
            }
        }

        return values.toString();
    }

    private void fillBuffer(int required) throws IOException {
        if (this.bufferLimit - this.bufferPtr >= required) {
            return;
        }

        int remaining = this.bufferLimit - this.bufferPtr;
        if (remaining > 0) {
            System.arraycopy(this.buffer, this.bufferPtr, this.buffer, 0, remaining);
        }

        this.bufferPtr = 0;
        this.bufferLimit = remaining;

        while (this.bufferLimit < this.buffer.length) {
            int read = this.input.read(this.buffer, this.bufferLimit, this.buffer.length - this.bufferLimit);

            if (read == -1) {
                if (this.bufferLimit < required) {
                    throw new IOException("Unexpected end of stream");
                }
                break;
            }

            this.bufferLimit += read;
            if (this.bufferLimit >= required) {
                break;
            }
        }
    }

    private void checkAvailable(int required) throws IOException {
        if (this.bufferLimit - this.bufferPtr < required) {
            fillBuffer(required);
        }
    }

    public byte readByte() throws IOException {
        checkAvailable(1);
        return this.buffer[this.bufferPtr++];
    }

    public short readShortLE() throws IOException {
        checkAvailable(2);
        short val = (short) ((this.buffer[this.bufferPtr] & 0xFF) |
                             ((this.buffer[this.bufferPtr + 1] & 0xFF) << 8));
        this.bufferPtr += 2;
        return val;
    }

    public int readUnsignedShortLE() throws IOException {
        checkAvailable(2);
        int val = (this.buffer[this.bufferPtr] & 0xFF) |
                  ((this.buffer[this.bufferPtr + 1] & 0xFF) << 8);
        this.bufferPtr += 2;
        return val;
    }

    public int readIntLE() throws IOException {
        checkAvailable(4);
        int val = (this.buffer[this.bufferPtr] & 0xFF) |
                  ((this.buffer[this.bufferPtr + 1] & 0xFF) << 8) |
                  ((this.buffer[this.bufferPtr + 2] & 0xFF) << 16) |
                  ((this.buffer[this.bufferPtr + 3] & 0xFF) << 24);
        this.bufferPtr += 4;
        return val;
    }

    public void readString(StringBuilder sb) throws IOException {
        int length = readUnsignedShortLE();
        if (length == 0) {
            return;
        }

        checkAvailable(length);

        for (int i = 0; i < length; i++) {
            sb.append((char) (this.buffer[this.bufferPtr + i] & 0xFF));
        }

        this.bufferPtr += length;
    }

    public String readString() throws IOException {
        int length = readUnsignedShortLE();
        if (length == 0) {
            return "";
        }

        checkAvailable(length);

        String s = new String(this.buffer, this.bufferPtr, length, StandardCharsets.ISO_8859_1);
        this.bufferPtr += length;

        return s;
    }

    public long readLongLE() throws IOException {
        checkAvailable(8);
        long val = (this.buffer[this.bufferPtr] & 0xFFL) |
                   ((this.buffer[this.bufferPtr + 1] & 0xFFL) << 8) |
                   ((this.buffer[this.bufferPtr + 2] & 0xFFL) << 16) |
                   ((this.buffer[this.bufferPtr + 3] & 0xFFL) << 24) |
                   ((this.buffer[this.bufferPtr + 4] & 0xFFL) << 32) |
                   ((this.buffer[this.bufferPtr + 5] & 0xFFL) << 40) |
                   ((this.buffer[this.bufferPtr + 6] & 0xFFL) << 48) |
                   ((this.buffer[this.bufferPtr + 7] & 0xFFL) << 56);
        this.bufferPtr += 8;
        return val;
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
        checkAvailable(numberOfBytes);
        long result = 0;

        for (int i = 0; i < numberOfBytes; i++) {
            long byteVal = this.buffer[this.bufferPtr + i] & 0xFF;
            result |= (byteVal << (i * 8));
        }
        this.bufferPtr += numberOfBytes;

        return result;
    }
}
