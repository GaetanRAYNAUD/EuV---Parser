package fr.gaetanraynaud.euv.parser.io;

import fr.gaetanraynaud.euv.parser.Utils;

import java.io.IOException;
import java.nio.file.Files;
import java.util.stream.Stream;

public final class Ids {

    public static final int MAX_TOKEN_ID = 0x7FFF;

    public static final String[] NAMED_TOKENS = new String[MAX_TOKEN_ID + 1];

    static {
        try (Stream<String> lines = Files.lines(Utils.getFileFromResources("tokens.txt").toPath())) {
            lines.forEach(line -> {
                int spaceIndex = line.indexOf(' ');

                if (spaceIndex != -1) {
                    short id = Short.decode(line.substring(0, spaceIndex));
                    NAMED_TOKENS[id & 0xFFFF] = line.substring(spaceIndex + 1);
                }
            });
        } catch (IOException e) {
            throw new RuntimeException("Could not read tokens files.", e);
        }
    }
}
