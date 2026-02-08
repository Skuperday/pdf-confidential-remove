package org.example;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class App {
    public void run(String[] args) {
        Path baseDir = BaseDirResolver.getBaseDir();
        Path configPath = baseDir.resolve("config.yaml");

        ConfigLoader loader = new ConfigLoader();
        ConfigProperties config = loader.load(configPath);
        if (config == null) {
            Console.logError("Конфиг не найден. Положите config.yaml рядом с exe.");
            Console.waitForExit();
            return;
        }

        Path inputDir = baseDir.resolve("data");
        if (!ensureDirectory(inputDir, "data")) {
            Console.waitForExit();
            return;
        }

        Path outputDir = baseDir.resolve("result");
        if (!ensureDirectory(outputDir, "result")) {
            Console.waitForExit();
            return;
        }

        List<Path> pdfFiles = FileScanner.listPdfFiles(inputDir);
        if (pdfFiles.isEmpty()) {
            Console.log("PDF-файлы не найдены в папке: " + inputDir.toAbsolutePath());
            Console.log("Положите PDF в папку data и запустите снова.");
            Console.waitForExit();
            return;
        }

        RedactionRules rules = RedactionRules.fromConfig(config);
        if (rules.isEmpty()) {
            Console.log("В конфиге не найдено правил для замены.");
            Console.waitForExit();
            return;
        }

        PdfRedactor redactor = new PdfRedactor();
        for (Path pdf : pdfFiles) {
            Path outputPath = outputDir.resolve(pdf.getFileName());
            try {
                redactor.redact(pdf, outputPath, rules);
                Console.log("Готово: " + pdf.getFileName() + " -> " + outputPath.toAbsolutePath());
            } catch (Exception e) {
                Console.logError("Ошибка обработки " + pdf.getFileName() + ": " + e.getMessage());
            }
        }

        Console.waitForExit();
    }

    private boolean ensureDirectory(Path dir, String label) {
        if (Files.isDirectory(dir)) {
            return true;
        }
        try {
            Files.createDirectories(dir);
            return true;
        } catch (Exception e) {
            Console.logError("Не удалось создать папку " + label + ": " + e.getMessage());
            return false;
        }
    }
}
