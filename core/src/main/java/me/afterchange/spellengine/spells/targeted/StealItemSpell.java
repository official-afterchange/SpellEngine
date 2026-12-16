package me.afterchange.spellengine.spells.targeted;

import java.util.Set;
import java.util.List;
import java.util.HashSet;

import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.EntityEquipment;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.util.magicitems.MagicItems;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.util.magicitems.MagicItemData;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.item.CastItem;
import me.afterchange.spellengine.runtime.MagicLog;

public class StealItemSpell extends TargetedSpell implements TargetedEntitySpell {

	private Set<MagicItemData> stealable;

	private final ConfigData<Integer> amount;

	private final ConfigData<Boolean> offHand;
	private final ConfigData<Boolean> dropIfFull;
	private final ConfigData<Boolean> stealCastItems;

	private final String strInvalidItem;
	private final String strNoRoom;

	public StealItemSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		List<String> stealableItems = getConfigStringList("stealable-items", null);
		if (stealableItems != null && !stealableItems.isEmpty()) {
			stealable = new HashSet<>();

			for (String itemName : stealableItems) {
				MagicItemData data = MagicItems.getMagicItemDataFromString(itemName);
				if (data != null) stealable.add(data);
				else MagicLog.error("StealItemSpell '" + internalName + "' has an invalid item in 'stealable-items': " + itemName);
			}
		}

		amount = getConfigDataInt("amount", 0);

		offHand = getConfigDataBoolean("off-hand", false);
		dropIfFull = getConfigDataBoolean("drop-if-full", true);
		stealCastItems = getConfigDataBoolean("steal-cast-items", true);

		strInvalidItem = getConfigString("str-invalid-item", "Your target's item could not be stolen.");
		strNoRoom = getConfigString("str-no-room", "You have no room for that item.");
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!data.hasCaster()) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		LivingEntity caster = data.caster();
		LivingEntity target = data.target();

		EntityEquipment equipment = target.getEquipment();
		if (equipment == null) return noTarget(strInvalidItem, data);

		boolean offHand = this.offHand.get(data);
		ItemStack held = offHand ? equipment.getItemInOffHand() : equipment.getItemInMainHand();
		if (held.isEmpty()) return noTarget(strInvalidItem, data);

		if (stealable != null) {
			MagicItemData itemData = MagicItems.getMagicItemDataFromItemStack(held);
			if (itemData == null || !isStealable(itemData)) return noTarget(strInvalidItem, data);
		}

		if (!stealCastItems.get(data) && isCastItem(target, held)) return noTarget(strInvalidItem, data);

		int amount = this.amount.get(data);
		if (amount <= 0 || amount > held.getAmount()) amount = held.getAmount();

		ItemStack stolen = held.clone();
		stolen.setAmount(amount);

		boolean dropIfFull = this.dropIfFull.get(data);
		if (!dropIfFull && !hasRoom(caster, stolen)) return noTarget(strNoRoom, data);

		ItemStack remaining = held.clone();
		remaining.setAmount(held.getAmount() - amount);
		if (offHand) equipment.setItemInOffHand(remaining.getAmount() > 0 ? remaining : null);
		else equipment.setItemInMainHand(remaining.getAmount() > 0 ? remaining : null);

		give(caster, stolen);

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	private boolean isStealable(MagicItemData itemData) {
		for (MagicItemData data : stealable) {
			if (data.matches(itemData)) return true;
		}
		return false;
	}

	private boolean isCastItem(LivingEntity target, ItemStack item) {
		CastItem castItem = new CastItem(item);

		// A player's spellbook also knows the items they bound themselves.
		if (target instanceof Player player) {
			Spellbook spellbook = services.getSpellbook(player);
			if (spellbook != null && spellbook.getItemSpells().containsKey(castItem)) return true;
		}

		for (Spell spell : services.getSpellRegistry().getSpells()) {
			if (contains(spell.getCastItems(), castItem)
				|| contains(spell.getLeftClickCastItems(), castItem)
				|| contains(spell.getRightClickCastItems(), castItem)
				|| contains(spell.getConsumeCastItems(), castItem)) return true;
		}

		return false;
	}

	private static boolean contains(CastItem[] castItems, CastItem castItem) {
		if (castItems == null) return false;

		for (CastItem item : castItems) {
			if (castItem.equals(item)) return true;
		}

		return false;
	}

	private boolean hasRoom(LivingEntity caster, ItemStack item) {
		if (!(caster instanceof Player player)) return true;

		int room = 0;
		for (ItemStack content : player.getInventory().getStorageContents()) {
			if (content == null || content.isEmpty()) room += item.getMaxStackSize();
			else if (content.isSimilar(item)) room += Math.max(0, content.getMaxStackSize() - content.getAmount());

			if (room >= item.getAmount()) return true;
		}

		return false;
	}

	private void give(LivingEntity caster, ItemStack item) {
		if (caster instanceof Player player) {
			for (ItemStack leftover : player.getInventory().addItem(item).values()) drop(caster, leftover);
			return;
		}

		EntityEquipment equipment = caster.getEquipment();
		if (equipment != null && equipment.getItemInMainHand().isEmpty()) {
			equipment.setItemInMainHand(item);
			return;
		}

		drop(caster, item);
	}

	private void drop(LivingEntity caster, ItemStack item) {
		Item dropped = caster.getWorld().dropItem(caster.getLocation(), item);
		dropped.setPickupDelay(0);
	}

}
