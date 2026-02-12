package fr.gaetanraynaud.euv.parser.io;

import fr.gaetanraynaud.euv.parser.EuVParser;
import fr.gaetanraynaud.euv.parser.Utils;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

class Eu5SaveIntegrationTest {

    @Test
    void shouldParseRealSaveFile() {
        File saveFile = Utils.getFileFromResources("samples/sample_1.eu5");

        EuVParser parser = new EuVParser();

        try {
            String values = parser.parseSave(saveFile);
            assertThat(values.isEmpty()).isFalse();

            // assertThat(parser.getGameDate()).isEqualTo("1337.1.1");
        } catch (IOException e) {
            fail(e.getMessage(), e);
        }
    }
}
