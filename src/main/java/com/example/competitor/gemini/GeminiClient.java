package com.example.competitor.gemini;

import com.example.competitor.ai.AiAnalysisResult;
import com.example.competitor.ai.AiClient;
import com.example.competitor.ai.AiException;
import com.example.competitor.ai.AiResponseGenerationResult;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GeminiClient implements AiClient {

    private static final int MAX_PARSE_ATTEMPTS = 2;

    private final RestClient restClient;
    private final String model;
    private final JsonMapper jsonMapper;

    public GeminiClient(RestClient geminiRestClient, String model, JsonMapper jsonMapper) {
        this.restClient = geminiRestClient;
        this.model = model;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public AiAnalysisResult analyzeChange(String prompt) {
        return withParseRetry(prompt, analysisGenerationConfig(), (root, raw) -> new AiAnalysisResult(
                raw,
                textOrNull(root, "changeType"),
                textOrNull(root, "mainMessage"),
                textOrNull(root, "targetAudience"),
                textOrNull(root, "offer"),
                textOrNull(root, "cta"),
                textOrNull(root, "positioningAngle"),
                textOrNull(root, "salesRisk"),
                textOrNull(root, "urgencyLevel")
        ));
    }

    @Override
    public AiResponseGenerationResult generateResponses(String prompt) {
        return withParseRetry(prompt, responseGenerationConfig(), (root, raw) -> new AiResponseGenerationResult(
                raw,
                textOrNull(root, "counterPositioning"),
                textOrNull(root, "battlecardUpdate"),
                textOrNull(root, "campaignIdea"),
                textOrNull(root, "socialPostIdea"),
                textOrNull(root, "emailAngle"),
                textOrNull(root, "objectionHandlingNote")
        ));
    }

    private <T> T withParseRetry(String prompt, Map<String, Object> generationConfig, JsonParser<T> parser) {
        AiException lastError = null;
        String effectivePrompt = prompt;

        for (int attempt = 1; attempt <= MAX_PARSE_ATTEMPTS; attempt++) {
            try {
                String text = generateJsonText(effectivePrompt, generationConfig);
                JsonNode root = parseJsonRoot(text);
                return parser.parse(root, text);
            } catch (AiException ex) {
                lastError = ex;
                if (attempt < MAX_PARSE_ATTEMPTS) {
                    effectivePrompt = prompt + "\n\nIMPORTANT: Return valid JSON only. Escape quotes and newlines inside string values.";
                }
            }
        }

        throw lastError != null
                ? lastError
                : new AiException("Failed to parse Gemini JSON response");
    }

    private JsonNode parseJsonRoot(String text) {
        try {
            return jsonMapper.readTree(extractJsonObject(stripCodeFence(text)));
        } catch (Exception ex) {
            throw new AiException("Failed to parse Gemini JSON response: " + ex.getMessage());
        }
    }

    private static final int MAX_RATE_LIMIT_ATTEMPTS = 4;
    private static final long RATE_LIMIT_BACKOFF_MS = 2_000;

    private String generateJsonText(String prompt, Map<String, Object> generationConfig) {
        AiException lastError = null;

        for (int attempt = 1; attempt <= MAX_RATE_LIMIT_ATTEMPTS; attempt++) {
            try {
                return callGenerateContent(prompt, generationConfig);
            } catch (AiException ex) {
                lastError = ex;
                if (!isRetryableRateLimit(ex) || attempt == MAX_RATE_LIMIT_ATTEMPTS) {
                    throw ex;
                }
                sleepBeforeRetry(attempt);
            }
        }

        throw lastError != null ? lastError : new AiException("Gemini request failed");
    }

    private String callGenerateContent(String prompt, Map<String, Object> generationConfig) {
        Map<String, Object> body = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                ),
                "generationConfig", generationConfig
        );

        GeminiGenerateResponse response = restClient.post()
                .uri("/models/{model}:generateContent", model)
                .body(body)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (req, res) -> {
                    throw new AiException("Gemini request failed with status " + res.getStatusCode());
                })
                .body(GeminiGenerateResponse.class);

        if (response == null) {
            throw new AiException("Empty response from Gemini");
        }

        String text = extractText(response);
        if (text == null || text.isBlank()) {
            throw new AiException("Gemini returned empty text");
        }
        return text;
    }

    private static boolean isRetryableRateLimit(AiException ex) {
        String message = ex.getMessage();
        return message != null && message.contains("429");
    }

    private static void sleepBeforeRetry(int attempt) {
        try {
            Thread.sleep(RATE_LIMIT_BACKOFF_MS * attempt);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new AiException("Gemini retry interrupted");
        }
    }

    private static Map<String, Object> analysisGenerationConfig() {
        Map<String, Object> config = baseJsonConfig(0.2);
        config.put("responseSchema", Map.of(
                "type", "OBJECT",
                "properties", Map.of(
                        "changeType", stringProperty(),
                        "mainMessage", stringProperty(),
                        "targetAudience", stringProperty(),
                        "offer", stringProperty(),
                        "cta", stringProperty(),
                        "positioningAngle", stringProperty(),
                        "salesRisk", stringProperty(),
                        "urgencyLevel", stringProperty()
                ),
                "required", List.of(
                        "changeType",
                        "mainMessage",
                        "targetAudience",
                        "offer",
                        "cta",
                        "positioningAngle",
                        "salesRisk",
                        "urgencyLevel"
                )
        ));
        return config;
    }

    private static Map<String, Object> responseGenerationConfig() {
        Map<String, Object> config = baseJsonConfig(0.2);
        config.put("responseSchema", Map.of(
                "type", "OBJECT",
                "properties", Map.of(
                        "counterPositioning", stringProperty(),
                        "battlecardUpdate", stringProperty(),
                        "campaignIdea", stringProperty(),
                        "socialPostIdea", stringProperty(),
                        "emailAngle", stringProperty(),
                        "objectionHandlingNote", stringProperty()
                ),
                "required", List.of(
                        "counterPositioning",
                        "battlecardUpdate",
                        "campaignIdea",
                        "socialPostIdea",
                        "emailAngle",
                        "objectionHandlingNote"
                )
        ));
        return config;
    }

    private static Map<String, Object> baseJsonConfig(double temperature) {
        Map<String, Object> config = new HashMap<>();
        config.put("responseMimeType", "application/json");
        config.put("temperature", temperature);
        return config;
    }

    private static Map<String, String> stringProperty() {
        return Map.of("type", "STRING");
    }

    private static String extractJsonObject(String text) {
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return text;
    }

    private static String extractText(GeminiGenerateResponse response) {
        if (response.candidates() == null || response.candidates().isEmpty()) {
            return null;
        }
        GeminiCandidate candidate = response.candidates().get(0);
        if (candidate.content() == null || candidate.content().parts() == null || candidate.content().parts().isEmpty()) {
            return null;
        }
        return candidate.content().parts().get(0).text();
    }

    private static String stripCodeFence(String text) {
        String trimmed = text.trim();
        if (trimmed.startsWith("```")) {
            trimmed = trimmed.replaceFirst("^```(?:json)?\\s*", "");
            trimmed = trimmed.replaceFirst("\\s*```$", "");
        }
        return trimmed.trim();
    }

    private static String textOrNull(JsonNode root, String field) {
        JsonNode node = root.get(field);
        if (node == null || node.isNull()) {
            return null;
        }
        String value = node.asText();
        return value.isBlank() ? null : value;
    }

    @FunctionalInterface
    private interface JsonParser<T> {
        T parse(JsonNode root, String rawText);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GeminiGenerateResponse(
            List<GeminiCandidate> candidates
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GeminiCandidate(
            GeminiContent content
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GeminiContent(
            List<GeminiPart> parts
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GeminiPart(
            String text
    ) {
    }
}
