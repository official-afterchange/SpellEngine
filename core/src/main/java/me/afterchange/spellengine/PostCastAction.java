package me.afterchange.spellengine;

public enum PostCastAction {

	HANDLE_NORMALLY(true, true, true),
	ALREADY_HANDLED(false, false, false),
	NO_MESSAGES(true, true, false),
	NO_REAGENTS(true, false, true),
	NO_COOLDOWN(false, true, true),
	MESSAGES_ONLY(false, false, true),
	REAGENTS_ONLY(false, true, false),
	COOLDOWN_ONLY(true, false, false),
	DELAYED(false, false, false);

	private final boolean cooldown;
	private final boolean reagents;
	private final boolean messages;

	PostCastAction(boolean cooldown, boolean reagents, boolean messages) {
		this.cooldown = cooldown;
		this.reagents = reagents;
		this.messages = messages;
	}

	public boolean setCooldown() {
		return cooldown;
	}

	public boolean chargeReagents() {
		return reagents;
	}

	public boolean sendMessages() {
		return messages;
	}

}
