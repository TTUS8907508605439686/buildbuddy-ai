package com.titussmp.buildbuddy.server;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.level.ServerPlayer;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public final class BuildBuddyAiService {
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(12)).build();
    private static final String DEFAULT_URL = "https://buildbuddy-ai.YOUR-WORKERS-SUBDOMAIN.workers.dev";
    private BuildBuddyAiService() {}

    public static CompletableFuture<String> ask(ServerPlayer player, String message) {
        String url = System.getenv().getOrDefault("BUILDBUDDY_WORKER_URL", DEFAULT_URL).replaceAll("/+$", "");
        String key = System.getenv("BUILDBUDDY_API_KEY");
        if (key == null || key.isBlank()) {
            return CompletableFuture.completedFuture("BuildBuddy is not configured on this server yet. The server owner must set BUILDBUDDY_API_KEY and BUILDBUDDY_WORKER_URL.");
        }
        JsonObject body = new JsonObject();
        JsonArray messages = new JsonArray();
        JsonObject userMessage = new JsonObject();
        userMessage.addProperty("role", "user");
        userMessage.addProperty("content", message);
        messages.add(userMessage);
        body.add("messages", messages);
        body.addProperty("player", player.getGameProfile().getName());
        body.addProperty("dimension", player.level().dimension().location().toString());

        HttpRequest request = HttpRequest.newBuilder(URI.create(url + "/v1/chat"))
            .timeout(Duration.ofSeconds(45))
            .header("Authorization", "Bearer " + key)
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
            .build();

        return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString())
            .thenApply(response -> {
                if (response.statusCode() < 200 || response.statusCode() >= 300) {
                    return "BuildBuddy connection error: AI service returned HTTP " + response.statusCode() + ".";
                }
                try {
                    JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
                    return json.has("reply") ? json.get("reply").getAsString() : "The AI service returned an empty reply.";
                } catch (Exception exception) {
                    return "BuildBuddy connection error: the AI service returned an invalid response.";
                }
            })
            .exceptionally(error -> "BuildBuddy connection error: " + safeMessage(error));
    }

    private static String safeMessage(Throwable error) {
        Throwable cause = error.getCause() == null ? error : error.getCause();
        return cause.getMessage() == null ? "could not reach the AI service" : cause.getMessage();
    }
}
