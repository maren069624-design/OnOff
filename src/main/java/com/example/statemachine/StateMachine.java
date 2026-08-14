package com.example.statemachine;

import java.io.IOException;
import java.util.Objects;

public class StateMachine {
    private State currentState;
    private final StateStore store;

    public StateMachine(StateStore store) throws IOException {
        this.store = Objects.requireNonNull(store, "store must not be null");
        this.currentState = store.load().orElse(State.S1);
        store.save(this.currentState);
    }

    public synchronized State getCurrentState() {
        return currentState;
    }

    public synchronized State pressButton() throws IOException {
        currentState = currentState.toggle();
        store.save(currentState);
        return currentState;
    }
}
