package org.example;

import org.yaml.snakeyaml.Yaml;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigLoader {
    public ConfigProperties load(Path configPath) {
        if (configPath == null || !Files.exists(configPath)) {
            Console.logError("Не удалось прочитать config.yaml: путь " + configPath + " не найден");
            return null;
        }

        Yaml yaml = new Yaml();
        try (InputStreamReader reader = new InputStreamReader(Files.newInputStream(configPath), StandardCharsets.UTF_8)) {
            return yaml.loadAs(reader, ConfigProperties.class);
        } catch (Exception e) {
            Console.logError("Не удалось прочитать config.yaml: " + e.getMessage());
            return null;
        }
    }
}
