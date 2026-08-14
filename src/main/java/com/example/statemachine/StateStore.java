package com.example.statemachine;

import java.io.IOException;
import java.util.Optional;

public interface StateStore {
    Optional<State> load() throws IOException;

    void save(State state) throws IOException;
}
