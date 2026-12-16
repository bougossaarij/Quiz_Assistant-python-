package com.quizassistant_python.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import okhttp3.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class ChatService {

    private static final String API_KEY = System.getenv("GROQ_API_KEY");
    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String MODEL = "llama-3.3-70b-versatile"; // ✅ modèle actuel Groq // gratuit et rapide
    private static final MediaType JSON = MediaType.get("application/json");

    private final OkHttpClient client = new OkHttpClient();
    private final Gson gson           = new Gson();

    public String sendMessage(List<Map<String, String>> history, String subject) throws IOException {
        if (API_KEY == null || API_KEY.isBlank()) {
            throw new IOException("La variable d'environnement GROQ_API_KEY n'est pas définie.");
        }

        // ── Messages ─────────────────────────────────────────────────────
        JsonArray messages = new JsonArray();

        // System prompt
        JsonObject systemMsg = new JsonObject();
        systemMsg.addProperty("role", "system");
        systemMsg.addProperty("content",
                "Tu es un assistant pédagogique spécialisé en Python. " +
                        "Tu aides les étudiants à comprendre : " + subject + ". " +
                        "Réponds toujours en français, de façon claire et pédagogique. " +
                        "Utilise des exemples de code Python quand c'est utile."
        );
        messages.add(systemMsg);

        // Historique
        for (Map<String, String> msg : history) {
            JsonObject m = new JsonObject();
            m.addProperty("role",    msg.get("role"));
            m.addProperty("content", msg.get("content"));
            messages.add(m);
        }

        // ── Corps requête ────────────────────────────────────────────────
        JsonObject body = new JsonObject();
        body.addProperty("model",       MODEL);
        body.addProperty("max_tokens",  1024);
        body.addProperty("temperature", 0.7);
        body.add("messages", messages);

        // ── Requête HTTP ─────────────────────────────────────────────────
        Request request = new Request.Builder()
                .url(API_URL)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .addHeader("Content-Type",  "application/json")
                .post(RequestBody.create(body.toString(), JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Erreur API Groq : " + response.code()
                        + " — " + response.body().string());
            }

            // ── Parser la réponse ────────────────────────────────────────
            JsonObject json = gson.fromJson(response.body().string(), JsonObject.class);
            return json.getAsJsonArray("choices")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content").getAsString();
        }
    }
}