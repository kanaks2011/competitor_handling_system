package com.example.competitor.ops.dto;

public record DependencyInfo(
        String name,
        String status,
        String message
) {
    public static DependencyInfo ok(String name, String message) {
        return new DependencyInfo(name, "OK", message);
    }

    public static DependencyInfo warning(String name, String message) {
        return new DependencyInfo(name, "WARNING", message);
    }

    public static DependencyInfo error(String name, String message) {
        return new DependencyInfo(name, "ERROR", message);
    }

    public static DependencyInfo disabled(String name, String message) {
        return new DependencyInfo(name, "DISABLED", message);
    }
}
