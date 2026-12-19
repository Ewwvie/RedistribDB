package com.redistridb.raft;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
class StoredStateTest {

    @TempDir
    Path tempDir;

    @Test
    void newStoreShouldReturnDefaultState() throws IOException {
        StoredState store =
                new StoredState(tempDir.resolve("state.properties"));

        StoredState.PersistentState state = store.load();

        assertEquals(0, state.currentTerm());
        assertNull(state.votedFor());
    }

    @Test
    void shouldSaveAndLoadRaftState() throws IOException {
        StoredState store =
                new StoredState(tempDir.resolve("state.properties"));

        store.save(5, 2);

        StoredState.PersistentState state = store.load();

        assertEquals(5, state.currentTerm());
        assertEquals(2, state.votedFor());
    }

    @Test
    void shouldPersistNullVote() throws IOException {
        StoredState store =
                new StoredState(tempDir.resolve("state.properties"));

        store.save(3, null);

        StoredState.PersistentState state = store.load();

        assertEquals(3, state.currentTerm());
        assertNull(state.votedFor());
    }
}