package com.tasknova.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

@Service
public class AIService {

    @Value("${openai.api.key}")
    private String apiKey;

    private static final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";

    // ─── Public AI Methods ────────────────────────────────────────────────────

    public String generateTaskDescription(String title) throws Exception {
        String prompt = "Generate a professional and detailed task description for a software project task titled: \"" + title + "\". Keep it under 3 sentences.";
        return callOpenAI(prompt);
    }

    public String suggestPriority(String title) throws Exception {
        String prompt = "Based on this task title: \"" + title + "\", suggest the priority level: HIGH, MEDIUM, or LOW. Respond with only the priority word and a one-line reason.";
        return callOpenAI(prompt);
    }

    public String estimateDeadline(String title) throws Exception {
        String prompt = "For a software project task titled: \"" + title + "\", estimate a realistic deadline in days from today. Respond as: 'Estimated: X days - reason'.";
        return callOpenAI(prompt);
    }

    public String generateDailySummary(String userName, int completed, int inProgress, int todo) throws Exception {
        String prompt = String.format(
            "Generate an encouraging daily work summary for %s who has: %d completed tasks, %d in-progress tasks, and %d todo tasks today. Keep it professional and motivating in 2-3 sentences.",
            userName, completed, inProgress, todo
        );
        return callOpenAI(prompt);
    }

    // ─── Core OpenAI Call ─────────────────────────────────────────────────────

    private String callOpenAI(String prompt) throws Exception {

        // If API key is "mock", return mock response
        if ("mock".equalsIgnoreCase(apiKey)) {
            return getMockResponse(prompt);
        }

        URL url = new URL(OPENAI_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Authorization", "Bearer " + apiKey);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(30000);

        // Escape prompt for JSON
        String escapedPrompt = prompt.replace("\"", "\\\"").replace("\n", "\\n");

        String body = """
                {
                  "model": "gpt-4o-mini",
                  "messages": [
                    {"role": "system", "content": "You are a smart AI assistant for a task management system called TaskNova."},
                    {"role": "user", "content": "%s"}
                  ],
                  "max_tokens": 200,
                  "temperature": 0.7
                }
                """.formatted(escapedPrompt);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.getBytes());
        }

        int responseCode = conn.getResponseCode();

        InputStream is = responseCode == 200
                ? conn.getInputStream()
                : conn.getErrorStream();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }

            if (responseCode != 200) {
                throw new RuntimeException("OpenAI API Error: " + response);
            }

            // Parse the content from JSON response
            return extractContent(response.toString());
        }
    }

    // ─── Simple JSON Content Extractor ────────────────────────────────────────

    private String extractContent(String jsonResponse) {
        try {
            int contentStart = jsonResponse.indexOf("\"content\":\"") + 11;
            int contentEnd = jsonResponse.indexOf("\"", contentStart);
            if (contentStart > 11 && contentEnd > contentStart) {
                return jsonResponse.substring(contentStart, contentEnd)
                        .replace("\\n", "\n")
                        .replace("\\\"", "\"");
            }
        } catch (Exception ignored) {}
        return jsonResponse;
    }

    // ─── Mock Responses (when no API key) ────────────────────────────────────

    private String getMockResponse(String prompt) {
        if (prompt.contains("task description")) {
            return "This task involves implementing the specified feature with proper testing and documentation. Ensure code quality and follow project conventions. Estimated effort: 2-4 hours.";
        } else if (prompt.contains("priority")) {
            return "MEDIUM - This task has moderate urgency and should be completed within the current sprint.";
        } else if (prompt.contains("deadline")) {
            return "Estimated: 3 days - This is a standard development task that should be completed within a short sprint cycle.";
        } else if (prompt.contains("summary")) {
            return "Great work today! You're making solid progress on your tasks. Keep up the momentum and you'll hit your goals on time!";
        }
        return "AI response generated successfully. (Mock mode - add your OpenAI API key in application.properties to enable real AI responses)";
    }

}
