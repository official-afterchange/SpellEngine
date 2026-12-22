package me.afterchange.spellengine.spells.targeted;

import java.util.Set;
import java.util.UUID;
import java.util.HashSet;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.persistence.PersistentDataType;

import me.afterchange.spellengine.SpellEngine;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetBooleanState;
import me.afterchange.spellengine.util.entity.TargetInfo;

public class FlySpell extends TargetedSpell implements TargetedEntitySpell {

	// Saved with the player, who keeps the flying a spell allowed across a logout: the name of that spell, so that
	// the flying can be taken back at the next login if a reload forgot it while the player was offline.
	private static final NamespacedKey MARKER = new NamespacedKey(SpellEngine.getInstance(), "fly_spell");

	private final Set<UUID> wasAllowedFlight;

	private final ConfigData<Boolean> setFlying;
	private final ConfigData<TargetBooleanState> targetBooleanState;

	public FlySpell(MagicConfig config, String spellName) {
		super(config, spellName);

		wasAllowedFlight = new HashSet<>();

		setFlying = getConfigDataBoolean("set-flying", true);
		targetBooleanState = getConfigDataTargetBooleanState("target-state", TargetBooleanState.TOGGLE);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<Player> info = getTargetedPlayer(data);
		if (info.noTarget()) return noTarget(info);
		data = info.spellData();

		setFlyingState(info.target(), data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!(data.target() instanceof Player player)) return noTarget(data);
		setFlyingState(player, data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	protected void turnOff() {
		for (UUID uuid : wasAllowedFlight) {
			Player player = Bukkit.getPlayer(uuid);
			if (player != null) takeFlightBack(player);
		}
		wasAllowedFlight.clear();
	}

	@EventHandler
	public void onJoin(PlayerJoinEvent event) {
		Player player = event.getPlayer();
		if (!internalName.equals(player.getPersistentDataContainer().get(MARKER, PersistentDataType.STRING))) return;
		if (wasAllowedFlight.contains(player.getUniqueId())) return;

		takeFlightBack(player);
	}

	private void takeFlightBack(Player player) {
		player.getPersistentDataContainer().remove(MARKER);

		if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) return;
		player.setAllowFlight(false);
	}

	private void setFlyingState(Player target, SpellData data) {
		boolean newState = targetBooleanState.get(data).getBooleanState(target.isFlying() || target.getAllowFlight());
		boolean setFlying = this.setFlying.get(data);

		UUID uuid = target.getUniqueId();
		if (newState) {
			if (!target.getAllowFlight()) {
				target.setAllowFlight(true);
				wasAllowedFlight.add(uuid);
				target.getPersistentDataContainer().set(MARKER, PersistentDataType.STRING, internalName);
			}
			if (setFlying) target.teleport(target.getLocation().add(0, 0.25, 0));
		} else {
			boolean wasAllowed = wasAllowedFlight.remove(uuid);
			if (wasAllowed) {
				target.setAllowFlight(false);
				target.getPersistentDataContainer().remove(MARKER);
			}
		}
		if (setFlying) target.setFlying(newState);

		playSpellEffects(data);
	}

}
