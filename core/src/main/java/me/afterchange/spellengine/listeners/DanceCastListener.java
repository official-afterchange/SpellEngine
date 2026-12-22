package me.afterchange.spellengine.listeners;

import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.regex.Pattern;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.SpellCastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.item.CastItem;
import me.afterchange.spellengine.util.text.MessageUtil;
import me.afterchange.spellengine.util.world.LocationUtil;
import me.afterchange.spellengine.runtime.MagicLog;
import me.afterchange.spellengine.runtime.MagicEvents;

public class DanceCastListener implements Listener {
	
	private static final Pattern DANCE_CAST_PATTERN = Pattern.compile("[CSUJLRFBD]+");
	
	private SpellEngine plugin;

	private int duration;

	// Dance cast item -> dance sequence -> spell.
	// Looked up with CastItem#equals, since its hashCode does not follow the ignore-cast-item-* options.
	private final Map<CastItem, Map<String, Spell>> spells = new LinkedHashMap<>();

	private final Map<String, CastItem> playerWands = new HashMap<>();
	private Map<String, String> playerCasts = new HashMap<>();
	private Map<String, Integer> playerTasks = new HashMap<>();
	private Map<String, Location> playerLocations = new HashMap<>();
	// Whether the dancer could fly before the dance, which allows flying for the double jumps.
	private final Map<String, Boolean> playerAllowedFlight = new HashMap<>();

	private boolean dynamicCasting = false;
	private boolean enableMovement = false;
	private boolean enableDoubleJump = false;

	private String startSound = null;
	private float startSoundVolume = 1;
	private float startSoundPitch = 1;

	private String strDanceFail;
	private String strDanceStart;
	private String strDanceComplete;

	// DEBUG INFO: level 2, dance cast registered internalname sequence
	public DanceCastListener(SpellEngine plugin, MagicConfig config) {
		this.plugin = plugin;

		String path = "general.";

		CastItem defaultWand = new CastItem(config.getString(path + "dance-cast-item", "MUSIC_DISC_13"));
		if (!defaultWand.isTypeValid()) defaultWand = null;

		duration = config.getInt(path + "dance-cast-duration", 200);
		dynamicCasting = config.getBoolean(path + "dance-cast-dynamic", false);
		
		startSound = config.getString(path + "dance-cast-start-sound", null);
		if (startSound != null && startSound.contains(",")) {
			String[] split = startSound.split(",");
			startSound = split[0];
			startSoundVolume = Float.parseFloat(split[1]);
			if (split.length > 2) startSoundPitch = Float.parseFloat(split[2]);
		}

		strDanceFail = config.getString(path + "str-dance-fail", "Your dancing has no effect.");
		strDanceStart = config.getString(path + "str-dance-start", "You begin to cast a spell.");
		strDanceComplete = config.getString(path + "str-dance-complete", "");

		for (Spell spell : SpellEngine.services().getSpellRegistry().getSpells()) {
			String seq = spell.getDanceCastSequence();
			if (seq == null) continue;
			if (!DANCE_CAST_PATTERN.asMatchPredicate().test(seq)) continue;

			CastItem wand = defaultWand;
			if (spell.getDanceCastItem() != null) {
				wand = new CastItem(spell.getDanceCastItem());
				if (!wand.isTypeValid()) {
					MagicLog.error("Spell '" + spell.getInternalName() + "' has an invalid 'dance-cast-item' defined: " + spell.getDanceCastItem());
					continue;
				}
			}
			if (wand == null) continue;

			CastItem key = findWand(wand);
			if (key == null) spells.put(key = wand, new HashMap<>());
			spells.get(key).put(seq, spell);
			if (seq.contains("D")) enableDoubleJump = true;
			if (seq.contains("F") || seq.contains("B") || seq.contains("L") || seq.contains("R") || seq.contains("J")) enableMovement = true;
			MagicLog.debug("Dance cast registered: " + spell.getInternalName() + " - " + seq);
		}
		
		if (!spells.isEmpty()) MagicEvents.register(this);
	}
	
	private boolean processDanceCast(Player player, String castSequence, boolean forceEnd) {
		boolean casted = false;
		CastItem activeWand = playerWands.get(player.getName());
		Map<String, Spell> sequences = activeWand == null ? null : spells.get(activeWand);
		Spell spell = sequences == null ? null : sequences.get(castSequence);
		if (spell != null) {
			MessageUtil.sendMessage(strDanceComplete, player, SpellEngine.NULL_ARGS);
			SpellCastResult result = spell.hardCast(new SpellData(player));
			casted = result.state == SpellCastState.NORMAL && result.action != PostCastAction.ALREADY_HANDLED;
		} else if (forceEnd) {
			MessageUtil.sendMessage(strDanceFail, player, SpellEngine.NULL_ARGS);
		}
		if (casted || forceEnd) {
			String playerName = player.getName();
			endDoubleJump(player);
			playerLocations.remove(playerName);
			Integer taskId = playerTasks.remove(playerName);
			if (taskId != null) MagicScheduler.cancel(taskId);
			playerCasts.remove(playerName);
			playerWands.remove(playerName);
		}
		return casted;
	}
	
	// DEBUG INFO: level 2, player playername performance dance sequence sequence
	@EventHandler
	public void onInteract(PlayerInteractEvent event) {
		if (!event.hasItem()) return;
		CastItem wand = findWand(new CastItem(event.getItem()));
		if (wand == null) return;

		Action action = event.getAction();
		Player player = event.getPlayer();
		String playerName = player.getName();

		// A dance can only be continued with the item that started it.
		CastItem activeWand = playerWands.get(playerName);
		if (activeWand != null && activeWand != wand) return;
		if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
			String castSequence = playerCasts.remove(playerName);
			if (castSequence != null) {
				castSequence = processMovement(player, castSequence);
				MagicLog.debug("Player " + player.getName() + " performed dance sequence " + castSequence);
				processDanceCast(player, castSequence, true);
				return;
			}
			// starting a cast
			if (!player.isSneaking() && !player.isFlying()) {
				playerCasts.put(playerName, "");
				playerWands.put(playerName, wand);
				playerLocations.put(playerName, player.getLocation());
				if (enableDoubleJump) {
					playerAllowedFlight.put(playerName, player.getAllowFlight());
					player.setAllowFlight(true);
					player.setFlying(false);
				}
				MessageUtil.sendMessage(strDanceStart, player, SpellEngine.NULL_ARGS);
				if (startSound != null) player.playSound(player.getLocation(), startSound, startSoundVolume, startSoundPitch);
				if (duration > 0) playerTasks.put(playerName, MagicScheduler.runLater(new DanceCastDuration(playerName), duration));
			}

			return;
		}

		if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) {
			String castSequence = playerCasts.get(playerName);
			if (castSequence == null) return;
			castSequence = processMovement(player, castSequence) + 'C';
			playerCasts.put(playerName, castSequence);
			if (dynamicCasting) processDanceCast(player, castSequence, false);
		}
	}
	
	@EventHandler
	public void onSneak(PlayerToggleSneakEvent event) {
		Player player = event.getPlayer();
		String playerName = player.getName();
		String castSequence = playerCasts.get(playerName);
		if (castSequence == null) return;
		castSequence = processMovement(player, castSequence) + (event.isSneaking() ? "S" : "U");
		playerCasts.put(playerName, castSequence);
		if (dynamicCasting) processDanceCast(player, castSequence, false);
	}
	
	@EventHandler
	public void onFly(PlayerToggleFlightEvent event) {
		if (!enableDoubleJump) return;
		Player player = event.getPlayer();
		String playerName = player.getName();
		String castSequence = playerCasts.get(playerName);
		if (castSequence != null && event.isFlying()) {
			event.setCancelled(true);
			castSequence = processMovement(player, castSequence);
			playerCasts.put(playerName, castSequence + 'D');
		}
	}
	
	/**
	 * Gives back the flying the player had before the dance: allowed for the double jumps, it must not stay.
	 */
	private void endDoubleJump(Player player) {
		Boolean allowedFlight = playerAllowedFlight.remove(player.getName());
		if (allowedFlight == null) return;

		player.setFlying(false);
		player.setAllowFlight(allowedFlight);
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent event) {
		// Ends the dance: the player would otherwise be saved able to fly.
		Player player = event.getPlayer();
		String playerName = player.getName();
		endDoubleJump(player);

		playerCasts.remove(playerName);
		playerWands.remove(playerName);
		playerLocations.remove(playerName);
		Integer taskId = playerTasks.remove(playerName);
		if (taskId != null) MagicScheduler.cancel(taskId);
	}

	private CastItem findWand(CastItem item) {
		for (CastItem wand : spells.keySet())
			if (wand.equals(item)) return wand;
		return null;
	}

	private String processMovement(Player player, String castSequence) {
		if (!enableMovement) return castSequence;

		Location firstLoc = playerLocations.get(player.getName());
		playerLocations.put(player.getName(), player.getLocation());

		if (firstLoc == null || firstLoc.distanceSquared(player.getLocation()) < 0.04F) return castSequence;

		float facing = firstLoc.getYaw();
		if (facing < 0) facing += 360;
		float dir = (float) LocationUtil.getYawOfVector(player.getLocation().toVector().subtract(firstLoc.toVector()));
		if (dir < 0) dir += 360;
		float diff = facing - dir;
		if (diff < 0) diff += 360;

		if (diff < 20 || diff > 340) castSequence += "F";
		else if (70 < diff && diff < 110) castSequence += "L";
		else if (160 < diff && diff < 200) castSequence += "B";
		else if (250 < diff && diff < 290) castSequence += "R";

		if (player.getLocation().getY() - firstLoc.getY() > 0.4) castSequence += "J";

		return castSequence;
	}
	
	private class DanceCastDuration implements Runnable {
		
		private String playerName;
		
		DanceCastDuration(String playerName) {
			this.playerName = playerName;
		}
		
		@Override
		public void run() {
			String cast = playerCasts.remove(playerName);
			playerWands.remove(playerName);
			playerLocations.remove(playerName);
			playerTasks.remove(playerName);
			if (cast == null) return;
			Player player = Bukkit.getPlayerExact(playerName);
			if (player == null) return;

			endDoubleJump(player);
			MessageUtil.sendMessage(strDanceFail, player, SpellEngine.NULL_ARGS);
		}
	}
	
}
