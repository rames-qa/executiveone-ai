package com.executiveone.ai.module;

public enum CommandCategory {

    NAVIGATION("Navigation & Maps"),
    AFFECTIVE("Affective & Fun"),
    SECRETARY("Personal & Executive Secretary"),
    SEARCH("Web & Reference Search"),
    NOTES("Notes"),
    CLOCK("Clock, Timer & Alarms"),
    MATH("Math & Utilities"),
    DEVICE("Device & Assistant");

    private final String label;

    CommandCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}