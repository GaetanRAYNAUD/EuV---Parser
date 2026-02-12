package fr.gaetanraynaud.euv.parser;

import fr.gaetanraynaud.euv.parser.exception.InvalidSaveException;
import fr.gaetanraynaud.euv.parser.io.BinarySaveReader;
import fr.gaetanraynaud.euv.parser.io.StringLookupParser;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class EuVParser {

    public String parseSave(Path saveFile) throws IOException {
        return parseSave(saveFile.toFile());
    }

    public String parseSave(File saveFile) throws IOException {
        //Todo handle text save
        try (ZipFile zip = new ZipFile(saveFile)) {
            ZipEntry lookupEntry = zip.getEntry("string_lookup");
            if (lookupEntry == null) {
                throw new InvalidSaveException("No lookups file found");
            }

            List<String> lookups;
            try (InputStream is = new BufferedInputStream(zip.getInputStream(lookupEntry))) {
                lookups = new StringLookupParser().parse(is);
            }

            ZipEntry gamestateEntry = zip.getEntry("gamestate");
            if (gamestateEntry == null) {
                throw new InvalidSaveException("No gamestate file found");
            }

            try (InputStream is = new BufferedInputStream(zip.getInputStream(gamestateEntry))) {
                BinarySaveReader reader = new BinarySaveReader(is, lookups);
                return reader.parseAsString();
            }
        }
    }
}
