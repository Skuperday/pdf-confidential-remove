package org.example;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public final class FileScanner {
    private FileScanner() {
    }

    public static List<Path> listPdfFiles(Path dir) {
        try {
            return Files.list(dir)
                .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".pdf"))
                .collect(Collectors.toList());
        } catch (Exception e) {
            Console.logError("Не удалось прочитать папку с входными файлами: " + e.getMessage());
            return List.of();
        }
    }
}
