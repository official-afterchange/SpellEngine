package me.afterchange.spellengine;

import me.afterchange.spellengine.util.SpellData;

public class SpellCastResult {

	public SpellCastState state;
	public PostCastAction action;
	public SpellData data;

	public SpellCastResult(SpellCastState state, PostCastAction action) {
		this.state = state;
		this.action = action;
		this.data = SpellData.NULL;
	}

	public SpellCastResult(SpellCastState state, PostCastAction action, SpellData data) {
		this.state = state;
		this.action = action;
		this.data = data;
	}

	public boolean success() {
		return state == SpellCastState.NORMAL && action != PostCastAction.ALREADY_HANDLED;
	}

	public boolean fail() {
		return state != SpellCastState.NORMAL || action == PostCastAction.ALREADY_HANDLED;
	}

}
