package com.example.statemachine;

public enum State {
    S1("Apagado"),
    S2("Encendido");

    private final String label;

    State(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public State toggle() {
        return this == S1 ? S2 : S1;
    }
}
