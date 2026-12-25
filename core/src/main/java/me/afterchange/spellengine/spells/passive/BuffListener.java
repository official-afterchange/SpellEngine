package me.afterchange.spellengine.spells.passive;

import java.util.EnumSet;

import org.jetbrains.annotations.NotNull;

import org.bukkit.World;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.event.world.EntitiesUnloadEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;

import me.afterchange.spellengine.runtime.DryRun;
import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Subspell;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.events.SpellLearnEvent;
import me.afterchange.spellengine.events.SpellForgetEvent;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;

@Name("buff")
public class BuffListener extends PassiveListener {

	private final EnumSet<GameMode> invalidGameModes = EnumSet.of(GameMode.CREATIVE, GameMode.SPECTATOR);

	@Override
	public void initialize(@NotNull String var) {
		for (Subspell s : passiveSpell.getActivatedSpells()) {
			if (!(s.getSpell() instanceof BuffSpell buff)) continue;
			buff.setAsEverlasting();
		}

		// Only checking the configuration: nothing is cast.
		if (DryRun.isRunning()) return;

		for (Player player : Bukkit.getOnlinePlayers()) {
			on(player);
		}

		for (World world : Bukkit.getWorlds()) {
			for (LivingEntity livingEntity : world.getLivingEntities()) {
				if (!canTrigger(livingEntity)) continue;
				on(livingEntity);
			}
		}
	}

	@OverridePriority
	@EventHandler
	public void onEntitySpawn(EntitySpawnEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Player) return;
		if (!(entity instanceof LivingEntity)) return;
		on((LivingEntity) entity);
	}

	@OverridePriority
	@EventHandler
	// The entities load apart from their chunk: when the chunk loads, they are often not there yet.
	public void onEntitiesLoad(EntitiesLoadEvent event) {
		for (Entity entity : event.getEntities()) {
			if (!(entity instanceof LivingEntity)) continue;
			on((LivingEntity) entity);
		}
	}

	@OverridePriority
	@EventHandler
	public void onEntitiesUnload(EntitiesUnloadEvent event) {
		for (Entity entity : event.getEntities()) {
			if (!(entity instanceof LivingEntity)) continue;
			off((LivingEntity) entity);
		}
	}

	@OverridePriority
	@EventHandler
	public void onGameModeChange(PlayerGameModeChangeEvent event) {
		if (invalidGameModes.contains(event.getNewGameMode())) off(event.getPlayer());
		else MagicScheduler.runLater(() -> on(event.getPlayer()), 1);
	}

	@OverridePriority
	@EventHandler
	public void onPlayerJoin(PlayerJoinEvent event) {
		on(event.getPlayer());
	}

	@OverridePriority
	@EventHandler
	public void onPlayerQuit(PlayerQuitEvent event) {
		off(event.getPlayer());
	}

	@OverridePriority
	@EventHandler
	public void onPlayerDeath(PlayerDeathEvent event) {
		off(event.getEntity());
	}

	@OverridePriority
	@EventHandler
	public void onPlayerRespawn(final PlayerRespawnEvent event) {
		MagicScheduler.runLater(() -> on(event.getPlayer()), 1);
	}

	@OverridePriority
	@EventHandler
	public void onSpellLearn(final SpellLearnEvent event) {
		if (!passiveSpell.equals(event.getSpell())) return;
		MagicScheduler.runLater(() -> on(event.getLearner()), 1);
	}

	@OverridePriority
	@EventHandler
	public void onSpellForget(SpellForgetEvent event) {
		Spell spell = event.getSpell();
		if (spell != null && !passiveSpell.equals(spell)) return;
		off(event.getForgetter());
	}

	private void on(LivingEntity entity) {
		if (!canTrigger(entity, false)) return;

		for (Subspell s : passiveSpell.getActivatedSpells()) {
			if (s.getSpell() instanceof BuffSpell buff && buff.isActive(entity)) continue;
			s.subcast(new SpellData(entity));
		}
	}

	private void off(LivingEntity entity) {
		if (!canTrigger(entity, false)) return;

		for (Subspell s : passiveSpell.getActivatedSpells()) {
			if (!(s.getSpell() instanceof BuffSpell buff)) continue;
			if (!buff.isActive(entity)) continue;
			buff.turnOff(entity);
		}
	}

}
