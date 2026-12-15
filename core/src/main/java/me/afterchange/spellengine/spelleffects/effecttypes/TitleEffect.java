package me.afterchange.spellengine.spelleffects.effecttypes;

import java.time.Duration;

import net.kyori.adventure.title.Title;
import net.kyori.adventure.text.Component;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.TimeUtil;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.util.config.ConfigDataUtil;
import me.afterchange.spellengine.util.entity.PlayerUtil;
import me.afterchange.spellengine.util.text.ComponentUtil;

@Name("title")
public class TitleEffect extends SpellEffect {

	private String title;
	private String subtitle;
	private ConfigData<Title.Times> times;
	private ConfigData<Boolean> broadcast;
	private ConfigData<Boolean> useViewerAsTarget;
	private ConfigData<Boolean> useViewerAsDefault;

	private static Duration millisOfTicks(int ticks) {
		return Duration.ofMillis(TimeUtil.MILLISECONDS_PER_SECOND * (ticks / TimeUtil.TICKS_PER_SECOND));
	}

	@Override
	protected void loadFromConfig(ConfigurationSection config) {
		title = config.getString("title", "");
		subtitle = config.getString("subtitle", "");

		ConfigData<Integer> fadeIn = ConfigDataUtil.getInteger(config, "fade-in", 10);
		ConfigData<Integer> stay = ConfigDataUtil.getInteger(config, "stay", 40);
		ConfigData<Integer> fadeOut = ConfigDataUtil.getInteger(config, "fade-out", 10);
		if (fadeIn.isConstant() && stay.isConstant() && fadeOut.isConstant()) {
			Title.Times times = Title.Times.times(
				millisOfTicks(fadeIn.get()),
				millisOfTicks(stay.get()),
				millisOfTicks(fadeOut.get())
			);

			this.times = data -> times;
		} else {
			times = data -> Title.Times.times(
				millisOfTicks(fadeIn.get(data)),
				millisOfTicks(stay.get(data)),
				millisOfTicks(fadeOut.get(data))
			);
		}

		broadcast = ConfigDataUtil.getBoolean(config, "broadcast", false);
		useViewerAsTarget = ConfigDataUtil.getBoolean(config, "use-viewer-as-target", false);
		useViewerAsDefault = ConfigDataUtil.getBoolean(config, "use-viewer-as-default", true);
	}

	@Override
	protected Runnable playEffectEntity(Entity entity, SpellData data) {
		if (broadcast.get(data)) PlayerUtil.forEachPlayerOnline(player -> send(player, data));
		else if (entity instanceof Player player) send(player, data);
		return null;
	}

	private void send(Player player, SpellData data) {
		if (useViewerAsTarget.get(data)) data = data.target(player);
		if (useViewerAsDefault.get(data)) data = data.recipient(player);

		Component titleComponent = ComponentUtil.getMiniMessage(title, data.recipient(), data);
		Component subtitleComponent = ComponentUtil.getMiniMessage(subtitle, data.recipient(), data);
		player.showTitle(Title.title(titleComponent, subtitleComponent, times.get(data)));
	}

}
