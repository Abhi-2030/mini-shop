package com.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class OrderService {
    static final HttpClient CLIENT = HttpClient.newHttpClient();

    public static void main(String[] args) throws IOException {
        String users = env("USER_URL", "http://localhost:8081");
        String products = env("PRODUCT_URL", "http://localhost:8082");
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/orders", ex -> {
            try {
                send(ex, 200, "application/json",
                    "{\"users\":" + get(users + "/users")
                    + ",\"products\":" + get(products + "/products") + "}");
            } catch (Exception e) {
                send(ex, 503, "application/json", "{\"error\":\"A backend service is unavailable\"}");
            }
        });

        server.createContext("/", ex -> send(ex, 200, "text/html", """
            <!doctype html><title>Mini Shop</title>
            <body style="font-family:sans-serif;max-width:40rem;margin:2rem auto">
            <h1>Mini Shop</h1><pre id="out">Loading...</pre>
            <script>
            fetch('/orders').then(r => r.json())
              .then(d => out.textContent = JSON.stringify(d, null, 2));
            </script>
            """));

        server.start();
        System.out.println("order-service running on port 8080");
    }

    static String env(String key, String fallback) {
        return System.getenv().getOrDefault(key, fallback);
    }

    static String get(String url) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(3)).build();
        HttpResponse<String> res = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) throw new IOException("Bad status from " + url);
        return res.body();
    }

    static void send(HttpExchange ex, int status, String type, String text) throws IOException {
        byte[] body = text.getBytes();
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(status, body.length);
        ex.getResponseBody().write(body);
        ex.close();
    }
}
