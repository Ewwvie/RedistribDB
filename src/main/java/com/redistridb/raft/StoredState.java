package com.redistridb.raft;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
public class StoredState {
    private final Path stateFile;
    public StoredState(Path stateFile) {
        this.stateFile = stateFile;
    }

    public PersistentState load() throws IOException {
        if (!Files.exists(stateFile)) {
            return new PersistentState(0, null);
        }
        Properties properties = new Properties();

        try (InputStream input = Files.newInputStream(stateFile)) {
            properties.load(input);
        }

        long currentTerm =
                Long.parseLong(properties.getProperty("currentTerm"));

        String votedForValue = properties.getProperty("votedFor", "");

        Integer votedFor = votedForValue.isEmpty()
                ? null
                : Integer.parseInt(votedForValue);

        return new PersistentState(currentTerm, votedFor);
    }

    public void save(long currentTerm, Integer votedFor)
            throws IOException {
        Properties properties = new Properties();

        properties.setProperty("currentTerm", String.valueOf(currentTerm));
        properties.setProperty(
                "votedFor",
                votedFor == null ? "" : String.valueOf(votedFor)
        );

        Path parent = stateFile.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Path temporaryFile = Files.createTempFile(
                parent, "raft-state-", ".tmp"
        );

        try {
            try (OutputStream output = Files.newOutputStream(temporaryFile)) {
                properties.store(output, "RedistribDB Raft State");
            }
            try {
                Files.move(
                        temporaryFile,
                        stateFile,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );
            } catch (IOException exception) {
                Files.move(
                        temporaryFile,
                        stateFile,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }
    public record PersistentState(long currentTerm, Integer votedFor) {
    }
}
