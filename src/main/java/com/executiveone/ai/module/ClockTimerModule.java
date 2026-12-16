package com.executiveone.ai.module;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ClockTimerModule implements CommandModule {

    private static final Pattern TIMER_PATTERN =
            Pattern.compile(
                    "^set timer for\\s+(\\d+)\\s*(second|seconds|minute|minutes)$"
            );

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("hh:mm:ss a (yyyy-MM-dd)");

    private static final ScheduledExecutorService TIMER_SERVICE =
            Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "ExecutiveOne-Timer");
                thread.setDaemon(true);
                return thread;
            });

    @Override
    public CommandCategory category() {
        return CommandCategory.CLOCK;
    }

    @Override
    public Optional<String> handleCommand(String command) {

        if (command == null || command.trim().isEmpty()) {
            return Optional.empty();
        }

        String cmd = command.trim().toLowerCase();

        // Current time
        if (cmd.equals("time")
                || cmd.equals("time.")
                || cmd.equals("current time")
                || cmd.equals("current time.")) {

            String now = LocalDateTime.now().format(TIME_FORMATTER);

            return Optional.of(
                    "ExecutiveOne AI: Current local time is " + now + "."
            );
        }

        // Timer
        Matcher timerMatcher = TIMER_PATTERN.matcher(cmd);

        if (timerMatcher.matches()) {

            try {
                long value = Long.parseLong(timerMatcher.group(1));
                String unit = timerMatcher.group(2);

                if (value <= 0) {
                    return Optional.of(
                            "ExecutiveOne AI: Please specify a timer duration greater than zero."
                    );
                }

                long seconds = unit.startsWith("minute")
                        ? Math.multiplyExact(value, 60L)
                        : value;

                TIMER_SERVICE.schedule(
                        () -> System.out.println(
                                "ExecutiveOne AI: Your " + value + " "
                                        + unit + " timer has completed!"
                        ),
                        seconds,
                        TimeUnit.SECONDS
                );

                return Optional.of(
                        "ExecutiveOne AI: Timer successfully configured for "
                                + value + " " + unit + "."
                );

            } catch (NumberFormatException | ArithmeticException e) {

                return Optional.of(
                        "ExecutiveOne AI: Invalid or excessively large timer duration."
                );
            }
        }

        // Alarm
        if (cmd.contains("alarm")) {
            return Optional.of(
                    "ExecutiveOne AI: Alarm functionality is not yet implemented."
            );
        }

        // Stopwatch
        if (cmd.contains("stopwatch")) {
            return Optional.of(
                    "ExecutiveOne AI: Stopwatch functionality is not yet implemented."
            );
        }

        return Optional.empty();
    }
}
