package me.afterchange.spellengine.util;

public record TargetInfo<T>(T target, SpellData spellData, boolean cancelled) {

	public boolean empty() {
		return target == null;
	}

	public boolean noTarget() {
		return cancelled || target == null;
	}

}
