package com.executiveone.ai.module;
import java.util.Optional;
public class GreetingModule implements CommandModule {

    @Override
    public CommandCategory category() {
        return CommandCategory.AFFECTIVE;
    }

    @Override
    public Optional<String> handleCommand(String command) {

        if (command == null || command.isBlank()) {
            return Optional.empty();
        }

        String input = command.trim().toLowerCase();

        switch (input) {

            case "hello":
            case "hi":
            case "hey":
                return Optional.of(
                    "Hello! Welcome to ExecutiveOne AI. "
                    + "How can I assist you today?"
                );

            case "good morning":
                return Optional.of(
                    "Good morning! Wishing you a productive day."
                );

            case "good afternoon":
                return Optional.of(
                    "Good afternoon! How may I help you?"
                );

            case "good evening":
                return Optional.of(
                    "Good evening! How can I assist you?"
                );

            case "how are you":
                return Optional.of(
                    "I am doing well and ready to assist you!"
                );

            default:

                if (input.matches("i am .+")) {
                    String name = command.trim().substring(5).trim();

                    return Optional.of(
                        "Nice to meet you, " + name
                        + "! I am ExecutiveOne AI, your personal secretary."
                    );
                }

                if (input.matches("my name is .+")) {
                    String name = command.trim().substring(11).trim();

                    return Optional.of(
                        "Nice to meet you, " + name
                        + "! How can I help you today?"
                    );
                }

                return Optional.empty();
        }
    }
}
