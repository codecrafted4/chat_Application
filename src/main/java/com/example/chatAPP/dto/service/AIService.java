package com.example.chatAPP.service;

import com.example.chatAPP.Message;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class AIService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${gemini.api.key}")
    private String apiKey;

    public String generateResponse(List<Message> history) {

        String prompt = buildPrompt(history);
        return callGemini(prompt);
    }

    private String buildPrompt(List<Message> history) {

        StringBuilder sb = new StringBuilder();

        sb.append("You are a helpful AI assistant in a chat app.\n");
        sb.append("Respond naturally based on conversation.\n\n");

        for (Message m : history) {
            sb.append(m.getSender())
              .append(": ")
              .append(m.getContent())
              .append("\n");
        }

        return sb.toString();
    }

    private String callGemini(String prompt) {

        String url = "https://generativelanguage.googleapis.com/v1/models/gemini-2.5-flash:generateContent?key=" + apiKey;
        int maxRetries=10;
        for(int attempt = 1; attempt <= maxRetries; attempt++) {
          
            try {
            // Gemini request format
            String body = """
            {
              "contents": [
                {
                  "parts": [
                    {
                      "text": "%s"
                    }
                  ]
                }
              ]
            }
            """.formatted(prompt.replace("\"", "\\\""));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> request = new HttpEntity<>(body, headers);

            String response = restTemplate.postForObject(url, request, String.class);

            return extractResponse(response);

        } catch (Exception e) {
             if (attempt == maxRetries) {
                return "AI is busy. Try again in a moment.";
            }

            try {
                Thread.sleep(1000 * attempt); // 1s, 2s, 3s
            }
            catch (InterruptedException ignored) {}
        }
    }
    return "AI Unavailable. Please try again later.";
    }

    private String extractResponse(String responseJson) {
        try {
            JsonNode root = objectMapper.readTree(responseJson);

            return root.path("candidates")
                       .get(0)
                       .path("content")
                       .path("parts")
                       .get(0)
                       .path("text")
                       .asText();

        } catch (Exception e) {
            return "Error parsing Gemini response";
        }
    }
}