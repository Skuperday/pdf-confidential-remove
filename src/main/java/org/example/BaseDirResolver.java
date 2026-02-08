package org.example;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class BaseDirResolver {
    private BaseDirResolver() {
    }

    public static Path getBaseDir() {
        try {
            URI uri = BaseDirResolver.class.getProtectionDomain().getCodeSource().getLocation().toURI();
            Path path = Paths.get(uri);
            if (Files.isRegularFile(path)) {
                return path.getParent();
            }
            if (Files.isDirectory(path)) {
                return path;
            }
        } catch (Exception ignored) {
        }
        return Paths.get(System.getProperty("user.dir"));
    }
}
