package dev.spellengine.util;

import dev.spellengine.PostCastAction;

public record CastResult(PostCastAction action, SpellData data) {
}
