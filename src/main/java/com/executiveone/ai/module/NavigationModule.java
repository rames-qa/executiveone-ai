package com.executiveone.ai.module;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

public class NavigationModule implements CommandModule {

    // Generate Google Maps directions URL
    private static String mapsDirectionsUrl(String destination) {

        return "https://www.google.com/maps/dir/?api=1&destination="
                + URLEncoder.encode(destination.trim(), StandardCharsets.UTF_8);
    }

    // Generate Google Maps search URL
    private static String mapsSearchUrl(String place) {

        return "https://www.google.com/maps/search/?api=1&query="
                + URLEncoder.encode(place.trim(), StandardCharsets.UTF_8);
    }

    // Assign module category
    public CommandCategory category() {
        return CommandCategory.NAVIGATION;
    }

    // Process navigation commands
    @Override
    public Optional<String> handleCommand(String command) {

        if (command == null || command.isBlank()) {
            return Optional.empty();
        }

        String cmd = command.trim();
        String lower = cmd.toLowerCase();

        // Display available modules
        if (lower.equals("modules") || lower.equals("menu")
                || lower.equals("navigate") || lower.equals("help")) {

            String categories = Arrays.stream(CommandCategory.values())
                    .map(c -> " - " + c.getLabel()
                            + " [" + c.name().toLowerCase() + "]")
                    .collect(Collectors.joining("\n"));

            return Optional.of(
                    "ExecutiveOne AI Navigation:\n"
                    + categories
                    + "\nCommands:"
                    + "\n- go to search"
                    + "\n- go to navigation"
                    + "\n- directions to Mysore"
                    + "\n- show Bangalore Palace in maps"
                    + "\n- current location"
            );
        }

        // Navigate between modules
        if (lower.startsWith("go to ")
                || lower.startsWith("open module ")
                || lower.startsWith("switch to ")) {

            String target = lower
                    .replaceFirst("^(go to |open module |switch to )", "")
                    .replaceAll("\\s+", " ")
                    .trim();

            for (CommandCategory cat : CommandCategory.values()) {

                String categoryName = cat.name().toLowerCase()
                        .replace('_', ' ');

                String categoryLabel = cat.getLabel().toLowerCase();

                if (categoryName.equals(target)
                        || categoryLabel.equals(target)
                        || categoryLabel.contains(target)) {

                    return Optional.of(
                            "ExecutiveOne AI: Selected module ["
                                    + cat.getLabel() + "]."
                    );
                }
            }

            return Optional.of(
                    "ExecutiveOne AI: Unknown module '" + target
                            + "'. Type 'modules' to see all options."
            );
        }

        // Directions
        if (lower.startsWith("directions to ")) {

            String destination = cmd.substring(14).trim();

            if (destination.isBlank()) {
                return Optional.of("Please specify your destination.");
            }

            return Optional.of(
                    "Directions to " + destination + ":\n"
                            + mapsDirectionsUrl(destination)
            );
        }

        // Search places in Google Maps
        if (lower.startsWith("show ") && lower.endsWith(" in maps")) {

            String place = cmd.substring(5, cmd.length() - 8).trim();

            if (place.isBlank()) {
                return Optional.of("Please specify a place to search.");
            }

            return Optional.of(
                    "Maps search for " + place + ":\n"
                            + mapsSearchUrl(place)
            );
        }

        // Current location
        if (lower.equals("location")
                || lower.equals("location.")
                || lower.equals("current location")
                || lower.equals("current location.")) {

            return Optional.of(
                    "ExecutiveOne AI: Live location access is not connected yet. "
                    + "Please enable location permission to retrieve your current location."
            );
        }

        return Optional.empty();
    }
}
