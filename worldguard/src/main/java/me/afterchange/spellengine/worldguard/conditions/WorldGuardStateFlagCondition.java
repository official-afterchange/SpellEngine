package me.afterchange.spellengine.worldguard.conditions;

import org.jetbrains.annotations.NotNull;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;

import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.flags.Flag;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.config.DependsOn;

@DependsOn("WorldGuard")
@Name("worldguardstateflag")
public class WorldGuardStateFlagCondition extends AbstractWorldGuardCondition {

	private StateFlag flag = null;

	@Override
	public boolean initialize(@NotNull String var) {
		if (var.isEmpty()) return false;

		// Looked up now, not once when the class loads: the flags of plugins enabled later are found too.
		Flag<?> found = WorldGuard.getInstance().getFlagRegistry().get(var.toLowerCase());
		if (!(found instanceof StateFlag stateFlag)) return false;

		flag = stateFlag;
		return true;
	}

	// The state WorldGuard gives at the location, as it does for its own checks: with __global__, parent regions,
	// flag groups, defaults and regions of the same priority, not only the flag of the top region.
	@Override
	public boolean check(LivingEntity livingEntity, Location location) {
		if (!(livingEntity instanceof Player player) || location.getWorld() == null) return false;

		LocalPlayer localPlayer = WorldGuardPlugin.inst().wrapPlayer(player);
		StateFlag.State state = WorldGuard.getInstance().getPlatform().getRegionContainer().createQuery()
			.queryState(BukkitAdapter.adapt(location), localPlayer, flag);
		return state == StateFlag.State.ALLOW;
	}

	@Override
	protected boolean check(ProtectedRegion region, LocalPlayer player) {
		return region.getFlag(flag) == StateFlag.State.ALLOW;
	}

}
