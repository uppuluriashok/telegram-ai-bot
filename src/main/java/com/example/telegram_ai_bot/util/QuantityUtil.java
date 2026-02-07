package com.example.telegram_ai_bot.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class QuantityUtil {

    private static final Pattern QTY_PATTERN =
            Pattern.compile("\\b(\\d+)\\b");

    public static Integer extractQuantity(String message) {
        Matcher m = QTY_PATTERN.matcher(message);
        return m.find() ? Integer.parseInt(m.group(1)) : null;
    }
}
