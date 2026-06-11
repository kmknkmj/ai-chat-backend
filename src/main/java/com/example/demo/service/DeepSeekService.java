package com.example.demo.service;

import com.example.demo.dto.ChatRequest;
import com.example.demo.dto.ChatResponse;
import com.example.demo.dto.Message;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

@Slf4j
@Service
public class DeepSeekService {

    private final RestTemplate restTemplate;

    @Value("${api.key}")
    private String apiKey;

    @Value("${api.url}")
    private String apiUrl;

    public DeepSeekService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String chat(String userMessage) {
        if (userMessage == null || userMessage.isBlank()) {
            log.warn("User message is empty");
            return "";
        }

        try {
            Message message = new Message("user", userMessage);
            ChatRequest request = ChatRequest.builder()
                    .model("deepseek-chat")
                    .messages(Collections.singletonList(message))
                    .stream(false)
                    .build();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<ChatRequest> entity = new HttpEntity<>(request, headers);

            log.info("Sending request to DeepSeek API");

            ResponseEntity<ChatResponse> responseEntity = restTemplate.postForEntity(
                    apiUrl,
                    entity,
                    ChatResponse.class
            );

            ChatResponse response = responseEntity.getBody();

            if (response == null) {
                log.warn("DeepSeek API returned null response body");
                return "";
            }

            List<ChatResponse.Choice> choices = response.getChoices();
            if (choices == null || choices.isEmpty()) {
                log.warn("DeepSeek API returned empty choices");
                return "";
            }

            Message assistantMessage = choices.get(0).getMessage();
            if (assistantMessage == null) {
                log.warn("DeepSeek API returned null message in choice");
                return "";
            }

            String content = assistantMessage.getContent();
            log.info("Received response from DeepSeek API: {} tokens used",
                    response.getUsage() != null ? response.getUsage().getTotalTokens() : "unknown");

            return content != null ? content : "";

        } catch (RestClientException e) {
            log.error("HTTP error calling DeepSeek API: {}", e.getMessage(), e);
            return "";
        } catch (Exception e) {
            log.error("Unexpected error calling DeepSeek API: {}", e.getMessage(), e);
            return "";
        }
    }
}
