package com.executiveone.ai.module;
import java.util.List;
import java.util.Optional;

public class DeviceAssistantModule implements CommandModule {

    private static final List<String> DEVICE_KEYWORDS = List.of(
        "wallet", "notification", "voicemail", "contact",
        "nickname", "translation", "define ", "spell ",
        "capital of", "population of", "weather", "sunrise",
        "sunset", "humidity", "wind", "radio", "music",
        "song", "podcast", "news", "stock", "market cap",
        "flashlight", "volume", "brightness", "bluetooth",
        "dark mode", "low power", "night shift",
        "do not disturb", "camera", "selfie", "sports",
        "reminder", "calendar", "maps", "location", "find my"
    );

    @Override
    public CommandCategory category() {
        return CommandCategory.DEVICE;
    }

    @Override
    public Optional<String> handleCommand(String command) {

        if (command == null || command.trim().isEmpty()) {
            return Optional.empty();
        }

        String input = command.trim();
        String lower = input.toLowerCase();

        boolean matched = DEVICE_KEYWORDS.stream()
                .anyMatch(lower::contains);

        if (matched) {
            return Optional.of(
                "ExecutiveOne AI: I recognized your device-related "
                + "request: '" + input
                + "'. The required device or external integration "
                + "is not connected yet."
            );
        }

        return Optional.empty();
    }
}
