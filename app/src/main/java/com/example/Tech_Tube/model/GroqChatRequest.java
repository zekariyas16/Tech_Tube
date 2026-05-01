package com.example.Tech_Tube.model;

import java.util.List;

public class GroqChatRequest {

    private String model = "llama-3.1-8b-instant";
    private double temperature = 0.2;
    private int max_tokens = 500;

    private List<Message> messages;

    public GroqChatRequest(List<Message> messages) {
        this.messages = messages;
    }

    public static class Message {
        String role;
        String content;

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
}