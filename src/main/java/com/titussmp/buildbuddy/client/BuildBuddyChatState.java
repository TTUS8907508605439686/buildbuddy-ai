package com.titussmp.buildbuddy.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class BuildBuddyChatState {
    private static final List<String> LINES = new ArrayList<>();
    private BuildBuddyChatState() {}
    public static synchronized void add(String speaker, String message) {
        LINES.add(speaker + ": " + message);
        while (LINES.size() > 80) LINES.remove(0);
    }
    public static synchronized List<String> lines() {
        return Collections.unmodifiableList(new ArrayList<>(LINES));
    }
}
