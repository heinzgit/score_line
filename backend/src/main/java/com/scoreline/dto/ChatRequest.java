package com.scoreline.dto;

import java.util.List;

public class ChatRequest {
    private String message;
    private List<ChatMessage> history;
    private String districtName;
    private Integer score;
    private String juniorHighName;
    private Integer year;

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public List<ChatMessage> getHistory() { return history; }
    public void setHistory(List<ChatMessage> history) { this.history = history; }
    public String getDistrictName() { return districtName; }
    public void setDistrictName(String districtName) { this.districtName = districtName; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public String getJuniorHighName() { return juniorHighName; }
    public void setJuniorHighName(String juniorHighName) { this.juniorHighName = juniorHighName; }
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public static class ChatMessage {
        private String role;
        private String content;

        public ChatMessage() {}
        public ChatMessage(String role, String content) {
            this.role = role;
            this.content = content;
        }

        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }
}