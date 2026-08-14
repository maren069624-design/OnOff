package com.example.statemachine;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public class FileStateStore implements StateStore {
    private final Path filePath;

    public FileStateStore(Path filePath) {
        this.filePath = filePath;
    }

    @Override
    public Optional<State> load() throws IOException {
        if (Files.notExists(filePath)) {
            return Optional.empty();
        }
        String content = Files.readString(filePath, StandardCharsets.UTF_8).trim();
        if (content.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(State.valueOf(content));
    }

    @Override
    public void save(State state) throws IOException {
        Files.createDirectories(filePath.getParent() == null ? Path.of("") : filePath.getParent());
        Files.writeString(filePath, state.name(), StandardCharsets.UTF_8);
    }
}
