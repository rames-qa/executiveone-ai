package com.executiveone.ai.module;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.executiveone.ai.module.CommandCategory;
import com.executiveone.ai.module.CommandModule;

@SuppressWarnings("unused")
public class NotesManagerModule implements CommandModule {

    private static final Path NOTES_FILE =
            Path.of("executiveone_notes.txt");

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Assign command category
    public CommandCategory category() {
        return CommandCategory.NOTES;
    }

    // Add and save a note
    public String addNote(String text) {

        if (text == null || text.isBlank()) {
            return "ExecutiveOne AI: Please provide a note to save.";
        }

        String clean = text.trim();

        String entry = "[" + LocalDateTime.now().format(FORMATTER)
                + "] " + clean + System.lineSeparator();

        try {
            Files.writeString(
                    NOTES_FILE,
                    entry,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );

            return "ExecutiveOne AI: Your note has been saved successfully: "
                    + clean;

        } catch (IOException e) {
            return "ExecutiveOne AI: Error saving note: " + e.getMessage();
        }
    }

    // Display the latest 10 notes
    public String listNotes() {

        if (!Files.exists(NOTES_FILE)) {
            return "ExecutiveOne AI: No notes found.";
        }

        try {
            List<String> lines =
                    Files.readAllLines(NOTES_FILE, StandardCharsets.UTF_8);

            if (lines.isEmpty()) {
                return "ExecutiveOne AI: No notes found.";
            }

            int start = Math.max(0, lines.size() - 10);

            List<String> recent = lines.subList(start, lines.size());

            List<String> numbered = new ArrayList<>();

            for (int i = 0; i < recent.size(); i++) {
                numbered.add((i + 1) + ". " + recent.get(i));
            }

            return "ExecutiveOne AI - Recent Notes:\n"
                    + String.join("\n", numbered);

        } catch (IOException e) {
            return "ExecutiveOne AI: Error reading notes: "
                    + e.getMessage();
        }
    }

    // Process notes commands
    @Override
    public Optional<String> handleCommand(String command) {

        if (command == null || command.isBlank()) {
            return Optional.empty();
        }

        String cmd = command.trim();
        String lower = cmd.toLowerCase();

        // Display saved notes
        if (lower.equals("show notes")
                || lower.equals("show my notes")
                || lower.equals("read my notes")) {

            return Optional.of(listNotes());
        }

        // Save a note
        if (lower.startsWith("note that ")) {
            return Optional.of(addNote(cmd.substring(10)));
        }

        // Save a note using alternative command
        if (lower.startsWith("make a note that ")) {
            return Optional.of(addNote(cmd.substring(17)));
        }

        // Ask for note content
        if (lower.equals("make a note")
                || lower.equals("make a note.")) {

            return Optional.of(
                    "ExecutiveOne AI: What would you like to note? "
                    + "Use 'note that <text>'."
            );
        }

        return Optional.empty();
    }
}
