package fr.gaetanraynaud.euv.parser.io;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class BinarySaveReaderTest {

    @Test
    void shouldReadMixedPrimitives() throws IOException {
        // Prepare data:
        // byte: 1
        // short: 0x0201 (513)
        // int: 0x04030201 (67305985)
        // long: 0x0807060504030201
        byte[] data = new byte[] {
                1,
                0x01, 0x02,
                0x01, 0x02, 0x03, 0x04,
                0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08
        };

        BinarySaveReader reader = new BinarySaveReader(new ByteArrayInputStream(data));

        assertThat(reader.readByte()).isEqualTo((byte) 1);
        assertThat(reader.readShortLE()).isEqualTo((short) 0x0201);
        assertThat(reader.readIntLE()).isEqualTo(0x04030201);
        assertThat(reader.readLongLE()).isEqualTo(0x0807060504030201L);
    }

    @Test
    void shouldReadFloatsAndDoubles() throws IOException {
        // float: 1.5f -> 0x3FC00000 -> 00 00 C0 3F
        // double: 1.5d -> 0x3FF8000000000000 -> 00 00 00 00 00 00 F8 3F
        byte[] data = new byte[] {
                0x00, 0x00, (byte) 0xC0, 0x3F,
                0x00, 0x00, 0x00, 0x00, 0x00, 0x00, (byte) 0xF8, 0x3F
        };

        BinarySaveReader reader = new BinarySaveReader(new ByteArrayInputStream(data));

        assertThat(reader.readFloatLE()).isEqualTo(1.5f);
        assertThat(reader.readDoubleLE()).isEqualTo(1.5d);
    }

    @Test
    void shouldReadStrings() throws IOException {
        // length (short), bytes...
        // "AB" -> 02 00 41 42
        byte[] data = new byte[] {
                0x02, 0x00, 0x41, 0x42
        };

        BinarySaveReader reader = new BinarySaveReader(new ByteArrayInputStream(data));
        assertThat(reader.readString()).isEqualTo("AB");
    }
}
