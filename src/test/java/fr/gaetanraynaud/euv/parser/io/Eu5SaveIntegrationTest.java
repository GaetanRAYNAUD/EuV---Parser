package fr.gaetanraynaud.euv.parser.io;

import fr.gaetanraynaud.euv.parser.EuVParser;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

class Eu5SaveIntegrationTest {

    @Test
    void shouldParseRealSaveFile() {
        File saveFile = getFileFromResources("samples/sample_1.eu5");

        EuVParser parser = new EuVParser();

        try {
            String values = parser.parseSave(saveFile);
            assertThat(values.isEmpty()).isFalse();

            Files.writeString(saveFile.toPath().resolveSibling("test_1.txt"), values);

            // assertThat(parser.getGameDate()).isEqualTo("1337.1.1");
        } catch (IOException e) {
            fail(e.getMessage(), e);
        }
    }

    private File getFileFromResources(String fileName) {
        URL resource = EuVParser.class.getClassLoader().getResource(fileName);

        if (resource == null) {
            throw new IllegalArgumentException("Unknown file : " + fileName);
        }

        return new File(resource.getFile());
    }
}
