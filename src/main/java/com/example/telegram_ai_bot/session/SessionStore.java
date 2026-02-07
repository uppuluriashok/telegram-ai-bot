package com.example.telegram_ai_bot.session;

import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

@Component
public class SessionStore {

    private final ConcurrentHashMap<Long, ChatSession> sessions = new ConcurrentHashMap<>();

    public ChatSession getSession(Long chatId) {
        return sessions.computeIfAbsent(chatId, k -> new ChatSession());
    }
}
