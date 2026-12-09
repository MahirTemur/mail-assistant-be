package com.mailassistant.be;

import java.util.List;

public interface LlmClient {
    record Message(String role, String content) {}

    /** Mesajları modele gönderir ve yanıt metnini döner. */
    String complete(List<Message> messages);
}
