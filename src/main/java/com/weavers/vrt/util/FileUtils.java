package com.weavers.vrt.util;
//package com.yourcompany.vrt.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileUtils {

    public static void createDirectoriesIfNeeded(File file) {
        Path parent = file.toPath().getParent();
        if (parent != null) {
            try {
                Files.createDirectories(parent);
            } catch (IOException e) {
                throw new RuntimeException("Failed to create dir for: " + file, e);
            }
        }
    }
}