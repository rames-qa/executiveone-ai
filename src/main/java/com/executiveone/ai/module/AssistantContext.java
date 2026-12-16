package com.executiveone.ai.module;
	import java.time.Instant;
	import java.time.LocalTime;
	import java.time.ZoneId;

	public class AssistantContext {

	    public enum Mode {
	        PERSONAL,
	        EXECUTIVE
	    }

	    private String userName = "Ramesh";
	    private Mode mode = Mode.EXECUTIVE;
	    private ZoneId zoneId = ZoneId.of("Asia/Kolkata");
	    private boolean inMeeting = false;
	    private boolean focusMode = false;
	    private String nextAgendaItem = null;
	    private String lastCommand = null;
	    private String lastIntent = null;
	    private String pendingAction = null;
	    private Instant lastInteraction = Instant.now();

	    public String getUserName() { return userName; }
	    public void setUserName(String userName) { this.userName = userName; }

	    public Mode getMode() { return mode; }
	    public void setMode(Mode mode) { this.mode = mode; }

	    public ZoneId getZoneId() { return zoneId; }
	    public void setZoneId(ZoneId zoneId) { this.zoneId = zoneId; }

	    public boolean isInMeeting() { return inMeeting; }
	    public void setInMeeting(boolean inMeeting) { this.inMeeting = inMeeting; }

	    public boolean isFocusMode() { return focusMode; }
	    public void setFocusMode(boolean focusMode) { this.focusMode = focusMode; }

	    public String getNextAgendaItem() { return nextAgendaItem; }
	    public void setNextAgendaItem(String nextAgendaItem) { this.nextAgendaItem = nextAgendaItem; }

	    public String getLastCommand() { return lastCommand; }
	    public String getLastIntent() { return lastIntent; }
	    public String getPendingAction() { return pendingAction; }
	    public void setPendingAction(String pendingAction) { this.pendingAction = pendingAction; }

	    public Instant getLastInteraction() { return lastInteraction; }

	    public LocalTime currentLocalTime() {
	        return LocalTime.now(zoneId);
	    }

	    public void recordTurn(String command, String intent) {
	        this.lastCommand = command;
	        this.lastIntent = intent;
	        this.lastInteraction = Instant.now();
	    }
	}

