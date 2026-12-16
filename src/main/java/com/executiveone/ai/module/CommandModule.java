package com.executiveone.ai.module;

import java.util.Optional;

public interface CommandModule {

    CommandCategory category();

    Optional<String> handleCommand(String command);

    default Optional<String> handleCommand(String command, AssistantContext context) {
        return handleCommand(command);
    }
}