package com.example.ytrending.model;

import java.util.ArrayList;
import java.util.List;

public class GroqRequest {

    private String model = "llama-3.1-8b-instant";
    private List<Message> messages;

    public GroqRequest(String query) {

        messages = new ArrayList<>();

        String prompt =
                "Respond with ONLY one word: YES or NO.\n"
                        + "Is the following query related to technology, programming, AI, "
                        + "software, web development, cloud computing, cybersecurity, "
                        + "data science or computer science?\n\n"
                        + "Query: " + query;

        messages.add(new Message("user", prompt));
    }

    static class Message {
        String role;
        String content;

        Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
}