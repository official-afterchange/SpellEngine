package me.afterchange.spellengine.spelleffects.effecttypes;

import java.util.Set;
import java.util.HashSet;
import java.util.TreeSet;
import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

import org.joml.Vector3f;
import org.joml.Quaternionf;

import net.kyori.adventure.text.Component;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Display;
import org.bukkit.entity.TextDisplay;
import org.bukkit.util.Transformation;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.util.config.ConfigDataUtil;

/**
 * A text that pops up, rises and fades out: damage numbers, heals, "Dodged!"...
 */
@Name("floatingtext")
public class FloatingTextEffect extends SpellEffect {

	public enum Visibility {

		EVERYONE,
		CASTER,
		TARGET

	}

	private static final Set<FloatingText> texts = new HashSet<>();

	/** Below this opacity, the client would draw the text fully opaque again. */
	private static final int MIN_OPACITY = 26;

	/**
	 * Ticks between two positions sent to the client after the pop: it moves the text smoothly between them. Sending
	 * one every tick made the text stutter whenever a packet came late.
	 */
	private static final int STEP = 4;

	private ConfigData<Component> text;

	private ConfigData<Integer> duration;
	private ConfigData<Float> rise;
	private ConfigData<Float> spread;

	private ConfigData<Float> scale;
	private ConfigData<Integer> popDuration;
	private ConfigData<Float> popScale;
	private ConfigData<Integer> fadeDuration;

	private ConfigData<Display.Billboard> billboard;
	private ConfigData<Color> background;
	private ConfigData<Boolean> shadow;
	private ConfigData<Boolean> seeThrough;
	private ConfigData<Boolean> fullBright;

	private ConfigData<Visibility> visibleTo;

	@Override
	protected void loadFromConfig(ConfigurationSection config) {
		text = ConfigDataUtil.getComponent(config, "text", Component.empty());

		duration = ConfigDataUtil.getInteger(config, "duration", 30);
		rise = ConfigDataUtil.getFloat(config, "rise", 1);
		spread = ConfigDataUtil.getFloat(config, "spread", 0);

		scale = ConfigDataUtil.getFloat(config, "scale", 1);
		popDuration = ConfigDataUtil.getInteger(config, "pop-duration", 4);
		popScale = ConfigDataUtil.getFloat(config, "pop-scale", 1.3f);
		fadeDuration = ConfigDataUtil.getInteger(config, "fade-duration", 10);

		billboard = ConfigDataUtil.getEnum(config, "billboard", Display.Billboard.class, Display.Billboard.CENTER);
		background = ConfigDataUtil.getARGBColor(config, "background", Color.fromARGB(0, 0, 0, 0));
		shadow = ConfigDataUtil.getBoolean(config, "shadow", true);
		seeThrough = ConfigDataUtil.getBoolean(config, "see-through", false);
		fullBright = ConfigDataUtil.getBoolean(config, "full-bright", true);

		visibleTo = ConfigDataUtil.getEnum(config, "visible-to", Visibility.class, Visibility.EVERYONE);
	}

	@Override
	protected Runnable playEffectLocation(Location location, SpellData data) {
		if (location == null || location.getWorld() == null) return null;

		FloatingText floating = new FloatingText(this, location, data);
		texts.add(floating);
		return null;
	}

	@Override
	public void turnOff() {
		for (FloatingText floating : new ArrayList<>(texts)) floating.stop();
		texts.clear();
	}

	private static class FloatingText implements Runnable {

		private final TextDisplay display;

		private final int duration;
		private final float rise;
		private final float scale;
		private final int popDuration;
		private final float popScale;
		private final int fadeDuration;
		private final Color background;

		/** Ticks at which a new position is sent, the last one being the end of the duration. */
		private final int[] keyTicks;
		private int nextKey;

		private final int taskId;

		private int ticks;

		private FloatingText(FloatingTextEffect effect, Location location, SpellData data) {
			duration = Math.max(1, effect.duration.get(data));
			rise = effect.rise.get(data);
			scale = effect.scale.get(data);
			popDuration = Math.max(0, effect.popDuration.get(data));
			popScale = effect.popScale.get(data);
			fadeDuration = Math.max(0, effect.fadeDuration.get(data));
			background = effect.background.get(data);

			Location base = location.clone();
			float spread = effect.spread.get(data);
			if (spread > 0) {
				ThreadLocalRandom random = ThreadLocalRandom.current();
				double angle = random.nextDouble(2 * Math.PI);
				double distance = spread * Math.sqrt(random.nextDouble());
				base.add(Math.cos(angle) * distance, 0, Math.sin(angle) * distance);
			}

			Visibility visibility = effect.visibleTo.get(data);
			Entity viewer = switch (visibility) {
				case EVERYONE -> null;
				case CASTER -> data.caster();
				case TARGET -> data.target();
			};

			Component text = effect.text.get(data);
			Display.Billboard billboard = effect.billboard.get(data);
			boolean shadow = effect.shadow.get(data);
			boolean seeThrough = effect.seeThrough.get(data);
			boolean fullBright = effect.fullBright.get(data);

			display = location.getWorld().spawn(base, TextDisplay.class, entity -> {
				entity.setPersistent(false);
				entity.addScoreboardTag(EntityEffect.ENTITY_TAG);
				entity.text(text);
				entity.setBillboard(billboard);
				entity.setShadowed(shadow);
				entity.setSeeThrough(seeThrough);
				if (background != null) entity.setBackgroundColor(background);
				if (fullBright) entity.setBrightness(new Display.Brightness(15, 15));
				entity.setTransformation(transformation(0));

				if (visibility != Visibility.EVERYONE) entity.setVisibleByDefault(false);
			});

			if (viewer instanceof Player player) player.showEntity(SpellEngine.getInstance(), display);

			keyTicks = keyTicks();

			taskId = MagicScheduler.runRepeating(this, 1, 1);
		}

		@Override
		public void run() {
			ticks++;
			if (ticks >= duration || !display.isValid()) {
				stop();
				texts.remove(this);
				return;
			}

			// The text is spawned on the previous tick: from now on, the client can interpolate it.
			if (nextKey < keyTicks.length - 1 && ticks >= keyTicks[nextKey]) {
				int target = keyTicks[nextKey + 1];
				display.setInterpolationDelay(0);
				display.setInterpolationDuration(target - ticks);
				display.setTransformation(transformation(target));
				nextKey++;
			}

			int fadeStart = duration - fadeDuration;
			if (fadeDuration > 0 && ticks > fadeStart) {
				float left = 1 - (float) (ticks - fadeStart) / fadeDuration;
				display.setTextOpacity((byte) Math.max(MIN_OPACITY, Math.round(255 * left)));
				if (background != null && background.getAlpha() > 0)
					display.setBackgroundColor(background.setAlpha(Math.round(background.getAlpha() * left)));
			}
		}

		/**
		 * The ticks at which a new position is sent: during the pop, at its top and at its end, then every
		 * {@link #STEP} ticks, and the end of the duration.
		 */
		private int[] keyTicks() {
			TreeSet<Integer> keys = new TreeSet<>();
			keys.add(1);
			if (popDuration > 0) {
				keys.add(Math.max(1, popDuration / 2));
				keys.add(Math.max(1, popDuration));
			}
			for (int tick = Math.max(1, popDuration) + STEP; tick < duration; tick += STEP) keys.add(tick);
			keys.add(duration);

			return keys.stream().filter(tick -> tick <= duration).mapToInt(Integer::intValue).toArray();
		}

		/**
		 * The text {@code ticks} after it was spawned: risen, fast at first then slowing down, and popped.
		 */
		private Transformation transformation(int ticks) {
			float progress = Math.min(1, (float) ticks / duration);
			float height = rise * (1 - (1 - progress) * (1 - progress));
			float size = sizeAt(ticks);

			return new Transformation(new Vector3f(0, height, 0), new Quaternionf(), new Vector3f(size, size, size),
				new Quaternionf());
		}

		/**
		 * Grows from nothing to {@code pop-scale} times the scale, then settles to the scale.
		 */
		private float sizeAt(int ticks) {
			if (popDuration <= 0 || ticks >= popDuration) return scale;

			float half = popDuration / 2f;
			if (ticks <= half) return scale * popScale * ticks / half;
			return scale * (popScale + (1 - popScale) * (ticks - half) / half);
		}

		private void stop() {
			MagicScheduler.cancel(taskId);
			display.remove();
		}

	}

}
