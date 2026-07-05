package com.example.petmall.model;

public class ChatResponse {
    private Long sessionId;
    private String reply;
    private String source;

    public ChatResponse() {
    }

    public ChatResponse(Long sessionId, String reply, String source) {
        this.sessionId = sessionId;
        this.reply = reply;
        this.source = source;
    }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
    public String getReply() { return reply; }
    public void setReply(String reply) { this.reply = reply; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
}
