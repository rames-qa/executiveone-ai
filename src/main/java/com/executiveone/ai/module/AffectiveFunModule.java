package com.executiveone.ai.module;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

public class AffectiveFunModule implements CommandModule {

    private static final List<String> JOKES = List.of(
        "Why do programmers prefer dark mode? Because light attracts bugs.",
        "Why did the QA engineer walk into a bar? To test if it could handle zero, one, and many orders."
    );

    private static final Map<String, String> GREETINGS = Map.of(
        "hi", "ExecutiveOne AI: Hi there! How can I help?",
        "hello", "ExecutiveOne AI: Hello! Ready when you are.",
        "hello world", "ExecutiveOne AI: Hello, world! ExecutiveOne AI is online.",
        "good morning", "ExecutiveOne AI: Good morning! Have a productive day.",
        "good afternoon", "ExecutiveOne AI: Good afternoon!",
        "good evening", "ExecutiveOne AI: Good evening!",
        "good night", "ExecutiveOne AI: Good night! Rest well.",
        "good luck", "ExecutiveOne AI: Good luck—you have got this!",
        "i am tired", "ExecutiveOne AI: Sounds like a good time for a short break or a stretch.",
        "i am drunk", "ExecutiveOne AI: Please do not drive. Book a cab or arrange a designated driver."
    );

    @Override
    public CommandCategory category() {
        return CommandCategory.AFFECTIVE;
    }

    @Override
    public Optional<String> handleCommand(String command) {

        if (command == null || command.trim().isEmpty()) {
            return Optional.empty();
        }

        String cmd = command.trim().toLowerCase();

        if (GREETINGS.containsKey(cmd)) {
            return Optional.of(GREETINGS.get(cmd));
        }

        if (cmd.contains("joke")) {
            String joke = JOKES.get(
                ThreadLocalRandom.current().nextInt(JOKES.size())
            );

            return Optional.of("ExecutiveOne AI: " + joke);
        }

        if (cmd.contains("rock, paper, scissors")) {
            List<String> choices = List.of("Rock", "Paper", "Scissors");

            String choice = choices.get(
                ThreadLocalRandom.current().nextInt(choices.size())
            );

            return Optional.of("ExecutiveOne AI: I choose " + choice + "!");
        }

        if (cmd.contains("hungry") || cmd.contains("peckish")) {
            return Optional.of(
                "ExecutiveOne AI: Searching for nearby restaurants and food options."
            );
        }

        return Optional.empty();
    }
}
