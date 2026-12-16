package com.executiveone.ai.module;
import java.util.Optional;

public interface CommandModule {

    // Returns the category of this command module
    CommandCategory category();

    // Processes the user's command
    Optional<String> handleCommand(String command);

}
