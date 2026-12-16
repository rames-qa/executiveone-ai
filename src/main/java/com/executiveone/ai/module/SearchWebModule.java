package com.executiveone.ai.module;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

public class SearchWebModule implements CommandModule {

    private static String encode(String text) {
        return URLEncoder.encode(
            text.trim(),
            StandardCharsets.UTF_8
        );
    }

    @Override
    public CommandCategory category() {
        return CommandCategory.SEARCH;
    }

    @Override
    public Optional<String> handleCommand(String command) {

        if (command == null || command.trim().isEmpty()) {
            return Optional.empty();
        }

        String cmd = command.trim();
        String lower = cmd.toLowerCase();

        if (lower.startsWith("web search ")) {
            return Optional.of(
                "Google Search URL: https://www.google.com/search?q="
                + encode(cmd.substring(11))
            );
        }

        if (lower.startsWith("youtube search ")) {
            return Optional.of(
                "YouTube Search URL: https://www.youtube.com/results?search_query="
                + encode(cmd.substring(15))
            );
        }

        if (lower.startsWith("bing search ")) {
            return Optional.of(
                "Bing Search URL: https://www.bing.com/search?q="
                + encode(cmd.substring(12))
            );
        }

        if (lower.startsWith("search yahoo for ")) {
            return Optional.of(
                "Yahoo Search URL: https://search.yahoo.com/search?p="
                + encode(cmd.substring(17))
            );
        }

        if (lower.startsWith("search duck duck go for ")) {
            return Optional.of(
                "DuckDuckGo URL: https://duckduckgo.com/?q="
                + encode(cmd.substring(24))
            );
        }

        if (lower.startsWith("ask wikipedia about ")) {
            return Optional.of(
                "Wikipedia URL: https://en.wikipedia.org/wiki/"
                + encode(cmd.substring(20).trim().replace(" ", "_"))
            );
        }

        return Optional.empty();
    }
}
