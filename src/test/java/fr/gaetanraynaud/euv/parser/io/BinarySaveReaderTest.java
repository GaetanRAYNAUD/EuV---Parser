package fr.gaetanraynaud.euv.parser.io;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

public class BinarySaveReaderTest {

    @Test
    void shouldReadIntLittleEndian() throws IOException {
        byte[] data = new byte[] { 0x2A, 0x00, 0x00, 0x00 }; //42

        BinarySaveReader reader = new BinarySaveReader(new ByteArrayInputStream(data));

        int result = reader.readIntLE();

        assertThat(result).isEqualTo(42);
    }

    @Test
    void shouldReadParadoxString() throws IOException {
        byte[] data = new byte[] { 0x03, 0x00, 0x45, 0x55, 0x35 }; //EU5

        BinarySaveReader reader = new BinarySaveReader(new ByteArrayInputStream(data));

        String result = reader.readString();

        assertThat(result).isEqualTo("EU5");
    }

    @Test
    void shouldReadTokenStream() throws IOException {
        byte[] data = new byte[] {
                0x03, 0x00,              // OPEN_OBJECT
                0x0C, 0x00,              // INT_32
                0x64, 0x00, 0x00, 0x00   // Value 100
        };

        BinarySaveReader reader = new BinarySaveReader(new ByteArrayInputStream(data));

        // Token t1 = reader.readToken();
        // assertThat(t1.getType()).isEqualTo(JominiTokenType.OPEN_OBJECT);
    }
}
