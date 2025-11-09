package com.dejaivu.app.ai;

import com.dejaivu.app.BuildConfig;
import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class GeminiClient {
    private static final String MODEL = "gemini-2.5-flash-lite"; // supported alias for v1beta
    private static final String ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/" + MODEL + ":generateContent?key=";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient http;
    private final Gson gson;
    private final String apiKey;

    public GeminiClient() {
        this.http = new OkHttpClient();
        this.gson = new Gson();
        this.apiKey = BuildConfig.GEMINI_API_KEY != null ? BuildConfig.GEMINI_API_KEY : "";
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isEmpty();
    }

    public String generateText(String prompt) throws Exception {
        if (!isConfigured()) {
            throw new IllegalStateException("Gemini API key missing. Set GEMINI_API_KEY in gradle.properties or local.properties.");
        }
        GenerateContentRequest body = new GenerateContentRequest(prompt);
        String json = gson.toJson(body);
        Request req = new Request.Builder()
                .url(ENDPOINT + apiKey)
                .post(RequestBody.create(json, JSON))
                .build();
        try (Response resp = http.newCall(req).execute()) {
            if (!resp.isSuccessful()) {
                throw new RuntimeException("Gemini HTTP " + resp.code() + ": " + (resp.body() != null ? resp.body().string() : ""));
            }
            String respJson = resp.body() != null ? resp.body().string() : "";
            GenerateContentResponse out = gson.fromJson(respJson, GenerateContentResponse.class);
            if (out == null || out.candidates == null || out.candidates.length == 0) {
                throw new RuntimeException("Empty Gemini response");
            }
            // concatenate parts text
            StringBuilder sb = new StringBuilder();
            if (out.candidates[0].content != null && out.candidates[0].content.parts != null) {
                for (Part p : out.candidates[0].content.parts) {
                    if (p.text != null) sb.append(p.text);
                }
            }
            return sb.toString().trim();
        }
    }

    // Request/Response models (minimal)
    static class GenerateContentRequest {
        final Content[] contents;
        GenerateContentRequest(String prompt) {
            this.contents = new Content[]{ new Content(new Part[]{ new Part(prompt) }) };
        }
    }
    static class Content { final Part[] parts; Content(Part[] parts){ this.parts = parts; } }
    static class Part { @SerializedName("text") String text; Part(String t){ this.text = t; } }

    static class GenerateContentResponse { Candidate[] candidates; }
    static class Candidate { Content content; }
}
