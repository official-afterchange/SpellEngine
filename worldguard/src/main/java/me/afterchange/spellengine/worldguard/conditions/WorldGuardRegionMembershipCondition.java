package me.afterchange.spellengine.worldguard.conditions;

import org.jetbrains.annotations.NotNull;

import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.config.DependsOn;
import me.afterchange.spellengine.runtime.MagicLog;

@DependsOn("WorldGuard")
@Name("worldguardmembership")
public class WorldGuardRegionMembershipCondition extends AbstractWorldGuardCondition {

	private Type type = Type.MEMBER;

	@Override
	public boolean initialize(@NotNull String var) {
		if (var.isEmpty()) return true;
		try {
			type = Type.valueOf(var.toUpperCase());
		} catch (IllegalArgumentException ignored) {
			MagicLog.error("Invalid type defined on 'worldguardmembership': " + var);
			return false;
		}
		return true;
	}

	@Override
	protected boolean check(ProtectedRegion region, LocalPlayer player) {
		return switch (type) {
			case OWNER -> region.isOwner(player);
			case MEMBER -> region.isMember(player);
			case MEMBER_ONLY -> region.isMemberOnly(player);
		};
	}

	private enum Type {
		OWNER,
		MEMBER,
		MEMBER_ONLY
	}
	
}
