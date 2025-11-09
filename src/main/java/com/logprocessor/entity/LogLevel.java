package com.logprocessor.entity;

public enum LogLevel {
    INFO("Info"),
    WARN("Warn"),
    DEBUG("Debug"),
    ERROR("Error"),
    UNKNOWN("Unknown")
    ;

    private final String label;

    LogLevel(String label) {
        this.label = label;
    }
}
