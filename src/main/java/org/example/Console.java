package org.example;

public final class Console {
    private Console() {
    }

    public static void log(String message) {
        System.out.println(message);
    }

    public static void logError(String message) {
        System.err.println(message);
    }

    public static void waitForExit() {
        System.out.println("Нажмите Enter для выхода...");
        try {
            System.in.read();
        } catch (Exception ignored) {
        }
    }
}
