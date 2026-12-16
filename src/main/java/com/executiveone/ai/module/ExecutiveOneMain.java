package com.executiveone.ai.module;
import java.util.Map;
import java.util.Optional;

public class ExecutiveOneMain implements CommandModule {

    private static final Map<String, String> RESPONSES = Map.ofEntries(

        Map.entry("weather",
            "ExecutiveOne AI: Weather service integration is required to retrieve live weather."),

        Map.entry("bluetooth",
            "ExecutiveOne AI: Bluetooth control requires device-level integration."),

        Map.entry("flashlight",
            "ExecutiveOne AI: Flashlight control requires supported device integration."),

        Map.entry("volume",
            "ExecutiveOne AI: Volume control requires operating-system integration."),

        Map.entry("brightness",
            "ExecutiveOne AI: Brightness control requires operating-system integration."),

        Map.entry("notification",
            "ExecutiveOne AI: Notification access requires device permissions."),

        Map.entry("calendar",
            "ExecutiveOne AI: Calendar integration is required to manage your events."),

        Map.entry("reminder",
            "ExecutiveOne AI: Reminder integration is required to schedule notifications."),

        Map.entry("location",
            "ExecutiveOne AI: Location access requires your permission."),

        Map.entry("camera",
            "ExecutiveOne AI: Camera access requires your permission."),

        Map.entry("music",
            "ExecutiveOne AI: Music playback requires a connected music service."),

        Map.entry("stock",
            "ExecutiveOne AI: Live stock information requires a market-data service."),

        Map.entry("translate",
            "ExecutiveOne AI: Translation service integration is required."),

        Map.entry("news",
            "ExecutiveOne AI: Live news requires a news-service integration.")
    );

    // Command category
    @Override
    public CommandCategory category() {

        return CommandCategory.DEVICE;
    }

    // Process device and service commands
    @Override
    public Optional<String> handleCommand(String command) {

        if (command == null || command.isBlank()) {
            return Optional.empty();
        }

        String text = command.toLowerCase().trim();

        for (Map.Entry<String, String> entry : RESPONSES.entrySet()) {

            String keyword = entry.getKey();

            if (text.contains(keyword)) {

                return Optional.of(entry.getValue());
            }
        }

        return Optional.empty();
    }
}
