package com.devpilot.integration;

import com.devpilot.common.error.ApiException;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Gemini generateContent over REST. The key stays on the server. */
@Component
public class LlmClient {
    private final String key;
    private final String model;
    private final RestClient client;

    public LlmClient(@Value("${devpilot.llm.api-key:}") String key, @Value("${devpilot.llm.model:}") String model) {
        this.key = key;
        this.model = model;
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10)).build());
        factory.setReadTimeout(Duration.ofSeconds(90));
        this.client = RestClient.builder().requestFactory(factory)
                .baseUrl("https://generativelanguage.googleapis.com/v1beta").build();
    }

    public boolean configured() { return !key.isBlank() && !model.isBlank(); }

    public String generate(String instructions, String input) {
        if (!configured()) throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                "Set GEMINI_API_KEY and GEMINI_MODEL to use this feature");
        var body = Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", instructions))),
                "contents", List.of(Map.of("role", "user", "parts", List.of(Map.of("text", input)))));
        try {
            Map<?, ?> response = client.post().uri("/models/{model}:generateContent", model)
                    .header("x-goog-api-key", key).body(body).retrieve().body(Map.class);
            var candidate = (Map<?, ?>) ((List<?>) response.get("candidates")).getFirst();
            var parts = (List<?>) ((Map<?, ?>) candidate.get("content")).get("parts");
            StringBuilder text = new StringBuilder();
            parts.forEach(p -> {
                if (((Map<?, ?>) p).get("text") instanceof String s) text.append(s);
            });
            return text.toString();
        } catch (RestClientException | NullPointerException | ClassCastException | java.util.NoSuchElementException e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "The LLM provider did not return a usable answer");
        }
    }
}
