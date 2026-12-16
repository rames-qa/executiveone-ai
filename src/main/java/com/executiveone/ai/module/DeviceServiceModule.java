package com.executiveone.ai.module;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class DeviceServiceModule implements CommandModule {

    private static final Map<String, String> RESPONSES =
            new LinkedHashMap<>();

    static {
        RESPONSES.put("weather",
                "ExecutiveOne AI: Weather service integration is required to retrieve live weather.");

        RESPONSES.put("bluetooth",
                "ExecutiveOne AI: Bluetooth control requires device-level integration.");

        RESPONSES.put("flashlight",
                "ExecutiveOne AI: Flashlight control requires supported device integration.");

        RESPONSES.put("volume",
                "ExecutiveOne AI: Volume control requires operating-system integration.");

        RESPONSES.put("brightness",
                "ExecutiveOne AI: Brightness control requires operating-system integration.");

        RESPONSES.put("notification",
                "ExecutiveOne AI: Notification access requires device permissions.");

        RESPONSES.put("calendar",
                "ExecutiveOne AI: Calendar integration is required to manage your events.");

        RESPONSES.put("reminder",
                "ExecutiveOne AI: Reminder integration is required to schedule notifications.");

        RESPONSES.put("location",
                "ExecutiveOne AI: Location access requires your permission.");

        RESPONSES.put("camera",
                "ExecutiveOne AI: Camera access requires your permission.");

        RESPONSES.put("music",
                "ExecutiveOne AI: Music playback requires a connected music service.");

        RESPONSES.put("stock",
                "ExecutiveOne AI: Live stock information requires a market-data service.");

        RESPONSES.put("translate",
                "ExecutiveOne AI: Translation service integration is required.");

        RESPONSES.put("news",
                "ExecutiveOne AI: Live news requires a news-service integration.");
    }

    @Override
    public CommandCategory category() {
        return CommandCategory.DEVICE;
    }

    @Override
    public Optional<String> handleCommand(String command) {

        if (command == null || command.isBlank()) {
            return Optional.empty();
        }

        String text = command.toLowerCase().trim();

        for (Map.Entry<String, String> entry : RESPONSES.entrySet()) {

            if (text.contains(entry.getKey())) {
                return Optional.of(entry.getValue());
            }
        }

        return Optional.empty();
    }
}
