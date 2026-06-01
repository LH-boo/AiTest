package com.aimodel.assistant.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class OpenAiChatClient {

    private final ProviderProperties props;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    public OpenAiChatClient(ProviderProperties props, ObjectMapper objectMapper) {
        this.props = props;
        this.objectMapper = objectMapper;
        this.restTemplate = new RestTemplate();
    }

    public String chatCompletions(List<ChatMessage> messages, double temperature) throws Exception {
        String apiKey = props.getApiKey();
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalStateException(
                    "Missing DOUBAO_API_KEY. Set it in IDEA Run Configuration -> Environment variables.");
        }

        String model = props.getModel();
        if (model == null || model.trim().isEmpty() || model.contains("xxxxxxxx")) {
            throw new IllegalStateException(
                    "Missing model Endpoint ID. Set ai.provider.doubao.model in application.yml to your Ark endpoint id (ep-...).");
        }

        Map<String, Object> body = new HashMap<>();
        body.put("model", props.getModel());

        List<Map<String, String>> msgList = messages.stream()
                .map(m -> {
                    Map<String, String> mm = new HashMap<>();
                    mm.put("role", m.getRole());
                    mm.put("content", m.getContent());
                    return mm;
                })
                .collect(Collectors.toList());
        body.put("messages", msgList);
        body.put("temperature", temperature);

        String requestBody = objectMapper.writeValueAsString(body);
        String endpoint = props.getBaseUrl().replaceAll("/+$", "") + "/chat/completions";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey);

        HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<String> response = restTemplate.exchange(endpoint, HttpMethod.POST, entity, String.class);
        if (response.getStatusCode() == null || response.getStatusCode().isError()) {
            throw new RuntimeException("LLM request failed: HTTP " + response.getStatusCode() + " - " + response.getBody());
        }

        JsonNode root = objectMapper.readTree(response.getBody());
        JsonNode contentNode = null;
        if (root.path("choices").isArray() && root.path("choices").size() > 0) {
            contentNode = root.path("choices").get(0).path("message").path("content");
        }

        if (contentNode == null || contentNode.isMissingNode()) {
            throw new RuntimeException("LLM response missing choices[0].message.content: " + response.getBody());
        }

        String content = contentNode.asText();
        if (content == null || content.trim().isEmpty()) {
            throw new RuntimeException("LLM response empty choices[0].message.content: " + response.getBody());
        }
        return content;
    }
}

