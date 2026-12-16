package com.quizassistant_python.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.quizassistant_python.model.QuizQuestion;
import okhttp3.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class QuizService {

    private static final String API_KEY = System.getenv("GROQ_API_KEY");
    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String MODEL   = "llama-3.3-70b-versatile";
    private static final MediaType JSON = MediaType.get("application/json");

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .build();
    private final Gson gson = new Gson();

    /**
     * Génère n questions QCM sur le chapitre donné
     */
    public List<QuizQuestion> generateQuestions(String chapitre, int nombre) throws IOException {
        if (API_KEY == null || API_KEY.isBlank()) {
            throw new IOException("La variable d'environnement GROQ_API_KEY n'est pas définie.");
        }

        String prompt = """
                Génère exactement %d questions QCM sur le sujet suivant en Python : %s
                
                Réponds UNIQUEMENT avec un tableau JSON valide, sans texte avant ou après.
                Format strict :
                [
                  {
                    "question": "texte de la question",
                    "options": ["option A", "option B", "option C", "option D"],
                    "correctIndex": 0,
                    "explication": "explication courte"
                  }
                ]
                
                Règles :
                - correctIndex est l'index (0-3) de la bonne réponse dans options
                - Les questions doivent être variées et différentes à chaque fois
                - Niveau : intermédiaire
                - Langue : français
                """.formatted(nombre, chapitre);

        // ── Requête ──────────────────────────────────────────────────────
        JsonArray messages = new JsonArray();
        JsonObject msg = new JsonObject();
        msg.addProperty("role", "user");
        msg.addProperty("content", prompt);
        messages.add(msg);

        JsonObject body = new JsonObject();
        body.addProperty("model",       MODEL);
        body.addProperty("max_tokens",  2048);
        body.addProperty("temperature", 0.9); // haute pour varier les questions
        body.add("messages", messages);

        Request request = new Request.Builder()
                .url(API_URL)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .addHeader("Content-Type",  "application/json")
                .post(RequestBody.create(body.toString(), JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Erreur Groq : " + response.code()
                        + " — " + response.body().string());
            }

            // ── Parser la réponse ────────────────────────────────────────
            String responseBody = response.body().string();
            JsonObject json     = gson.fromJson(responseBody, JsonObject.class);
            String content      = json.getAsJsonArray("choices")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content").getAsString();

            // Nettoyer le JSON (enlever markdown si présent)
            content = content.replaceAll("```json", "")
                    .replaceAll("```", "")
                    .trim();

            // ── Convertir en QuizQuestion ────────────────────────────────
            JsonArray questionsJson = gson.fromJson(content, JsonArray.class);
            List<QuizQuestion> questions = new ArrayList<>();

            for (int i = 0; i < questionsJson.size(); i++) {
                JsonObject q = questionsJson.get(i).getAsJsonObject();

                List<String> options = new ArrayList<>();
                JsonArray opts = q.getAsJsonArray("options");
                for (int j = 0; j < opts.size(); j++) {
                    options.add(opts.get(j).getAsString());
                }

                questions.add(new QuizQuestion(
                        q.get("question").getAsString(),
                        options,
                        q.get("correctIndex").getAsInt(),
                        q.get("explication").getAsString(),
                        chapitre
                ));
            }

            return questions;
        }
    }
}