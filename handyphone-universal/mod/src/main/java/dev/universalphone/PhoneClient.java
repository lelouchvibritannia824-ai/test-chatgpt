package dev.universalphone;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import com.google.gson.*;

public final class PhoneClient {
    // Change to your own TLS-enabled service URL for internet use.
    public static final String DEFAULT_SERVER = "ws://localhost:8787";
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static volatile WebSocket socket;
    private static volatile String username;
    private static final List<String> inbox = new CopyOnWriteArrayList<>();

    private PhoneClient() {}

    public static void connect(String user, String password, Consumer<String> callback) {
        username = user;
        HTTP.newWebSocketBuilder().buildAsync(URI.create(DEFAULT_SERVER), new WebSocket.Listener() {
            private final StringBuilder fragments = new StringBuilder();
            @Override public void onOpen(WebSocket ws) {
                socket = ws;
                JsonObject auth = new JsonObject();
                auth.addProperty("type", "auth");
                auth.addProperty("username", user);
                auth.addProperty("password", password);
                ws.sendText(auth.toString(), true);
                callback.accept("Connecting to " + DEFAULT_SERVER + " as " + user + "...");
                ws.request(1);
            }
            @Override public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
                fragments.append(data);
                if (last) {
                    try {
                        JsonObject packet = JsonParser.parseString(fragments.toString()).getAsJsonObject();
                        String type = packet.has("type") ? packet.get("type").getAsString() : "";
                        if ("message".equals(type)) {
                            String line = packet.get("from").getAsString() + ": " + packet.get("body").getAsString();
                            inbox.add(line);
                            callback.accept("New message from " + packet.get("from").getAsString());
                        } else if (packet.has("text")) callback.accept(packet.get("text").getAsString());
                    } catch (Exception ignored) { callback.accept("Received an unreadable service response."); }
                    fragments.setLength(0);
                }
                ws.request(1);
                return CompletableFuture.completedFuture(null);
            }
            @Override public void onError(WebSocket ws, Throwable error) {
                callback.accept("Connection error: " + error.getMessage());
            }
        }).exceptionally(error -> { callback.accept("Could not connect: " + error.getMessage()); return null; });
    }

    public static void sendMessage(String to, String body, Consumer<String> callback) {
        WebSocket ws = socket;
        if (ws == null) { callback.accept("Not connected. Use /phone connect first."); return; }
        JsonObject packet = new JsonObject();
        packet.addProperty("type", "message");
        packet.addProperty("to", to);
        packet.addProperty("body", body);
        ws.sendText(packet.toString(), true).thenRun(() -> callback.accept("Message sent to " + to + "."));
    }

    public static void printInbox(Consumer<String> callback) {
        if (inbox.isEmpty()) { callback.accept("Inbox is empty."); return; }
        inbox.forEach(callback);
    }

    public static void disconnect() {
        WebSocket ws = socket;
        socket = null;
        username = null;
        if (ws != null) ws.sendClose(WebSocket.NORMAL_CLOSURE, "bye");
    }
}
