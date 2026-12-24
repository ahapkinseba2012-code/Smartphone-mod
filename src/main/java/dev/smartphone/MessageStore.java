package dev.smartphone;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Заготовки хранятся по одной на строку. */
final class MessageStore {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("smartphone-messages.txt");

    static List<String> load() throws IOException {
        if (!Files.exists(FILE)) return new ArrayList<>(List.of("Привет!", "Спасибо!", "Иду к тебе"));
        List<String> list = new ArrayList<>(Files.readAllLines(FILE, StandardCharsets.UTF_8));
        list.removeIf(String::isBlank);
        return list;
    }

    static void save(List<String> messages) throws IOException {
        Files.createDirectories(FILE.getParent());
        Files.write(FILE, messages, StandardCharsets.UTF_8);
    }
}
