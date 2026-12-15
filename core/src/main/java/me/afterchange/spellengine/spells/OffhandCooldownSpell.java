package me.afterchange.spellengine.spells;

import java.util.Set;
import java.util.LinkedHashSet;
import java.util.Iterator;

import org.jetbrains.annotations.VisibleForTesting;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.magicitems.MagicItem;
import me.afterchange.spellengine.util.magicitems.MagicItems;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.TimeUtil;
import me.afterchange.spellengine.util.config.MagicConfig;

public class OffhandCooldownSpell extends InstantSpell {

	// A player is added once, however often they cast the spell.
	private final Set<Player> players = new LinkedHashSet<>();

	private ItemStack item;

	private Spell spellToCheck;
	private String spellToCheckName;

	public OffhandCooldownSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		if (isConfigString("item")) {
			MagicItem magicItem = MagicItems.getMagicItemFromString(getConfigString("item", "stone"));
			if (magicItem != null) item = magicItem.getItemStack();
		} else if (isConfigSection("item")) {
			MagicItem magicItem = MagicItems.getMagicItemFromSection(getConfigSection("item"));
			if (magicItem != null) item = magicItem.getItemStack();
		}

		spellToCheckName = getConfigString("spell", "");
	}
	
	@Override
	public void initialize() {
		super.initialize();

		spellToCheck = SpellEngine.getSpellByInternalName(spellToCheckName);
		spellToCheckName = null;

		if (spellToCheck == null || item == null) return;
		
		MagicScheduler.runRepeating(() -> {
			Iterator<Player> iter = players.iterator();
			while (iter.hasNext()) {
				Player pl = iter.next();
				if (!pl.isValid()) {
					iter.remove();
					continue;
				}
				float cd = spellToCheck.getCooldown(pl);
				int amt = 1;
				if (cd > 0) amt = (int) Math.ceil(cd);

				PlayerInventory inventory = pl.getInventory();
				ItemStack off = inventory.getItemInOffHand();
				if (!off.isSimilar(item)) off = item.clone();

				// The inventory keeps a copy: set the amount first, then the item.
				off.setAmount(amt);
				inventory.setItemInOffHand(off);
			}
		}, TimeUtil.TICKS_PER_SECOND, TimeUtil.TICKS_PER_SECOND);
	}

	@Override
	public CastResult cast(SpellData data) {
		if (!(data.caster() instanceof Player caster)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		players.add(caster);
		playSpellEffects(data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@VisibleForTesting
	Set<Player> getPlayers() {
		return players;
	}

}
