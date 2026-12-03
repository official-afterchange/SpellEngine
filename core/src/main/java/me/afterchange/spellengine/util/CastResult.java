package me.afterchange.spellengine.util;

import me.afterchange.spellengine.PostCastAction;

public record CastResult(PostCastAction action, SpellData data) {
}
