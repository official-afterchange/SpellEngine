package me.afterchange.spellengine.spells.targeted;

import me.afterchange.spellengine.util.SharedResource;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.LivingEntity;

import net.kyori.adventure.text.format.NamedTextColor;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.util.glow.GlowManager;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.runtime.MagicLog;
import me.afterchange.spellengine.runtime.DryRun;

public class GlowSpell extends TargetedSpell implements TargetedEntitySpell {

	// Shared by every spell of this class: created by the first, unloaded when the last turns off.
	private static final SharedResource<GlowManager> GLOW_MANAGER = new SharedResource<>(GlowManager::unload);

	private final ConfigData<Boolean> global;
	private final ConfigData<Boolean> remove;
	private final ConfigData<Integer> duration;
	private final ConfigData<Integer> priority;
	private final ConfigData<NamespacedKey> key;
	private final ConfigData<NamedTextColor> color;

	public GlowSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		key = getConfigDataNamespacedKey("key", null);
		color = getConfigDataNamedTextColor("color", null);
		global = getConfigDataBoolean("global", true);
		remove = getConfigDataBoolean("remove", false);
		duration = getConfigDataInt("duration", 0);
		priority = getConfigDataInt("priority", 0);

		GlowManager manager = GLOW_MANAGER.acquire(() -> {
			GlowManager created = services.getVolatileCodeHandler().getGlowManager();
			if (created != null) created.load();
			return created;
		});
		if (manager == null && !DryRun.isRunning()) MagicLog.error("GlowSpell '" + internalName + "' cannot work: glowing is not available on this server version.");
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (GLOW_MANAGER.get() == null) return noTarget(data);

		if (global.get(data)) {
			NamespacedKey key = this.key.get(data);

			if (remove.get(data)) {
				if (key == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

				GLOW_MANAGER.get().removeGlow(data.target(), key);
			} else {
				GLOW_MANAGER.get().applyGlow(
					data.target(),
					key != null ? key : new NamespacedKey(SpellEngine.getInstance(), UUID.randomUUID().toString()),
					color.get(data),
					priority.get(data),
					duration.get(data)
				);
			}

			playSpellEffects(data);
			return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
		}

		if (!(data.caster() instanceof Player caster)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		NamespacedKey key = this.key.get(data);

		if (remove.get(data)) {
			if (key == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

			GLOW_MANAGER.get().removeGlow(caster, data.target(), key);
		} else {
			GLOW_MANAGER.get().applyGlow(
				caster,
				data.target(),
				key != null ? key : new NamespacedKey(SpellEngine.getInstance(), UUID.randomUUID().toString()),
				color.get(data),
				priority.get(data),
				duration.get(data)
			);
		}

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	protected void turnOff() {
		GLOW_MANAGER.release();
	}

}
