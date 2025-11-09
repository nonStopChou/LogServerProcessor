package com.logprocessor.entity.bo;

import com.logprocessor.entity.LogLevel;

import java.time.LocalDateTime;

public record LogEntry (
        LocalDateTime timestamp,
        LogLevel logLevel,
        String uuid,
        String message) {
}
