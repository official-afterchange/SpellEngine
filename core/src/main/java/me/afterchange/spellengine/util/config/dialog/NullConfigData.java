package me.afterchange.spellengine.util.config.dialog;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.util.config.ConfigData;

public interface NullConfigData<T> extends ConfigData<T> {

	@Override
	@Nullable
	T get(@NotNull SpellData data);

}
