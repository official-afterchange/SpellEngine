package com.nisovin.magicspells.util;

import com.nisovin.magicspells.PostCastAction;

public record CastResult(PostCastAction action, SpellData data) {
}
