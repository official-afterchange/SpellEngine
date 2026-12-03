package me.afterchange.spellengine.util.config.dialog.types;

import org.jetbrains.annotations.NotNull;

import org.bukkit.configuration.ConfigurationSection;

import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.type.DialogType;

import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.util.config.ConfigDataUtil;
import me.afterchange.spellengine.util.config.dialog.Debugger;
import me.afterchange.spellengine.util.config.dialog.BuildContext;
import me.afterchange.spellengine.util.config.dialog.NullConfigData;
import me.afterchange.spellengine.util.config.dialog.action.ActionButtonBuilder;

@SuppressWarnings("UnstableApiUsage")
public class ServerListTypeBuilder extends BuildContext<DialogType> {

	private final ConfigurationSection config;
	private final String basePath;

	protected static NullConfigData<DialogType> create(Debugger debugger, ConfigurationSection config, String basePath) {
		return new ServerListTypeBuilder(debugger, config, basePath).build();
	}

	private ServerListTypeBuilder(Debugger debugger, ConfigurationSection config, String basePath) {
		super(debugger);
		this.config = config;
		this.basePath = basePath;
	}

	@Override
	protected @NotNull NullConfigData<DialogType> build() {
		ConfigurationSection exitSection = config.getConfigurationSection("exit");
		NullConfigData<ActionButton> exit = ActionButtonBuilder.createOptional(debugger, exitSection, basePath, "exit");

		ConfigData<Integer> columns = ConfigDataUtil.getInteger(config, "columns", 2);
		ConfigData<Integer> buttonWidth = ConfigDataUtil.getInteger(config, "button-width", 150);

		return data -> {
			try {
				return DialogType.serverLinks(exit.get(data), columns.get(data), buttonWidth.get(data));
			} catch (IllegalArgumentException e) {
				debugger.cast("Invalid '" + basePath + "': " + e.getMessage());
				return null;
			}
		};
	}

}
