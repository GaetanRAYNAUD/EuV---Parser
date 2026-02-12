package fr.gaetanraynaud.euv.parser.io;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class StringLookupParser {

    public List<String> parse(InputStream inputStream) throws IOException {
        BinarySaveReader reader = new BinarySaveReader(inputStream);

        reader.readByte();
        int count = reader.readUnsignedShortLE();
        reader.readUnsignedShortLE();

        List<String> lookups = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            String value = reader.readString();
            lookups.add(value);
        }

        return lookups;
    }
}
