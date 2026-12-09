package org.example.microservices.ai;

import org.example.microservices.ai.dto.AiAnswerResponse;
import org.example.microservices.ai.repository.UnifiedDatasetRepository;
import org.example.microservices.ai.repository.UnifiedDatasetRepository.CustomerRow;
import org.example.microservices.ai.repository.UnifiedDatasetRepository.OrderRow;
import org.example.microservices.ai.repository.UnifiedDatasetRepository.ProductRow;
import org.example.microservices.ai.service.AiQaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiQaServiceTest {

    @Mock
    private UnifiedDatasetRepository datasetRepository;

    @Mock
    private ChatClient.Builder chatClientBuilder;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private ChatClient chatClient;

    private AiQaService aiQaService;

    @BeforeEach
    void setUp() {
        when(chatClientBuilder.build()).thenReturn(chatClient);
        aiQaService = new AiQaService(datasetRepository, chatClientBuilder);
        ReflectionTestUtils.setField(aiQaService, "fallbackWhenUnavailable", true);

        when(datasetRepository.findAllCustomers()).thenReturn(List.of(
                new CustomerRow("101", "Abebe Kebede", "abebe.101@example.com"),
                new CustomerRow("102", "Sara Tesfaye", "sara.102@example.com")
        ));
        when(datasetRepository.findAllOrders()).thenReturn(List.of(
                new OrderRow(1L, "MacBook Pro 14", 1, 1999.00, "101"),
                new OrderRow(2L, "Logitech MX Master 3S", 2, 99.99, "101"),
                new OrderRow(3L, "Sony WH-1000XM5", 1, 349.99, "101"),
                new OrderRow(4L, "Samsung 29", 1, 1299.99, "102")
        ));
        when(datasetRepository.findAllProducts()).thenReturn(List.of(
                new ProductRow(1L, "Samsung 29", "Electronics", 1299.99, 15)
        ));
    }

    @Test
    void answersViaOllamaWhenAvailable() {
        when(chatClient.prompt().system(anyString()).user("How many orders does customer 101 order?").call().content())
                .thenReturn("Customer 101 has placed 3 orders.");

        AiAnswerResponse response = aiQaService.askQuestion("How many orders does customer 101 order?");

        assertEquals("ollama", response.source());
        assertEquals("Customer 101 has placed 3 orders.", response.answer());
        assertTrue(response.datasetSummary().contains("Customer 102"));
        assertTrue(response.datasetSummary().contains("Samsung 29"));
    }

    @Test
    void fallsBackToUnifiedDatasetWhenOllamaOffline() {
        when(chatClient.prompt().system(anyString()).user(anyString()).call().content())
                .thenThrow(new RuntimeException("Connection refused: localhost:11434"));

        AiAnswerResponse countResponse = aiQaService.askQuestion("How many orders does customer 101 order?");
        assertEquals("database-fallback", countResponse.source());
        assertTrue(countResponse.answer().contains("3 order(s)"));

        AiAnswerResponse whoResponse = aiQaService.askQuestion("Who orders what?");
        assertEquals("database-fallback", whoResponse.source());
        assertTrue(whoResponse.answer().contains("Customer 102 has ordered Samsung 29"));
    }
}
