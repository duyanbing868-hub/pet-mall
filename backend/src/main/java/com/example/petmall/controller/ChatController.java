package com.example.petmall.controller;

import com.example.petmall.model.ChatRequest;
import com.example.petmall.model.ChatResponse;
import com.example.petmall.model.User;
import com.example.petmall.service.AiSpeechService;
import com.example.petmall.service.ChatService;
import com.example.petmall.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class ChatController {
    private final ChatService chatService;
    private final AiSpeechService aiSpeechService;

    public ChatController(ChatService chatService, AiSpeechService aiSpeechService) {
        this.chatService = chatService;
        this.aiSpeechService = aiSpeechService;
    }

    @PostMapping("/api/chat/send")
    public ResponseEntity<ChatResponse> send(@RequestBody ChatRequest request, HttpSession session) {
        User user = WebUtil.currentUser(session);
        return ResponseEntity.ok(chatService.chat(user, request.getSessionId(), request.getMessage()));
    }

    @GetMapping("/api/chat/latest")
    public ResponseEntity<Map<String, Object>> latest(HttpSession session) {
        User user = WebUtil.currentUser(session);
        var chatSession = chatService.latestSession(user);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("session", chatSession);
        result.put("messages", chatSession == null ? java.util.List.of() : chatService.listMessages(chatSession.getId()));
        return ResponseEntity.ok(result);
    }

    @GetMapping("/api/chat/messages")
    public ResponseEntity<?> messages(@RequestParam Long sessionId, HttpSession session) {
        User user = WebUtil.currentUser(session);
        return ResponseEntity.ok(chatService.listMessagesForUser(sessionId, user));
    }

    @PostMapping("/api/chat/asr")
    public ResponseEntity<Map<String, Object>> asr(@RequestParam("file") MultipartFile file, HttpSession session) {
        User user = WebUtil.currentUser(session);
        if (user == null || (!user.isCustomer() && !user.isMerchant())) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "请先登录普通用户或商家账号。"));
        }
        try {
            return ResponseEntity.ok(Map.of("success", true, "text", aiSpeechService.transcribe(file)));
        } catch (Exception e) {
            String message = e.getMessage() == null ? "语音识别失败，请检查后台 ASR 配置。" : e.getMessage();
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", message));
        }
    }
}
