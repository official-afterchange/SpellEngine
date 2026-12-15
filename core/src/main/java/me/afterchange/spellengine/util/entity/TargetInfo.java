package me.afterchange.spellengine.util.entity;

import me.afterchange.spellengine.SpellData;

public record TargetInfo<T>(T target, SpellData spellData, boolean cancelled) {

	public boolean empty() {
		return target == null;
	}

	public boolean noTarget() {
		return cancelled || target == null;
	}

}
