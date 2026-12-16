package com.executiveone.ai.module;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

public class AffectiveFunModule implements CommandModule {

    private static final List<String> JOKES = List.of(
        "Why do programmers prefer dark mode? Because light attracts bugs.",
        "Why did the QA engineer walk into a bar? To test if it could handle zero, one, and many orders.",
        "An executive's calendar is just Jenga—pull one block and everything shifts."
    );

    private static final List<String> RPS_CHOICES = List.of("Rock", "Paper", "Scissors");

    private static final Pattern GREETING_RE =
        Pattern.compile("^(hi|hello|hey|yo|good morning|good afternoon|good evening|good night)\\b.*");
    private static final Pattern TIRED_RE =
        Pattern.compile(".*\\b(tired|exhausted|burnt out|burned out|sleepy|drained|beat)\\b.*");
    private static final Pattern STRESSED_RE =
        Pattern.compile(".*\\b(stressed|overwhelmed|anxious|swamped|hectic)\\b.*");
    private static final Pattern DRUNK_RE =
        Pattern.compile(".*\\b(drunk|tipsy|wasted|had a few drinks)\\b.*");
    private static final Pattern HUNGRY_RE =
        Pattern.compile(".*\\b(hungry|peckish|starving|need food|grab a bite|lunch|dinner|coffee)\\b.*");
    private static final Pattern BRIEFING_RE =
        Pattern.compile(".*\\b(briefing|catch me up|my status|how is my day|what is my status|executive check)\\b.*");
    private static final Pattern AFFIRMATIVE_RE =
        Pattern.compile("^(yes|yeah|yep|sure|do it|go ahead|please do)\\b.*");
    private static final Pattern NEGATIVE_RE =
        Pattern.compile("^(no|nope|not now|skip|cancel)\\b.*");

    @Override
    public CommandCategory category() {
        return CommandCategory.AFFECTIVE;
    }

    @Override
    public Optional<String> handleCommand(String command) {
        return handleCommand(command, new AssistantContext());
    }

    @Override
    public Optional<String> handleCommand(String command, AssistantContext ctx) {
        if (command == null || command.isBlank()) {
            return Optional.empty();
        }

        AssistantContext state = (ctx != null) ? ctx : new AssistantContext();
        String cmd = command.trim().toLowerCase();

        // 1. Handle pending follow-up from previous turn
        if (state.getPendingAction() != null) {
            if (AFFIRMATIVE_RE.matcher(cmd).matches()) {
                String action = state.getPendingAction();
                state.setPendingAction(null);
                state.recordTurn(command, "FOLLOWUP_CONFIRM");
                return Optional.of(executePendingAction(action, state));
            }
            if (NEGATIVE_RE.matcher(cmd).matches()) {
                state.setPendingAction(null);
                state.recordTurn(command, "FOLLOWUP_DECLINE");
                return Optional.of("ExecutiveOne AI: Understood—left as is.");
            }
        }

        // 2. Mode & state toggles (Personal vs. Executive Secretary)
        if (cmd.contains("personal mode") || cmd.contains("switch to personal")) {
            state.setMode(AssistantContext.Mode.PERSONAL);
            state.recordTurn(command, "MODE_PERSONAL");
            return Optional.of("ExecutiveOne AI: Switched to Personal mode.");
        }
        if (cmd.contains("executive mode") || cmd.contains("work mode") || cmd.contains("switch to executive")) {
            state.setMode(AssistantContext.Mode.EXECUTIVE);
            state.recordTurn(command, "MODE_EXECUTIVE");
            return Optional.of("ExecutiveOne AI: Switched to Executive Secretary mode.");
        }
        if (cmd.contains("in a meeting") || cmd.contains("starting meeting") || cmd.contains("join meeting")) {
            state.setInMeeting(true);
            state.setFocusMode(true);
            state.recordTurn(command, "MEETING_ON");
            return Optional.of("ExecutiveOne AI: Marked you as in a meeting and enabled focus mode. I will keep responses concise.");
        }
        if (cmd.contains("out of meeting") || cmd.contains("meeting ended") || cmd.contains("free now")) {
            state.setInMeeting(false);
            state.setFocusMode(false);
            state.recordTurn(command, "MEETING_OFF");
            return Optional.of("ExecutiveOne AI: Welcome back—meeting status cleared. Ready for your next priority.");
        }

        // 3. Duty-of-care safety check
        if (DRUNK_RE.matcher(cmd).matches()) {
            state.recordTurn(command, "SAFETY_IMPAIRED");
            return Optional.of(
                "ExecutiveOne AI: Please do not drive. Consider booking a cab or setting a reminder to get home safely."
            );
        }

        // 4. Contextual briefing / status check
        if (BRIEFING_RE.matcher(cmd).matches()) {
            state.recordTurn(command, "BRIEFING");
            String agenda = (state.getNextAgendaItem() != null)
                ? "Next agenda item: " + state.getNextAgendaItem() + ". "
                : "No upcoming agenda item stored in context. ";
            String status = state.isInMeeting() ? "Currently in a meeting." : "Available.";
            return Optional.of(
                "ExecutiveOne AI [" + state.getMode() + "]: " + status + " " + agenda
                + "What would you like to tackle first?"
            );
        }

        // 5. Time- & mode-aware greetings
        if (GREETING_RE.matcher(cmd).matches()) {
            state.recordTurn(command, "GREETING");
            return Optional.of(buildGreeting(state));
        }

        // 6. Energy & stress management with actionable follow-up
        if (TIRED_RE.matcher(cmd).matches()) {
            state.setPendingAction("ENABLE_FOCUS_BREAK");
            state.recordTurn(command, "ENERGY_TIRED");
            return Optional.of(
                "ExecutiveOne AI: Sounds like you are running low on energy. Want me to put you in focus/break mode for a short reset?"
            );
        }

        if (STRESSED_RE.matcher(cmd).matches()) {
            state.recordTurn(command, "STRESS_CHECK");
            return Optional.of(
                "ExecutiveOne AI: Let's narrow things down. Name your single highest-priority item right now, and we can sequence the rest."
            );
        }

        // 7. Food & refreshments awareness
        if (HUNGRY_RE.matcher(cmd).matches()) {
            state.recordTurn(command, "HUNGRY");
            String timing = state.isInMeeting()
                ? " (You are currently marked in a meeting, so plan around that.)"
                : "";
            return Optional.of(
                "ExecutiveOne AI: Searching for nearby food and refreshment options" + timing + "."
            );
        }

        // 8. Jokes & games
        if (cmd.contains("joke")) {
            state.recordTurn(command, "JOKE");
            String joke = JOKES.get(ThreadLocalRandom.current().nextInt(JOKES.size()));
            return Optional.of("ExecutiveOne AI: " + joke);
        }

        if (cmd.contains("rock, paper, scissors") || cmd.contains("rock paper scissors")) {
            state.recordTurn(command, "RPS");
            String choice = RPS_CHOICES.get(ThreadLocalRandom.current().nextInt(RPS_CHOICES.size()));
            return Optional.of("ExecutiveOne AI: I choose " + choice + "!");
        }

        if (cmd.contains("good luck")) {
            state.recordTurn(command, "GOOD_LUCK");
            return Optional.of("ExecutiveOne AI: Good luck—you have got this!");
        }

        return Optional.empty();
    }

    private String buildGreeting(AssistantContext ctx) {
        LocalTime now = ctx.currentLocalTime();
        String salutation;
        if (now.isBefore(LocalTime.NOON)) {
            salutation = "Good morning";
        } else if (now.isBefore(LocalTime.of(17, 0))) {
            salutation = "Good afternoon";
        } else if (now.isBefore(LocalTime.of(22, 0))) {
            salutation = "Good evening";
        } else {
            salutation = "Working late";
        }

        if (ctx.isInMeeting()) {
            return "ExecutiveOne AI: " + salutation + ", " + ctx.getUserName()
                + ". I see you are in a meeting—keeping things brief.";
        }

        String roleHint = (ctx.getMode() == AssistantContext.Mode.EXECUTIVE)
            ? "Executive Secretary ready. How can I help organize your day?"
            : "Hi there! How can I help?";

        return "ExecutiveOne AI: " + salutation + ", " + ctx.getUserName() + "! " + roleHint;
    }

    private String executePendingAction(String action, AssistantContext ctx) {
        if ("ENABLE_FOCUS_BREAK".equals(action)) {
            ctx.setFocusMode(true);
            return "ExecutiveOne AI: Focus mode enabled. Take a breather—let me know when you are ready to resume.";
        }
        return "ExecutiveOne AI: Done.";
    }
}