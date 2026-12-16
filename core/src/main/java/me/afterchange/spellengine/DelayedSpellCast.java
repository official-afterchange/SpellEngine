package me.afterchange.spellengine;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.HandlerList;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.mana.ManaHandler;
import me.afterchange.spellengine.spells.PassiveSpell;
import me.afterchange.spellengine.events.SpellCastEvent;
import me.afterchange.spellengine.runtime.MagicEvents;

/**
 * A spell cast that completes after its cast time, unless it gets interrupted.
 * Optionally displays the cast progress on the caster's experience bar.
 */
@ApiStatus.Internal
public class DelayedSpellCast implements Runnable, Listener {

	private static final double MOTION_TOLERANCE = 0.2;
	private static final int BAR_UPDATE_INTERVAL = 5;

	private final Spell spell;
	private final SpellCastEvent spellCast;
	private final LivingEntity caster;
	private final Location from;
	private final boolean showBar;
	private final int castTime;
	private final int taskId;

	private final boolean interruptOnCast;
	private final boolean interruptOnMove;
	private final boolean interruptOnDamage;
	private final boolean interruptOnTeleport;

	private int elapsed = 0;

	public DelayedSpellCast(Spell spell, SpellCastEvent spellCast, boolean showBar) {
		this.spell = spell;
		this.spellCast = spellCast;
		this.showBar = showBar;

		castTime = spellCast.getCastTime();
		caster = spellCast.getCaster();
		from = caster.getLocation();

		SpellData data = spellCast.getSpellData();
		interruptOnCast = spell.interruptOnCast.get(data);
		interruptOnMove = spell.interruptOnMove.get(data);
		interruptOnDamage = spell.interruptOnDamage.get(data);
		interruptOnTeleport = spell.interruptOnTeleport.get(data);

		if (showBar) {
			if (caster instanceof Player player) spell.getServices().getExpBarManager().lock(player, this);
			taskId = MagicScheduler.runRepeating(this, BAR_UPDATE_INTERVAL, BAR_UPDATE_INTERVAL);
		} else taskId = MagicScheduler.runLater(this, castTime);

		MagicEvents.register(this);
	}

	@Override
	public void run() {
		if (!caster.isValid() || caster.isDead()) {
			end();
			return;
		}

		if (interruptOnMove && !inBounds(caster.getLocation())) {
			interrupt();
			return;
		}

		if (showBar) {
			elapsed += BAR_UPDATE_INTERVAL;

			if (elapsed < castTime) {
				if (caster instanceof Player player)
					spell.getServices().getExpBarManager().update(player, 0, (float) elapsed / (float) castTime, this);
				return;
			}
		}

		end();

		spellCast.setSpellCastState(spell.getCastState(caster));
		spellCast.getSpell().onCast(spellCast);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onMove(PlayerMoveEvent event) {
		if (!interruptOnMove) return;
		if (!event.getPlayer().equals(caster)) return;
		if (inBounds(event.getTo())) return;

		interrupt();
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onDamage(EntityDamageEvent event) {
		if (!interruptOnDamage) return;
		if (!event.getEntity().equals(caster)) return;

		interrupt();
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onSpellCast(SpellCastEvent event) {
		if (!interruptOnCast) return;
		if (event.getSpell() instanceof PassiveSpell) return;
		if (!caster.equals(event.getCaster())) return;

		SpellFilter interruptFilter = spell.getInterruptFilter();
		if (!interruptFilter.isEmpty() && interruptFilter.check(event.getSpell())) return;

		interrupt();
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onTeleport(PlayerTeleportEvent event) {
		if (!interruptOnTeleport) return;
		if (!event.getPlayer().equals(caster)) return;

		interrupt();
	}

	private boolean inBounds(Location to) {
		return from.getWorld().equals(to.getWorld())
			&& Math.abs(from.getX() - to.getX()) < MOTION_TOLERANCE
			&& Math.abs(from.getY() - to.getY()) < MOTION_TOLERANCE
			&& Math.abs(from.getZ() - to.getZ()) < MOTION_TOLERANCE;
	}

	private void interrupt() {
		end();

		SpellData subData = spellCast.getSpellData().builder().target(null).location(caster.getLocation()).build();
		spell.sendMessage(spell.strInterrupted, caster, subData);
		if (spell.spellOnInterrupt != null) spell.spellOnInterrupt.subcast(subData);
	}

	private void end() {
		MagicScheduler.cancel(taskId);
		HandlerList.unregisterAll(this);

		if (!showBar || !(caster instanceof Player player)) return;

		spell.getServices().getExpBarManager().unlock(player, this);
		spell.getServices().getExpBarManager().update(player, player.getLevel(), player.getExp());

		ManaHandler mana = spell.getServices().getManaHandler();
		if (mana != null) mana.showMana(player);
	}

}
