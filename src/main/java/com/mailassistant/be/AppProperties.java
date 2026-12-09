package com.mailassistant.be;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("app")
public record AppProperties(@DefaultValue Llm llm, @DefaultValue Internal internal) {

    /**
     * Kurum içi, OpenAI uyumlu LLM servisi.
     *
     * @param baseUrl      ör. https://llm.sirket.local/v1 ("/chat/completions" eklenir)
     * @param maxMailChars modele gönderilecek mail gövdesinin üst sınırı
     */
    public record Llm(
            String baseUrl,
            String apiKey,
            String model,
            @DefaultValue("0.2") double temperature,
            @DefaultValue("800") int maxTokens,
            @DefaultValue("60") int timeoutSeconds,
            @DefaultValue("24000") int maxMailChars) {}

    /** @param apiKey BFF ile paylaşılan anahtar; boşsa tüm istekler reddedilir */
    public record Internal(String apiKey) {}
}
