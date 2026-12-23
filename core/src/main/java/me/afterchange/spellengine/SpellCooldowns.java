package me.afterchange.spellengine;

import java.util.*;

import org.jetbrains.annotations.NotNull;

import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.TimeUtil;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.config.ConfigReaderUtil;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.util.config.ConfigDataUtil;
import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.spelleffects.EffectPosition;
import me.afterchange.spellengine.runtime.MagicLog;

/**
 * The cooldowns of one spell: per caster, server-wide (server-cooldown), with charges, and the cooldowns it starts on
 * other spells (shared-cooldowns).
 */
public final class SpellCooldowns {

	private final Spell spell;

	private final int charges;
	private final float serverCooldown;
	private final String rechargeSound;

	private final Map<UUID, Long> nextCast = new HashMap<>();
	private final Map<UUID, ChargeState> chargeStates = new HashMap<>();
	private long nextCastServer = 0;

	private List<SharedCooldown> sharedCooldowns;

	SpellCooldowns(Spell spell, int charges, float serverCooldown, String rechargeSound) {
		this.spell = spell;
		this.charges = charges;
		this.serverCooldown = serverCooldown;
		this.rechargeSound = rechargeSound;
	}

	/**
	 * @param entity the caster
	 * @return whether the spell is on cooldown for the caster, ignoring the no-cooldown permission
	 */
	public boolean isActive(@NotNull LivingEntity entity) {
		UUID uuid = entity.getUniqueId();
		long timeMillis = System.currentTimeMillis();

		ChargeState state = chargeStates.get(uuid);
		if (state != null && state.isDepleted()) return true;

		if (serverCooldown > 0 && nextCastServer > timeMillis) return true;

		Long next = nextCast.get(uuid);
		return next != null && next > timeMillis;
	}

	/**
	 * @param entity the caster
	 * @return the seconds left before the caster can cast the spell again
	 */
	public float remaining(@NotNull LivingEntity entity) {
		ChargeState state = chargeStates.get(entity.getUniqueId());
		if (state != null && state.isDepleted()) return state.nextRechargeSeconds();

		float cd = 0;

		Long next = nextCast.get(entity.getUniqueId());
		if (next != null) {
			float c = (next - System.currentTimeMillis()) / ((float) TimeUtil.MILLISECONDS_PER_SECOND);
			cd = c > 0 ? c : 0;
		}

		if (serverCooldown > 0 && nextCastServer > System.currentTimeMillis()) {
			float c = (nextCastServer - System.currentTimeMillis()) / ((float) TimeUtil.MILLISECONDS_PER_SECOND);
			if (c > cd) cd = c;
		}

		return cd;
	}

	/**
	 * Starts the cooldown for a caster, or uses a charge when the spell has charges.
	 * @param entity the caster
	 * @param cooldown the cooldown in seconds; 0 or less clears it
	 * @param data the spell data, for shared cooldowns
	 * @param activateSharedCooldowns whether the spell was cast: also starts the server cooldown and the shared cooldowns
	 */
	public void start(@NotNull LivingEntity entity, float cooldown, @NotNull SpellData data, boolean activateSharedCooldowns) {
		UUID uuid = entity.getUniqueId();

		if (cooldown > 0) {
			if (charges > 0) {
				ChargeState state = chargeStates.computeIfAbsent(uuid, _ -> new ChargeState());
				state.consume(entity, cooldown);
			}
			else nextCast.put(uuid, System.currentTimeMillis() + (long) (cooldown * TimeUtil.MILLISECONDS_PER_SECOND));
		} else {
			nextCast.remove(uuid);
			chargeStates.remove(uuid);
		}

		// Only by a cast: resetting or changing the cooldown of one caster does not concern the others.
		if (activateSharedCooldowns && serverCooldown > 0)
			nextCastServer = System.currentTimeMillis() + (long) (serverCooldown * TimeUtil.MILLISECONDS_PER_SECOND);

		if (activateSharedCooldowns && sharedCooldowns != null) {
			for (SharedCooldown sharedCooldown : sharedCooldowns) {
				Float cd = sharedCooldown.cooldown().get(data);
				if (cd == null) continue;

				for (Spell other : sharedCooldown.spells())
					other.setCooldown(entity, cd, data, false);
			}
		}
	}

	/**
	 * Ends every cooldown, with the charges used and the server cooldown.
	 */
	public void clear() {
		nextCast.clear();
		chargeStates.clear();
		nextCastServer = 0;
	}

	/**
	 * @return the number of charges of the spell, 0 when it has none
	 */
	public int getCharges() {
		return charges;
	}

	/**
	 * @param entity the caster
	 * @return how many charges the caster has used and not got back yet
	 */
	public int getChargesConsumed(@NotNull LivingEntity entity) {
		ChargeState state = chargeStates.get(entity.getUniqueId());
		return state == null ? 0 : state.consumed();
	}

	/**
	 * @return the end of the cooldown of each caster (milliseconds since the epoch), without charges
	 */
	public Map<UUID, Long> getEndTimes() {
		return nextCast;
	}

	void setEndTime(UUID uuid, long endTime) {
		nextCast.put(uuid, endTime);
	}

	/**
	 * Reads the shared-cooldowns option. Run once all spells are loaded, since it names other spells.
	 */
	void loadShared(MagicConfig config, String internalKey, String internalName) {
		List<?> rawSharedCooldowns = config.getList(internalKey + "shared-cooldowns", null);
		if (rawSharedCooldowns == null) return;

		sharedCooldowns = new ArrayList<>();

		for (Object object : rawSharedCooldowns) {
			if (object instanceof String s) {
				String[] data = s.split(" ");
				if (data.length != 2) {
					MagicLog.error("Invalid shared cooldown '" + s + "' on spell '" + internalName + "'.");
					continue;
				}

				Spell other = SpellEngine.services().getSpellRegistry().getByInternalName(data[0]);
				if (other == null) {
					MagicLog.error("Invalid spell '" + data[0] + "' in shared cooldown '" + s + "' on spell '" + internalName + "'.");
					continue;
				}

				float cooldown;
				try {
					cooldown = Float.parseFloat(data[1]);
				} catch (NumberFormatException e) {
					MagicLog.error("Invalid cooldown '" + data[1] + "' in shared cooldown '" + s + "' on spell '" + internalName + "'.");
					continue;
				}

				sharedCooldowns.add(new SharedCooldown(Set.of(other), spellData -> cooldown));
				continue;
			}

			if (object instanceof Map<?, ?> map) {
				ConfigurationSection section = ConfigReaderUtil.mapToSection(map);

				if (!section.isString("filter") && !section.isConfigurationSection("filter")) {
					MagicLog.error("No 'filter' specified in shared cooldown on spell '" + internalName + "'.");
					continue;
				}

				SpellFilter filter = SpellFilter.fromConfig(section, "filter");

				ConfigData<Float> cooldown = ConfigDataUtil.getFloat(section, "cooldown");
				if (cooldown.isNull()) {
					MagicLog.error("Invalid or no 'cooldown' specified in shared cooldown on spell '" + internalName + "'.");
					continue;
				}

				sharedCooldowns.add(new SharedCooldown(filter.getMatchingSpells(), cooldown));
				continue;
			}

			MagicLog.error("Invalid shared cooldown '" + object + "' on spell '" + internalName + "'.");
		}
	}

	/**
	 * A cooldown started on other spells when this one starts its own.
	 * @param spells the spells
	 * @param cooldown their cooldown, in seconds
	 */
	public record SharedCooldown(Collection<Spell> spells, ConfigData<Float> cooldown) {

	}

	private class ChargeState {

		private final PriorityQueue<Long> rechargeTimes = new PriorityQueue<>();

		private void consume(LivingEntity entity, double rechargeDelay) {
			if (isDepleted()) return;

			long rechargeTime = System.currentTimeMillis() + (long) (rechargeDelay * TimeUtil.MILLISECONDS_PER_SECOND);
			rechargeTimes.add(rechargeTime);

			MagicScheduler.runLater(() -> {
				if (!rechargeTimes.remove(rechargeTime)) return;

				spell.playSpellEffects(EffectPosition.CHARGE_USE, entity, new SpellData(entity));

				if (rechargeSound.isEmpty() || !(entity instanceof Player player)) return;
				player.playSound(entity, rechargeSound, 1, 1);
			}, Math.round(TimeUtil.TICKS_PER_SECOND * rechargeDelay));
		}

		private boolean isDepleted() {
			return rechargeTimes.size() >= charges;
		}

		private int consumed() {
			return rechargeTimes.size();
		}

		private float nextRechargeSeconds() {
			Long next = rechargeTimes.peek();
			if (next == null) return 0;

			return Math.max(0, (next - System.currentTimeMillis()) / ((float) TimeUtil.MILLISECONDS_PER_SECOND));
		}

	}

}
