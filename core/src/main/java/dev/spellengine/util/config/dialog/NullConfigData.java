package dev.spellengine.util.config.dialog;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import dev.spellengine.util.SpellData;
import dev.spellengine.util.config.ConfigData;

public interface NullConfigData<T> extends ConfigData<T> {

	@Override
	@Nullable
	T get(@NotNull SpellData data);

}
