package com.example.statemachine;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StateMachineTest {
    private final Path tempFile = Path.of("build", "test-state.txt");

    @AfterEach
    void cleanup() throws IOException {
        Files.deleteIfExists(tempFile);
    }

    @Test
    void shouldStartInS1WhenNoStateFileExists() throws IOException {
        Files.deleteIfExists(tempFile);
        StateStore store = new FileStateStore(tempFile);
        StateMachine machine = new StateMachine(store);

        assertEquals(State.S1, machine.getCurrentState());
        assertTrue(Files.exists(tempFile));
        assertEquals("S1", Files.readString(tempFile).trim());
    }

    @Test
    void shouldToggleStateOnPress() throws IOException {
        Files.deleteIfExists(tempFile);
        StateStore store = new FileStateStore(tempFile);
        StateMachine machine = new StateMachine(store);

        assertEquals(State.S2, machine.pressButton());
        assertEquals(State.S2, machine.getCurrentState());
        assertEquals("S2", Files.readString(tempFile).trim());

        assertEquals(State.S1, machine.pressButton());
        assertEquals(State.S1, machine.getCurrentState());
        assertEquals("S1", Files.readString(tempFile).trim());
    }
}
