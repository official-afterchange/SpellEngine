package me.afterchange.spellengine.spells.targeted;

import java.util.Set;
import java.util.UUID;
import java.util.HashSet;
import java.lang.ref.WeakReference;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.HandlerList;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerQuitEvent;

import com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.events.SpellCastEvent;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellFilter;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.text.MessageUtil;
import me.afterchange.spellengine.runtime.MagicEvents;

public class MagicBondSpell extends TargetedSpell implements TargetedEntitySpell {

	private final ConfigData<Integer> duration;

	private final String strDurationEnd;

	private SpellFilter filter;

	public MagicBondSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		duration = getConfigDataInt("duration", 200);
		strDurationEnd = getConfigString("str-duration", "");
	}

	@Override
	protected void initialize() {
		super.initialize();

		filter = getConfigSpellFilter();
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!data.hasCaster()) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		SpellMonitor monitor = new SpellMonitor(data.caster(), data.target());
		MagicEvents.register(monitor);

		MagicScheduler.runLater(() -> {
			if (!strDurationEnd.isEmpty()) {
				MessageUtil.sendMessage(strDurationEnd, monitor.caster, data);
				MessageUtil.sendMessage(strDurationEnd, monitor.target, data);
			}

			HandlerList.unregisterAll(monitor);
		}, duration.get(data));

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	/**
	 * Lets each entity cast once for the spell cast that started it, whatever the bonds between them: two entities
	 * bonded to each other would otherwise make each other cast forever.
	 */
	private static final class CastChain {

		private static final Set<UUID> CASTERS = new HashSet<>();

		// Several bonds of one caster answer the same event, one after the other.
		private static WeakReference<SpellCastEvent> origin = new WeakReference<>(null);
		private static int depth;

		private static void copy(SpellCastEvent event, LivingEntity target) {
			if (depth == 0 && origin.get() != event) {
				origin = new WeakReference<>(event);
				CASTERS.clear();
				CASTERS.add(event.getCaster().getUniqueId());
			}
			if (!CASTERS.add(target.getUniqueId())) return;

			depth++;
			try {
				event.getSpell().hardCast(new SpellData(target));
			} finally {
				depth--;
			}
		}

	}

	private class SpellMonitor implements Listener {

		private final LivingEntity caster;
		private final LivingEntity target;

		private SpellMonitor(LivingEntity caster, LivingEntity target) {
			this.caster = caster;
			this.target = target;
		}

		@EventHandler
		public void onPlayerLeave(PlayerQuitEvent e) {
			Player player = e.getPlayer();
			if (caster.equals(player) || target.equals(player)) HandlerList.unregisterAll(this);
		}

		@EventHandler(ignoreCancelled = true)
		public void onRemove(EntityRemoveFromWorldEvent event) {
			Entity entity = event.getEntity();
			if (!entity.isValid() && (caster.equals(entity) || target.equals(entity))) HandlerList.unregisterAll(this);
		}

		@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
		public void onPlayerSpellCast(SpellCastEvent e) {
			if (e.getSpellCastState() != SpellCastState.NORMAL || !caster.equals(e.getCaster()) || !caster.isValid() || !target.isValid())
				return;

			Spell spell = e.getSpell();
			if (spell instanceof MagicBondSpell || !filter.check(spell)) return;

			CastChain.copy(e, target);
		}

	}

}
