package com.executiveone.ai;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import com.executiveone.ai.module.AffectiveFunModule;
import com.executiveone.ai.module.AssistantConfig;
import com.executiveone.ai.module.AssistantContext;
import com.executiveone.ai.module.ClockTimerModule;
import com.executiveone.ai.module.CommandModule;
import com.executiveone.ai.module.DeviceAssistantModule;
import com.executiveone.ai.module.DeviceServiceModule;
import com.executiveone.ai.module.GreetingModule;
import com.executiveone.ai.module.MathUtilsModule;
import com.executiveone.ai.module.NavigationModule;
import com.executiveone.ai.module.NotesManagerModule;
import com.executiveone.ai.module.SearchWebModule;
public class ExecutiveOneMain {
    private static final AssistantContext CONTEXT = new AssistantContext();
    // Register all application modules (order matters for overlapping keywords)
    private static final List<CommandModule> MODULES = List.of(
        new AffectiveFunModule(),
        new GreetingModule(),
        new ClockTimerModule(),
        new DeviceServiceModule(),
        new DeviceAssistantModule(),
        new MathUtilsModule(),
        new NavigationModule(),
        new NotesManagerModule(),
        
        new SearchWebModule()
    );

    public static String dispatch(String input) {

        if (input == null || input.isBlank()) {
            return "Please enter a command.";
        }

        String command = input.trim();

        if (command.equalsIgnoreCase("about")) {
            return AssistantConfig.ASSISTANT_NAME
                    + " | Version: " + AssistantConfig.VERSION
                    + " | " + AssistantConfig.ASSISTANT_TYPE
                    + " | Mode: " + CONTEXT.getMode();
        }

        if (command.equalsIgnoreCase("context") || command.equalsIgnoreCase("status")) {
            return "ExecutiveOne AI Context -> Mode: " + CONTEXT.getMode()
                    + ", InMeeting: " + CONTEXT.isInMeeting()
                    + ", FocusMode: " + CONTEXT.isFocusMode()
                    + ", LastIntent: " + CONTEXT.getLastIntent()
                    + ", NextAgenda: " + (CONTEXT.getNextAgendaItem() != null ? CONTEXT.getNextAgendaItem() : "None");
        }

        if (command.equalsIgnoreCase("modules")) {
            StringBuilder result = new StringBuilder(
                "Available modules:\n"
            );

            MODULES.forEach(module ->
                result.append("- ")
                      .append(module.category().getLabel())
                      .append("\n")
            );

            return result.toString();
        }

        for (CommandModule module : MODULES) {
            Optional<String> response = module.handleCommand(command, CONTEXT);
            if (response.isPresent()) {
                return response.get();
            }
        }

        return "Command not recognized. Type 'modules' for available commands.";
    }

    public static void main(String[] args) {

        System.out.println("==================================");
        System.out.println("Welcome to " + AssistantConfig.ASSISTANT_NAME);
        System.out.println("Version: " + AssistantConfig.VERSION);
        System.out.println(AssistantConfig.ASSISTANT_TYPE);
        System.out.println("==================================");

        try (Scanner scanner = new Scanner(System.in)) {

            while (true) {

                System.out.print("You> ");

                if (!scanner.hasNextLine()) {
                    break;
                }

                String line = scanner.nextLine().trim();

                if (line.equalsIgnoreCase("exit")
                        || line.equalsIgnoreCase("quit")) {

                    System.out.println(
                        "ExecutiveOne AI: Goodbye!"
                    );
                    break;
                }

                if (!line.isEmpty()) {
                    System.out.println(dispatch(line));
                }
            }
        }
    }
}