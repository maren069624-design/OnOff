package com.example.statemachine;

import java.io.IOException;
import java.nio.file.Path;

public class Main {
    private static final int DEFAULT_PORT = 8080;
    private static final String DEFAULT_STATE_FILE = "state.txt";

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        Path stateFile = Path.of(DEFAULT_STATE_FILE);

        if (args.length >= 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Puerto inválido. Usando " + DEFAULT_PORT);
            }
        }
        if (args.length >= 2) {
            stateFile = Path.of(args[1]);
        }

        try {
            StateStore store = new FileStateStore(stateFile);
            StateMachine machine = new StateMachine(store);
            try (HttpServerAdapter server = new HttpServerAdapter(machine, port)) {
                server.start();
                System.out.printf("State machine server started on port %d with state file %s%n", port, stateFile.toAbsolutePath());
                Thread.currentThread().join();
            }
        } catch (IOException e) {
            System.err.println("Error al iniciar la aplicación: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Servidor detenido.");
        }
    }
}
