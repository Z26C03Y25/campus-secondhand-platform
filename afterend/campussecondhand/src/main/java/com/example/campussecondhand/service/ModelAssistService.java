package com.example.campussecondhand.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

@Service
public class ModelAssistService {
    private static final Duration DEADLINE = Duration.ofMillis(1800);
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(DEADLINE).build();
    private final Semaphore capacity = new Semaphore(4);
    private final ObjectMapper json;
    private final URI endpoint;
    private final String apiKey;
    private final String model;

    public ModelAssistService(ObjectMapper json,
            @Value("${CAMPUS_AI_ENDPOINT:}") String endpoint,
            @Value("${CAMPUS_AI_API_KEY:}") String apiKey,
            @Value("${CAMPUS_AI_MODEL:}") String model) {
        this.json = json;
        this.endpoint = validEndpoint(endpoint);
        this.apiKey = apiKey.strip();
        this.model = model.strip();
    }

    public Optional<JsonNode> complete(String instructions, Map<String, ?> input) {
        if (endpoint == null || apiKey.isBlank() || model.isBlank() || !capacity.tryAcquire()) {
            return Optional.empty();
        }
        try {
            var payload = new HashMap<String, Object>(Map.of(
                    "model", model,
                    "stream", false,
                    "max_tokens", 180,
                    "messages", List.of(
                            Map.of("role", "system", "content", instructions),
                            Map.of("role", "user", "content", json.writeValueAsString(input)))));
            if (isBailianStructuredModel()) {
                payload.put("enable_thinking", false);
                payload.put("response_format", Map.of("type", "json_object"));
                if (model.equals("qwen4-max")) {
                    payload.put("max_completion_tokens", payload.remove("max_tokens"));
                }
            }
            String body = json.writeValueAsString(payload);
            HttpRequest request = HttpRequest.newBuilder(endpoint).timeout(DEADLINE)
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            var response = client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
            try {
                var completed = response.get(DEADLINE.toMillis(), TimeUnit.MILLISECONDS);
                if (completed.statusCode() != 200) return Optional.empty();
                String content = json.readTree(completed.body()).path("choices").path(0)
                        .path("message").path("content").asText();
                if (content.isBlank() || content.length() > 2000) return Optional.empty();
                JsonNode parsed = json.readTree(content);
                return parsed != null && parsed.isObject() ? Optional.of(parsed) : Optional.empty();
            } finally {
                response.cancel(true);
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        } catch (Exception failure) {
            return Optional.empty();
        } finally {
            capacity.release();
        }
    }

    private boolean isBailianStructuredModel() {
        String host = endpoint.getHost();
        return (model.equals("qwen4-max") || model.equals("qwen-flash") || model.startsWith("qwen-flash-")) &&
                (host.equals("dashscope.aliyuncs.com") || host.endsWith(".dashscope.aliyuncs.com")
                        || host.endsWith(".maas.aliyuncs.com"));
    }

    private static URI validEndpoint(String value) {
        try {
            URI uri = URI.create(value.strip());
            boolean loopback = "127.0.0.1".equals(uri.getHost()) || "localhost".equals(uri.getHost());
            if (uri.getHost() != null && uri.getUserInfo() == null && uri.getFragment() == null &&
                    ("https".equals(uri.getScheme()) || (loopback && "http".equals(uri.getScheme())))) {
                return uri;
            }
        } catch (IllegalArgumentException ignored) {
            // Invalid optional configuration leaves local assistance available.
        }
        return null;
    }
}
