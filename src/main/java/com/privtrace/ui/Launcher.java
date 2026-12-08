package com.privtrace.ui;

/** Plain main class so the app can also start from a fat JAR (JavaFX needs a non-Application launcher there). */
public final class Launcher {
    private Launcher() {}

    public static void main(String[] args) {
        MainApp.main(args);
    }
}
