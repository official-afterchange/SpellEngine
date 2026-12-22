package me.afterchange.spellengine.spells.command;

import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.List;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Collections;
import java.util.regex.Pattern;

import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.suggestion.BlockingSuggestionProvider;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.ItemStack;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.event.player.PlayerInteractEvent;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.spells.CommandSpell;
import me.afterchange.spellengine.util.compat.EventUtil;
import me.afterchange.spellengine.events.SpellLearnEvent;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.EffectPosition;
import me.afterchange.spellengine.commands.parsers.OwnedSpellParser;
import me.afterchange.spellengine.events.SpellLearnEvent.LearnSource;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.runtime.MagicLog;

public class TomeSpell extends CommandSpell implements BlockingSuggestionProvider.Strings<CommandSourceStack> {

	private static final Pattern INT_PATTERN = Pattern.compile("^\\d+$");
	private static final NamespacedKey KEY = new NamespacedKey(SpellEngine.getInstance(), "tome_data");

	private final Set<Material> tomeItems;

	private boolean consumeBook;
	private boolean cancelReadOnLearn;

	private final ConfigData<Boolean> allowOverwrite;
	private final ConfigData<Boolean> requireTeachPerm;

	private final ConfigData<Integer> maxUses;
	private final ConfigData<Integer> defaultUses;

	private String strUsage;
	private String strNoBook;
	private String strNoSpell;
	private String strLearned;
	private String strCantLearn;
	private String strCantTeach;
	private String strAlreadyKnown;
	private String strAlreadyHasSpell;

	public TomeSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		tomeItems = EnumSet.noneOf(Material.class);
		for (String name : getConfigStringList("tome-items", List.of("written_book"))) {
			Material material = Material.matchMaterial(name);
			if (material == null || !material.isItem() || material.isAir()) {
				MagicLog.error("TomeSpell '" + internalName + "' has an invalid item in 'tome-items': " + name);
				continue;
			}
			tomeItems.add(material);
		}
		if (tomeItems.isEmpty()) tomeItems.add(Material.WRITTEN_BOOK);

		consumeBook = getConfigBoolean("consume-book", false);
		allowOverwrite = getConfigDataBoolean("allow-overwrite", false);
		requireTeachPerm = getConfigDataBoolean("require-teach-perm", true);
		cancelReadOnLearn = getConfigBoolean("cancel-read-on-learn", true);

		maxUses = getConfigDataInt("max-uses", 5);
		defaultUses = getConfigDataInt("default-uses", -1);

		strUsage = getConfigString("str-usage", "Usage: While holding a written book, /cast " + name + " <spell> [uses]");
		strNoBook = getConfigString("str-no-book", "You must be holding a written book.");
		strNoSpell = getConfigString("str-no-spell", "You do not know a spell with that name.");
		strLearned = getConfigString("str-learned", "You have learned the %s spell.");
		strCantLearn = getConfigString("str-cant-learn", "You cannot learn the spell in this tome.");
		strCantTeach = getConfigString("str-cant-teach", "You cannot create a tome with that spell.");
		strAlreadyKnown = getConfigString("str-already-known", "You already know the %s spell.");
		strAlreadyHasSpell = getConfigString("str-already-has-spell", "That book already contains a spell.");
	}

	@Override
	public CastResult cast(SpellData data) {
		if (!(data.caster() instanceof Player player)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		if (!data.hasArgs()) {
			sendMessage(strUsage, player, data);
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		Spellbook spellbook = services.getSpellbook(player);
		Spell spell = services.getSpellRegistry().getByName(data.args()[0]);
		if (spell == null || !spellbook.hasSpell(spell)) {
			sendMessage(strNoSpell, player, data);
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}
		if (requireTeachPerm.get(data) && !services.getSpellbook(player).canTeach(spell)) {
			sendMessage(strCantTeach, player, data);
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		ItemStack item = player.getInventory().getItemInMainHand();
		if (!tomeItems.contains(item.getType())) {
			sendMessage(strNoBook, player, data);
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		if (!allowOverwrite.get(data) && item.getItemMeta().getPersistentDataContainer().has(KEY)) {
			sendMessage(strAlreadyHasSpell, player, data);
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		int uses = -1;
		if (data.args().length > 1 && INT_PATTERN.asMatchPredicate().test(data.args()[1])) uses = Integer.parseInt(data.args()[1]);
		item = createTome(spell, uses, item, data);
		player.getInventory().setItemInMainHand(item);

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	public boolean castFromConsole(CommandSender sender, String[] args) {
		return false;
	}

	@Override
	public @NotNull Iterable<@NotNull String> stringSuggestions(@NotNull CommandContext<CommandSourceStack> context, @NotNull CommandInput input) {
		CommandSourceStack stack = context.sender();

		CommandSender executor = Objects.requireNonNullElse(stack.getExecutor(), stack.getSender());
		if (!(executor instanceof Player caster)) return Collections.emptyList();

		return OwnedSpellParser.suggest(caster,
			requireTeachPerm.get(new SpellData(caster)) ? services.getSpellbook(caster)::canTeach : null
		);
	}

	public ItemStack createTome(Spell spell, int uses, ItemStack item, SpellData data) {
		int maxUses = this.maxUses.get(data);
		if (maxUses > 0 && uses > maxUses) uses = maxUses;
		else if (uses < 0) uses = defaultUses.get(data);

		if (item == null) {
			item = new ItemStack(Material.WRITTEN_BOOK);
			item.editMeta(BookMeta.class, meta -> meta.setTitle(getName() + ": " + spell.getName()));
		}

		int finalUses = uses;
		item.editMeta(meta -> meta.getPersistentDataContainer().set(KEY, PersistentDataType.STRING, spell.getInternalName() + (finalUses > 0 ? "," + finalUses : "")));
		return item;
	}

	@EventHandler
	public void onInteract(PlayerInteractEvent event) {
		if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
		if (!event.hasItem()) return;
		ItemStack item = event.getItem();
		if (item == null || !item.hasItemMeta()) return;

		String spellData = item.getItemMeta().getPersistentDataContainer().get(KEY, PersistentDataType.STRING);
		if (spellData == null || spellData.isEmpty()) return;

		String[] data = spellData.split(",");
		Spell spell = services.getSpellRegistry().getByInternalName(data[0]);
		int uses = -1;
		if (data.length > 1) uses = Integer.parseInt(data[1]);
		Spellbook spellbook = services.getSpellbook(event.getPlayer());
		if (spell == null) return;

		if (spellbook.hasSpell(spell)) {
			sendMessage(strAlreadyKnown, event.getPlayer(), SpellEngine.NULL_ARGS, "%s", spell.getName());
			return;
		}
		if (!spellbook.canLearn(spell)) {
			sendMessage(strCantLearn, event.getPlayer(), SpellEngine.NULL_ARGS, "%s", spell.getName());
			return;
		}
		// The tome is the item of the event's hand, which can be the off hand.
		SpellLearnEvent learnEvent = new SpellLearnEvent(spell, event.getPlayer(), LearnSource.TOME, item);
		EventUtil.call(learnEvent);
		if (learnEvent.isCancelled()) {
			sendMessage(strCantLearn, event.getPlayer(), SpellEngine.NULL_ARGS, "%s", spell.getName());
			return;
		}
		spellbook.addSpell(spell);
		spellbook.save();
		sendMessage(strLearned, event.getPlayer(), SpellEngine.NULL_ARGS, "%s", spell.getName());
		if (cancelReadOnLearn) event.setCancelled(true);

		if (uses > 0) {
			uses--;
			String tomeData = uses > 0 ? data[0] + "," + uses : "";
			item.editMeta(meta -> {
				if (tomeData.isEmpty()) meta.getPersistentDataContainer().remove(KEY);
				else meta.getPersistentDataContainer().set(KEY, PersistentDataType.STRING, tomeData);
			});
		}
		if (uses <= 0 && consumeBook) event.getPlayer().getInventory().setItem(event.getHand(), null);
		playSpellEffects(EffectPosition.DELAYED, event.getPlayer(), new SpellData(event.getPlayer()));
	}

	public boolean shouldConsumeBook() {
		return consumeBook;
	}

	public void setConsumeBook(boolean consumeBook) {
		this.consumeBook = consumeBook;
	}

	public boolean shouldCancelReadOnLearn() {
		return cancelReadOnLearn;
	}

	public void setCancelReadOnLearn(boolean cancelReadOnLearn) {
		this.cancelReadOnLearn = cancelReadOnLearn;
	}

	public String getStrUsage() {
		return strUsage;
	}

	public void setStrUsage(String strUsage) {
		this.strUsage = strUsage;
	}

	public String getStrNoBook() {
		return strNoBook;
	}

	public void setStrNoBook(String strNoBook) {
		this.strNoBook = strNoBook;
	}

	public String getStrNoSpell() {
		return strNoSpell;
	}

	public void setStrNoSpell(String strNoSpell) {
		this.strNoSpell = strNoSpell;
	}

	public String getStrLearned() {
		return strLearned;
	}

	public void setStrLearned(String strLearned) {
		this.strLearned = strLearned;
	}

	public String getStrCantTeach() {
		return strCantTeach;
	}

	public void setStrCantTeach(String strCantTeach) {
		this.strCantTeach = strCantTeach;
	}

	public String getStrCantLearn() {
		return strCantLearn;
	}

	public void setStrCantLearn(String strCantLearn) {
		this.strCantLearn = strCantLearn;
	}

	public String getStrAlreadyKnown() {
		return strAlreadyKnown;
	}

	public void setStrAlreadyKnown(String strAlreadyKnown) {
		this.strAlreadyKnown = strAlreadyKnown;
	}

	public String getStrAlreadyHasSpell() {
		return strAlreadyHasSpell;
	}

	public void setStrAlreadyHasSpell(String strAlreadyHasSpell) {
		this.strAlreadyHasSpell = strAlreadyHasSpell;
	}

}
