package org.example.microservices.ai.dto;

public record AiAnswerResponse(
        String question,
        String answer,
        String source,
        String datasetSummary
) {
}
