package com.nisovin.magicspells.worldguard;

import java.util.Set;
import java.util.Map;
import java.util.UUID;
import java.util.HashMap;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventPriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.configuration.file.FileConfiguration;

import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.protection.flags.Flag;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.flags.SetFlag;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.flags.StringFlag;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import com.sk89q.worldguard.protection.flags.registry.FlagRegistry;
import com.sk89q.worldguard.protection.flags.registry.FlagConflictException;

import com.nisovin.magicspells.util.MessageUtil;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.util.SpellData;
import com.nisovin.magicspells.SpellCastState;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;

public class MagicSpellsWorldGuard extends JavaPlugin implements Listener {

	public static final String BYPASS_PERMISSION = "magicspells.worldguard.bypass";

	private static StateFlag castFlag;
	private static SetFlag<String> blockedSpellsFlag;
	private static SetFlag<String> allowedSpellsFlag;

	private final Map<UUID, Long> lastMessage = new HashMap<>();

	private String denyMessage;
	private long messageCooldown;
	private boolean blockTargetsInRegion;

	@Override
	public void onLoad() {
		// Flags must be registered before WorldGuard is enabled.
		FlagRegistry registry = WorldGuard.getInstance().getFlagRegistry();
		castFlag = registerFlag(registry, new StateFlag("magicspells-cast", true));
		blockedSpellsFlag = registerFlag(registry, new SetFlag<>("magicspells-blocked-spells", new StringFlag(null)));
		allowedSpellsFlag = registerFlag(registry, new SetFlag<>("magicspells-allowed-spells", new StringFlag(null)));
	}

	@SuppressWarnings("unchecked")
	private <T extends Flag<?>> T registerFlag(FlagRegistry registry, T flag) {
		try {
			registry.register(flag);
			return flag;
		} catch (FlagConflictException | IllegalStateException e) {
			// Already registered (e.g. after a plugin reload) - reuse the existing flag if compatible.
			Flag<?> existing = registry.get(flag.getName());
			if (existing != null && existing.getClass() == flag.getClass()) return (T) existing;

			getLogger().severe("Could not register WorldGuard flag '" + flag.getName() + "': " + e.getMessage());
			return null;
		}
	}

	@Override
	public void onEnable() {
		if (castFlag == null || blockedSpellsFlag == null || allowedSpellsFlag == null) {
			getLogger().severe("WorldGuard flags are missing, disabling.");
			getServer().getPluginManager().disablePlugin(this);
			return;
		}

		saveDefaultConfig();
		reloadConfig();
		FileConfiguration config = getConfig();
		denyMessage = config.getString("deny-message", "");
		messageCooldown = config.getLong("message-cooldown", 1000);
		blockTargetsInRegion = config.getBoolean("block-targets-in-region", true);

		getServer().getPluginManager().registerEvents(this, this);
	}

	@Override
	public void onDisable() {
		lastMessage.clear();
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onSpellCast(SpellCastEvent event) {
		// Only override states that a native no-magic zone would also override.
		SpellCastState state = event.getSpellCastState();
		if (state != SpellCastState.NORMAL && state != SpellCastState.ON_COOLDOWN && state != SpellCastState.MISSING_REAGENTS)
			return;

		LivingEntity caster = event.getCaster();
		if (caster == null) return;
		if (isAllowed(caster, caster.getLocation(), event.getSpell())) return;

		// Behaves like a MagicSpells no-magic zone: fizzles, no cooldown, no reagents taken.
		event.setSpellCastState(SpellCastState.NO_MAGIC_ZONE);
		sendDenyMessage(caster, event.getSpell(), event.getSpellData());
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onSpellTarget(SpellTargetEvent event) {
		if (!blockTargetsInRegion) return;

		LivingEntity target = event.getTarget();
		if (target == null) return;
		if (isAllowed(event.getCaster(), target.getLocation(), event.getSpell())) return;

		event.setCancelled(true);
		sendDenyMessage(event.getCaster(), event.getSpell(), event.getSpellData());
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onSpellTargetLocation(SpellTargetLocationEvent event) {
		if (!blockTargetsInRegion) return;

		Location target = event.getTargetLocation();
		if (target == null) return;
		if (isAllowed(event.getCaster(), target, event.getSpell())) return;

		event.setCancelled(true);
		sendDenyMessage(event.getCaster(), event.getSpell(), event.getSpellData());
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent event) {
		lastMessage.remove(event.getPlayer().getUniqueId());
	}

	/**
	 * @param caster   the caster, used for bypass and region membership (may be null)
	 * @param location the location to check
	 * @param spell    the spell being cast
	 * @return whether the spell is allowed at that location
	 */
	public boolean isAllowed(LivingEntity caster, Location location, Spell spell) {
		if (location == null || location.getWorld() == null || spell == null) return true;
		if (caster != null && caster.hasPermission(BYPASS_PERMISSION)) return true;

		LocalPlayer subject = caster instanceof Player player ? WorldGuardPlugin.inst().wrapPlayer(player) : null;
		RegionQuery query = WorldGuard.getInstance().getPlatform().getRegionContainer().createQuery();
		com.sk89q.worldedit.util.Location weLocation = BukkitAdapter.adapt(location);

		String name = spell.getInternalName();

		Set<String> blocked = query.queryValue(weLocation, subject, blockedSpellsFlag);
		if (containsIgnoreCase(blocked, name)) return false;

		if (query.queryState(weLocation, subject, castFlag) != StateFlag.State.DENY) return true;

		Set<String> allowed = query.queryValue(weLocation, subject, allowedSpellsFlag);
		return containsIgnoreCase(allowed, name);
	}

	private static boolean containsIgnoreCase(Set<String> set, String value) {
		if (set == null || set.isEmpty() || value == null) return false;
		for (String s : set) if (s.equalsIgnoreCase(value)) return true;
		return false;
	}

	private void sendDenyMessage(LivingEntity caster, Spell spell, SpellData data) {
		if (!(caster instanceof Player player) || data == null || denyMessage == null || denyMessage.isEmpty()) return;

		long now = System.currentTimeMillis();
		Long last = lastMessage.get(player.getUniqueId());
		if (last != null && now - last < messageCooldown) return;
		lastMessage.put(player.getUniqueId(), now);

		MessageUtil.sendMessage(denyMessage, player, data, "%spell", spell.getName());
	}

	public static StateFlag getCastFlag() {
		return castFlag;
	}

	public static SetFlag<String> getBlockedSpellsFlag() {
		return blockedSpellsFlag;
	}

	public static SetFlag<String> getAllowedSpellsFlag() {
		return allowedSpellsFlag;
	}

}
