package com.example.competitor.ai;

public interface AiClient {

    AiAnalysisResult analyzeChange(String prompt);

    AiResponseGenerationResult generateResponses(String prompt);
}
