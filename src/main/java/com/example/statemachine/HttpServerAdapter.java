package com.example.statemachine;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

public class HttpServerAdapter implements AutoCloseable {
    private final HttpServer server;

    public HttpServerAdapter(StateMachine stateMachine, int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/state", new StateHandler(stateMachine));
        server.createContext("/press", new PressHandler(stateMachine));
        server.createContext("/health", new HealthHandler());
        server.setExecutor(Executors.newFixedThreadPool(2));
    }

    public void start() {
        server.start();
    }

    public int getPort() {
        return server.getAddress().getPort();
    }

    public void stop(int delaySeconds) {
        server.stop(delaySeconds);
    }

    @Override
    public void close() {
        stop(0);
    }

    private abstract static class BaseHandler implements HttpHandler {
        protected void sendJson(HttpExchange exchange, int statusCode, String payload) throws IOException {
            byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(statusCode, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }

        protected void sendText(HttpExchange exchange, int statusCode, String payload) throws IOException {
            byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
            exchange.sendResponseHeaders(statusCode, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    private static class StateHandler extends BaseHandler {
        private final StateMachine stateMachine;

        StateHandler(StateMachine stateMachine) {
            this.stateMachine = stateMachine;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendText(exchange, 405, "Method Not Allowed");
                return;
            }
            State state = stateMachine.getCurrentState();
            sendJson(exchange, 200, String.format("{\"state\":\"%s\",\"label\":\"%s\"}", state.name(), state.getLabel()));
        }
    }

    private static class PressHandler extends BaseHandler {
        private final StateMachine stateMachine;

        PressHandler(StateMachine stateMachine) {
            this.stateMachine = stateMachine;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendText(exchange, 405, "Method Not Allowed");
                return;
            }
            State state = stateMachine.pressButton();
            sendJson(exchange, 200, String.format("{\"state\":\"%s\",\"label\":\"%s\"}", state.name(), state.getLabel()));
        }
    }

    private static class HealthHandler extends BaseHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendText(exchange, 405, "Method Not Allowed");
                return;
            }
            sendText(exchange, 200, "OK");
        }
    }
}
