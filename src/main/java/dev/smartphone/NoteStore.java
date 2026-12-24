package dev.smartphone;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Каждая заметка хранится в отдельном файле. */
final class NoteStore {
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir();
    private static final Path DIR = CONFIG.resolve("smartphone-notes");

    static List<Path> list() throws IOException {
        Files.createDirectories(DIR);
        Path old = CONFIG.resolve("smartphone-note.txt"); // заметка из версии 0.2.0
        if (Files.exists(old)) Files.move(old, create());
        try (Stream<Path> files = Files.list(DIR)) {
            return files.filter(p -> p.toString().endsWith(".txt"))
                    .sorted(Comparator.comparing((Path p) -> p.getFileName().toString()).reversed())
                    .toList();
        }
    }

    static Path create() {
        return DIR.resolve(System.currentTimeMillis() + ".txt");
    }
}
