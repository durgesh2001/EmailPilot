package com.email.EmailPilot.service;

import com.email.EmailPilot.dto.EmailAnalysisResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

@Service
public class AIService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Emulated business rules context catalog (Grounded RAG references)
    private final Map<String, String> knowledgeBase = Map.of(
            "refund", "Policy KB-101: Refunds are processed within 5-7 business days if requested within 30 days of purchase.",
            "login", "Policy KB-202: Login credential access blocks are resolved by forcing account state resets at /reset-password dashboard route.",
            "downtime", "Policy KB-303: API server connectivity drops are linked to core infrastructure upgrades. See real-time telemetries at status.platform.com."
    );

    public String searchKnowledgeBase(String text) {
        String lower = text.toLowerCase();
        return knowledgeBase.entrySet().stream()
                .filter(entry -> lower.contains(entry.getKey()))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse("Policy KB-GENERAL: Standard enterprise greeting validation profile. Triage issues via standard support lanes.");
    }

    /**
     * Executes single-shot structured analysis of incoming text using Gemini JSON capabilities.
     */
    public EmailAnalysisResult analyzeEmailPayload(String subject, String body) {
        EmailAnalysisResult fallback = new EmailAnalysisResult();
        fallback.setSentiment("NEUTRAL");
        fallback.setPriority("NORMAL");
        fallback.setExtractedPhone("N/A");
        fallback.setExtractedAltEmail("N/A");
        fallback.setKeyRequirements(subject);


        if (apiKey == null || apiKey.contains("YourActualGeminiApiKey") || apiKey.isEmpty()) {
            return fallback;
        }

        try {
            String systemPrompt = """
            You are an advanced support triage engine. Analyze the email and return a valid JSON object ONLY. 
            Do not use markdown formatting tags like ```json or 
```. Output raw JSON code.
            JSON Structure:
            {
              "sentiment": "POSITIVE" or "NEGATIVE" or "NEUTRAL",
              "priority": "URGENT" or "NORMAL",
              "extractedPhone": "phone number found or N/A",
              "extractedAltEmail": "alternative email found or N/A",
              "keyRequirements": "Concise summary of user request"
            }
            Set priority to 'URGENT' if the client mentions server crashes, loss of account access, financial errors, or intense user distress.
            """;

            String userPrompt = "Subject: " + subject + "\nBody: " + body;

            String rawJson = callGeminiInternal(systemPrompt, userPrompt, true);

            // Safety sanitization against stray model formatting tokens
            String cleanJson = rawJson.replaceAll("```json", "").replaceAll("```", "").trim();

            return objectMapper.readValue(cleanJson, EmailAnalysisResult.class);
        } catch (Exception e) {
            System.err.println("Fallback trigger active. Failed Gemini structural metadata extraction: " + e.getMessage());
            return fallback;
        }
    }

    /**
     * Context-aware text generation optimized for drafting support agent responses.
     */
    public String generateDraftReply(String body, String sentiment, String kbContext) {
        if (apiKey == null || apiKey.contains("YourActualGeminiApiKey") || apiKey.isEmpty()) {
            return "MOCK PREVIEW DRAFT: Re-configure your local Gemini keys within application.properties for live processing data execution.";
        }

        String systemPrompt = """
        You are a stellar enterprise client relations officer. Write a professional, concise email draft to answer the user query.
        Anchor your facts explicitly on this internal policy block: %s
        
        Rules:
        1. Keep responses clear and short (under 4 sentences).
        2. Personalization Tone Logic: If client sentiment profile is NEGATIVE, first express deep empathy and validate their operational roadblock.
        """;

        String userPrompt = "Customer Email:\n" + body + "\n\nAssessed Customer Sentiment: " + sentiment;

        try {
            return callGeminiInternal(String.format(systemPrompt, kbContext), userPrompt, false);
        } catch (Exception e) {
            return "Hello, We have received your query and our team is actively triaging solutions.";
        }
    }

    /**
     * Unified HTTP call mechanism pointing to Google Gemini API Infrastructure endpoints.
     */
    private String callGeminiInternal(String systemPrompt, String userPrompt, boolean forceJson) throws Exception {
        // We use gemini-1.5-flash as our high-speed, free-tier accessible default engine node
        String targetUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;

        // Configuration to force explicit JSON mime types when structural compliance is demanded
        String configurationObject = forceJson ? ",\"responseSchema\":{\"type\":\"OBJECT\"}" : "";
        String responseMimeType = forceJson ? "text/plain" : "text/plain"; // Plain text allows parsing output strings cleanly

        String jsonPayload = """
        {
          "systemInstruction": {
            "parts": [{ "text": "%s" }]
          },
          "contents": [{
            "parts": [{ "text": "%s" }]
          }],
          "generationConfig": {
            "temperature": 0.1,
            "responseMimeType": "%s"
            %s
          }
        }
        """.formatted(
                systemPrompt.replace("\"", "\\\"").replace("\n", " "),
                userPrompt.replace("\"", "\\\"").replace("\n", " "),
                responseMimeType,
                configurationObject
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(targetUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // Deep string extraction targeting Gemini's native data nested layer tree structure:
        // response.candidates[0].content.parts[0].text
        String bodyString = response.body();
        return parseTextFromGeminiResponse(bodyString);
    }

    private String parseTextFromGeminiResponse(String responseBody) {
        try {
            // Traverse the tree safely using lightweight Jackson tree logic to find the text string
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readTree(responseBody)
                    .path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();
        } catch (Exception e) {
            // Return raw response string body as an emergency structural fallback if schema structures warp
            return responseBody;
        }
    }
}