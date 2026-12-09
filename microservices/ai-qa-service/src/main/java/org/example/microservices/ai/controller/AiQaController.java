package org.example.microservices.ai.controller;

import org.example.microservices.ai.dto.AiAnswerResponse;
import org.example.microservices.ai.dto.AiQuestionRequest;
import org.example.microservices.ai.service.AiQaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiQaController {

    private final AiQaService aiQaService;

    public AiQaController(AiQaService aiQaService) {
        this.aiQaService = aiQaService;
    }

    @PostMapping("/ask")
    public ResponseEntity<AiAnswerResponse> askPost(@RequestBody AiQuestionRequest request) {
        return ResponseEntity.ok(aiQaService.askQuestion(request.question()));
    }

    @GetMapping("/ask")
    public ResponseEntity<AiAnswerResponse> askGet(@RequestParam String question) {
        return ResponseEntity.ok(aiQaService.askQuestion(question));
    }

    @GetMapping("/dataset")
    public ResponseEntity<Map<String, String>> getDataset() {
        return ResponseEntity.ok(Map.of("datasetSummary", aiQaService.getDatasetSummary()));
    }
}
