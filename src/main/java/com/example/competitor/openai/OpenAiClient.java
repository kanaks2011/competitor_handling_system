package com.example.competitor.openai;

import com.example.competitor.ai.AiAnalysisResult;
import com.example.competitor.ai.AiClient;
import com.example.competitor.ai.AiException;
import com.example.competitor.ai.AiResponseGenerationResult;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public class OpenAiClient implements AiClient {

    private static final int MAX_PARSE_ATTEMPTS = 2;
    private static final int MAX_RATE_LIMIT_ATTEMPTS = 4;
    private static final long RATE_LIMIT_BACKOFF_MS = 2_000;

    private final ChatClient chatClient;
    private final JsonMapper jsonMapper;

    public OpenAiClient(ChatClient.Builder chatClientBuilder, JsonMapper jsonMapper) {
        this.chatClient = chatClientBuilder.build();
        this.jsonMapper = jsonMapper;
    }

    @Override
    public AiAnalysisResult analyzeChange(String prompt) {
        return withParseRetry(prompt, 0.2, (root, raw) -> new AiAnalysisResult(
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
        return withParseRetry(prompt, 0.2, (root, raw) -> new AiResponseGenerationResult(
                raw,
                textOrNull(root, "counterPositioning"),
                textOrNull(root, "battlecardUpdate"),
                textOrNull(root, "campaignIdea"),
                textOrNull(root, "socialPostIdea"),
                textOrNull(root, "emailAngle"),
                textOrNull(root, "objectionHandlingNote")
        ));
    }

    private <T> T withParseRetry(String prompt, double temperature, JsonParser<T> parser) {
        AiException lastError = null;
        String effectivePrompt = prompt;

        for (int attempt = 1; attempt <= MAX_PARSE_ATTEMPTS; attempt++) {
            try {
                String text = generateJsonText(effectivePrompt, temperature);
                JsonNode root = parseJsonRoot(text);
                return parser.parse(root, text);
            } catch (AiException ex) {
                lastError = ex;
                if (attempt < MAX_PARSE_ATTEMPTS) {
                    effectivePrompt = prompt + "\n\nIMPORTANT: Return valid JSON only. Escape quotes and newlines inside string values.";
                }
            }
        }

        throw lastError != null ? lastError : new AiException("Failed to parse OpenAI JSON response");
    }

    private JsonNode parseJsonRoot(String text) {
        try {
            return jsonMapper.readTree(extractJsonObject(stripCodeFence(text)));
        } catch (Exception ex) {
            throw new AiException("Failed to parse OpenAI JSON response: " + ex.getMessage());
        }
    }

    private String generateJsonText(String prompt, double temperature) {
        AiException lastError = null;

        for (int attempt = 1; attempt <= MAX_RATE_LIMIT_ATTEMPTS; attempt++) {
            try {
                return callChatCompletions(prompt, temperature);
            } catch (AiException ex) {
                lastError = ex;
                if (!isRetryableRateLimit(ex) || attempt == MAX_RATE_LIMIT_ATTEMPTS) {
                    throw ex;
                }
                sleepBeforeRetry(attempt);
            }
        }

        throw lastError != null ? lastError : new AiException("OpenAI request failed");
    }

    private String callChatCompletions(String prompt, double temperature) {
        try {
            String content = chatClient
                    .prompt()
                    .user(prompt)
                    .options(OpenAiChatOptions.builder()
                            .temperature(temperature)
                            .responseFormat(OpenAiChatModel.ResponseFormat.builder()
                                    .type(OpenAiChatModel.ResponseFormat.Type.JSON_OBJECT)
                                    .build()))
                    .call()
                    .content();
            if (content == null || content.isBlank()) {
                throw new AiException("OpenAI returned empty text");
            }
            return content;
        } catch (AiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AiException("OpenAI request failed: " + ex.getMessage());
        }
    }

    private static boolean isRetryableRateLimit(AiException ex) {
        String message = ex.getMessage();
        return message != null && (message.contains("429") || message.toLowerCase().contains("rate"));
    }

    private static void sleepBeforeRetry(int attempt) {
        try {
            Thread.sleep(RATE_LIMIT_BACKOFF_MS * attempt);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new AiException("OpenAI retry interrupted");
        }
    }

    private static String extractJsonObject(String text) {
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return text;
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
}
