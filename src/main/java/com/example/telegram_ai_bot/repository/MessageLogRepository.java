package com.example.telegram_ai_bot.repository;

import com.example.telegram_ai_bot.entity.MessageLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageLogRepository extends JpaRepository<MessageLog, Long> {
}
