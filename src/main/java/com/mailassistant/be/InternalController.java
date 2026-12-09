package com.mailassistant.be;

import com.mailassistant.be.Dtos.ChatRequest;
import com.mailassistant.be.Dtos.ChatResponse;
import com.mailassistant.be.Dtos.ErrorResponse;
import com.mailassistant.be.Dtos.SummarizeRequest;
import com.mailassistant.be.Dtos.SummarizeResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal")
public class InternalController {
    private static final Logger log = LoggerFactory.getLogger(InternalController.class);
    private final AssistantService assistant;

    public InternalController(AssistantService assistant) {
        this.assistant = assistant;
    }

    @PostMapping("/summarize")
    public SummarizeResponse summarize(
            @Valid @RequestBody SummarizeRequest request,
            @RequestHeader(value = "X-User-Sicil", required = false) String sicil) {
        // Mail içeriği loglanmaz; yalnızca kim, ne zaman, ne kadar.
        log.info("summarize sicil={} chars={}", sicil, request.mail().body().length());
        return new SummarizeResponse(assistant.summarize(request.mail()));
    }

    @PostMapping("/chat")
    public ChatResponse chat(
            @Valid @RequestBody ChatRequest request,
            @RequestHeader(value = "X-User-Sicil", required = false) String sicil) {
        log.info("chat sicil={} turns={}", sicil, request.messages().size());
        return new ChatResponse(assistant.chat(request.mail(), request.messages()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> invalid(MethodArgumentNotValidException e) {
        return ResponseEntity.badRequest().body(new ErrorResponse("İstek geçersiz"));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponse> failure(Exception e) {
        log.error("LLM çağrısı başarısız", e);
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(new ErrorResponse("LLM servisi yanıt vermedi"));
    }
}
