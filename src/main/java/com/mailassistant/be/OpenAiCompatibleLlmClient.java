package com.mailassistant.be;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** OpenAI uyumlu "/chat/completions" uç noktasını çağırır. */
@Component
public class OpenAiCompatibleLlmClient implements LlmClient {
    private final RestClient client;
    private final AppProperties.Llm cfg;

    public OpenAiCompatibleLlmClient(RestClient.Builder builder, AppProperties props) {
        this.cfg = props.llm();
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(cfg.timeoutSeconds()));
        RestClient.Builder b = builder.requestFactory(factory);
        if (cfg.baseUrl() != null && !cfg.baseUrl().isBlank()) {
            b = b.baseUrl(cfg.baseUrl().replaceAll("/+$", ""));
        }
        if (cfg.apiKey() != null && !cfg.apiKey().isBlank()) {
            b = b.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + cfg.apiKey());
        }
        this.client = b.build();
    }

    @Override
    public String complete(List<Message> messages) {
        Map<String, Object> body = Map.of(
                "model", cfg.model() == null ? "" : cfg.model(),
                "messages", messages,
                "temperature", cfg.temperature(),
                "max_tokens", cfg.maxTokens());
        JsonNode res = client.post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(JsonNode.class);
        String content = res == null
                ? ""
                : res.path("choices").path(0).path("message").path("content").asText("");
        if (content.isBlank()) {
            throw new IllegalStateException("LLM boş yanıt döndü");
        }
        return content.trim();
    }
}
