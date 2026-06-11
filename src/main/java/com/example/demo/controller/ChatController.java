package com.example.demo.controller;

import com.example.demo.dto.ChatInput;
import com.example.demo.dto.ChatOutput;
import com.example.demo.entity.ChatRecord;
import com.example.demo.mapper.ChatRecordMapper;
import com.example.demo.service.DeepSeekService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@Slf4j
@RestController
@RequestMapping("/api")
public class ChatController {

    private final DeepSeekService deepSeekService;
    private final ChatRecordMapper chatRecordMapper;

    public ChatController(DeepSeekService deepSeekService, ChatRecordMapper chatRecordMapper) {
        this.deepSeekService = deepSeekService;
        this.chatRecordMapper = chatRecordMapper;
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatOutput> chat(@Valid @RequestBody ChatInput input) {
        String userMessage = input.getMessage();
        log.info("Received chat request, message length: {}", userMessage.length());

        String aiReply = deepSeekService.chat(userMessage);

        ChatRecord record = ChatRecord.builder()
                .userMessage(userMessage)
                .aiReply(aiReply)
                .createTime(LocalDateTime.now())
                .build();
        chatRecordMapper.insert(record);
        log.info("Chat record saved, id: {}", record.getId());

        ChatOutput output = new ChatOutput(aiReply);
        return ResponseEntity.ok(output);
    }
}
