package org.example.microservices.ai.service;

import org.example.microservices.ai.dto.AiAnswerResponse;
import org.example.microservices.ai.repository.UnifiedDatasetRepository;
import org.example.microservices.ai.repository.UnifiedDatasetRepository.CustomerRow;
import org.example.microservices.ai.repository.UnifiedDatasetRepository.OrderRow;
import org.example.microservices.ai.repository.UnifiedDatasetRepository.ProductRow;
import org.example.microservices.exception.ServiceUnavailableException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class AiQaService {

    private static final Pattern CUSTOMER_ID_PATTERN = Pattern.compile("customer\\s+(\\d+)", Pattern.CASE_INSENSITIVE);

    private final UnifiedDatasetRepository datasetRepository;
    private final ChatClient chatClient;

    @Value("${app.ai.fallback-when-unavailable:true}")
    private boolean fallbackWhenUnavailable;

    public AiQaService(UnifiedDatasetRepository datasetRepository, ChatClient.Builder chatClientBuilder) {
        this.datasetRepository = datasetRepository;
        this.chatClient = chatClientBuilder.build();
    }

    public AiAnswerResponse askQuestion(String question) {
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("Question must not be blank");
        }

        List<CustomerRow> customers = datasetRepository.findAllCustomers();
        List<OrderRow> orders = datasetRepository.findAllOrders();
        List<ProductRow> products = datasetRepository.findAllProducts();

        String datasetSummary = buildDatasetSummary(customers, orders, products);
        String systemPrompt = """
                You are an accurate enterprise order assistant.
                Answer the user's question strictly using ONLY the database dataset provided below.
                Be concise and explicit with customer IDs, order counts, and product names
                (for example: "Customer 102 has ordered Samsung 29").

                DATABASE DATASET:
                %s
                """.formatted(datasetSummary);

        try {
            String answer = chatClient.prompt()
                    .system(systemPrompt)
                    .user(question)
                    .call()
                    .content();
            return new AiAnswerResponse(question, answer, "ollama", datasetSummary);
        } catch (Exception ex) {
            if (!fallbackWhenUnavailable) {
                throw new ServiceUnavailableException("Ollama AI service is unavailable: " + ex.getMessage(), ex);
            }
            String fallbackAnswer = answerFromDataset(question, customers, orders);
            return new AiAnswerResponse(question, fallbackAnswer, "database-fallback", datasetSummary);
        }
    }

    public String getDatasetSummary() {
        return buildDatasetSummary(
                datasetRepository.findAllCustomers(),
                datasetRepository.findAllOrders(),
                datasetRepository.findAllProducts()
        );
    }

    String buildDatasetSummary(List<CustomerRow> customers, List<OrderRow> orders, List<ProductRow> products) {
        Map<String, List<OrderRow>> ordersByCustomer = orders.stream()
                .collect(Collectors.groupingBy(OrderRow::customerId));

        StringBuilder sb = new StringBuilder();
        sb.append("Customers and Orders:\n");
        for (CustomerRow customer : customers) {
            List<OrderRow> customerOrders = ordersByCustomer.getOrDefault(customer.id(), List.of());
            int totalQuantity = customerOrders.stream().mapToInt(OrderRow::quantity).sum();
            String items = customerOrders.isEmpty()
                    ? "none"
                    : customerOrders.stream()
                            .map(o -> o.productName() + " (qty " + o.quantity() + ", price " + o.price() + ")")
                            .collect(Collectors.joining("; "));
            sb.append("- Customer ").append(customer.id())
                    .append(" (").append(customer.name()).append("): ")
                    .append(customerOrders.size()).append(" order(s), total quantity ")
                    .append(totalQuantity).append(". Ordered: ").append(items).append("\n");
        }

        sb.append("Products:\n");
        for (ProductRow product : products) {
            sb.append("- ").append(product.name())
                    .append(" [").append(product.category()).append("], price ")
                    .append(product.price()).append(", stock ").append(product.stock()).append("\n");
        }
        return sb.toString();
    }

    String answerFromDataset(String question, List<CustomerRow> customers, List<OrderRow> orders) {
        Map<String, CustomerRow> customerMap = customers.stream()
                .collect(Collectors.toMap(CustomerRow::id, c -> c, (a, b) -> a));
        Map<String, List<OrderRow>> ordersByCustomer = orders.stream()
                .collect(Collectors.groupingBy(OrderRow::customerId));

        Matcher matcher = CUSTOMER_ID_PATTERN.matcher(question);
        if (matcher.find()) {
            String customerId = matcher.group(1);
            List<OrderRow> customerOrders = ordersByCustomer.getOrDefault(customerId, List.of());
            CustomerRow customer = customerMap.get(customerId);
            String label = customer != null ? "Customer " + customerId + " (" + customer.name() + ")" : "Customer " + customerId;

            if (question.toLowerCase().contains("how many")) {
                int totalQuantity = customerOrders.stream().mapToInt(OrderRow::quantity).sum();
                return label + " has placed " + customerOrders.size() + " order(s) (total quantity: " + totalQuantity + ").";
            }
            if (customerOrders.isEmpty()) {
                return label + " has no orders.";
            }
            String productList = customerOrders.stream()
                    .map(OrderRow::productName)
                    .collect(Collectors.joining(", "));
            return label + " has ordered " + productList + ".";
        }

        return customers.stream()
                .map(c -> {
                    List<OrderRow> list = ordersByCustomer.getOrDefault(c.id(), List.of());
                    if (list.isEmpty()) {
                        return "Customer " + c.id() + " (" + c.name() + ") has no orders";
                    }
                    String items = list.stream().map(OrderRow::productName).collect(Collectors.joining(", "));
                    return "Customer " + c.id() + " has ordered " + items;
                })
                .collect(Collectors.joining(". ")) + ".";
    }
}
