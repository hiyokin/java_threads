package io;

import game.GameState;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SaveGameService {
    private final Path baseDir;

    public SaveGameService() {
        this(Paths.get("saves"));
    }

    public SaveGameService(Path baseDir) {
        this.baseDir = baseDir;
    }

    public void save(String userName, String saveName, GameState state) throws IOException {
        Path dir = resolveUserDir(userName);
        Files.createDirectories(dir);
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(dir.resolve(safeName(saveName) + ".sav")))) {
            out.writeObject(state);
        }
    }

    public GameState load(String userName, String saveName) throws IOException, ClassNotFoundException {
        Path file = resolveUserDir(userName).resolve(safeName(saveName) + ".sav");
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            return (GameState) in.readObject();
        }
    }

    public List<String> listSaves(String userName) throws IOException {
        Path dir = resolveUserDir(userName);
        if (!Files.exists(dir)) return List.of();
        try (var stream = Files.list(dir)) {
            return stream
                    .filter(p -> p.getFileName().toString().endsWith(".sav"))
                    .map(p -> p.getFileName().toString().replaceFirst("\\.sav$", ""))
                    .sorted()
                    .collect(Collectors.toCollection(ArrayList::new));
        }
    }

    private Path resolveUserDir(String userName) {
        return baseDir.resolve(safeName(userName));
    }

    private String safeName(String input) {
        return (input == null || input.isBlank()) ? "default" : input.trim().replaceAll("[^a-zA-Zа-яА-Я0-9._-]", "_");
    }
}
