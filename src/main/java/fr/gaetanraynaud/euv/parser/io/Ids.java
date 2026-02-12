package fr.gaetanraynaud.euv.parser.io;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class Ids {

    public static final Map<Short, String> IDS;

    static {
        Map<Short, String> ids = HashMap.newHashMap(10_000);
        ids.put((short) 0x09DE, "metadata");
        ids.put((short) 0x05C1, "ironman");
        ids.put((short) 0x06B5, "date");
        ids.put((short) 0x096E, "playthrough_id");

        IDS = Collections.unmodifiableMap(ids);
    }
}
