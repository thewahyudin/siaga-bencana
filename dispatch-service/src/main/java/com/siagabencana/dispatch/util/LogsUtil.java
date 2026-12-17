package com.siagabencana.dispatch.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class LogsUtil {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private LogsUtil() {
    }

    public static String generateLogsId() {
        LocalDateTime now = LocalDateTime.now();
        String microseconds = String.format("%06d", now.getNano() / 1000);
        return String.format("%s%s", now.format(FORMATTER), microseconds);
    }
}
