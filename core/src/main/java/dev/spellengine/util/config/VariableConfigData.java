package dev.spellengine.util.config;

public interface VariableConfigData<T> extends ConfigData<T> {

	@Override
	default boolean isConstant() {
		return false;
	}

}
