package fr.gaetanraynaud.euv.parser;

import java.io.File;
import java.net.URL;

public final class Utils {

    private Utils() {}

    public static File getFileFromResources(String fileName) {
        URL resource = EuVParser.class.getClassLoader().getResource(fileName);

        if (resource == null) {
            throw new IllegalArgumentException("Unknown file : " + fileName);
        }

        return new File(resource.getFile());
    }
}
