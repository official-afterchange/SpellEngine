package me.afterchange.spellengine.castmodifiers.conditions;

import java.util.Map;
import java.util.HashMap;

import org.jetbrains.annotations.NotNull;

import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.protection.flags.Flag;
import com.sk89q.worldguard.protection.flags.BooleanFlag;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;

import me.afterchange.spellengine.util.Name;
import me.afterchange.spellengine.util.DependsOn;
import me.afterchange.spellengine.castmodifiers.conditions.util.AbstractWorldGuardCondition;

@DependsOn("WorldGuard")
@Name("worldguardbooleanflag")
public class WorldGuardBooleanFlagCondition extends AbstractWorldGuardCondition {

	protected static final Map<String, BooleanFlag> flags = new HashMap<>();

	static {
		for (Flag<?> flag : WorldGuard.getInstance().getFlagRegistry().getAll()) {
			if (!(flag instanceof BooleanFlag booleanFlag)) continue;
			flags.put(flag.getName(), booleanFlag);
		}
	}

	private BooleanFlag flag = null;
	
	@Override
	public boolean initialize(@NotNull String var) {
		if (var.isEmpty()) return false;
		flag = flags.get(var.toLowerCase());
		return flag != null;
	}

	@Override
	protected boolean check(ProtectedRegion region, LocalPlayer player) {
		return region.getFlag(flag) == Boolean.TRUE;
	}

}
