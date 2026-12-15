package me.afterchange.spellengine.spells.command;

import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;
import java.util.Collection;
import java.util.Collections;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.TextComponent;

import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.suggestion.BlockingSuggestionProvider;

import org.bukkit.entity.Player;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.spells.PassiveSpell;
import me.afterchange.spellengine.spells.CommandSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellFilter;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.text.TxtUtil;
import me.afterchange.spellengine.util.entity.PlayerUtil;
import me.afterchange.spellengine.util.text.ComponentUtil;

// Advanced perm is for listing other player's spells

public class ListSpell extends CommandSpell implements BlockingSuggestionProvider.Strings<CommandSourceStack> {

	private final List<String> spellsToHide;

	private final ConfigData<Boolean> reloadGrantedSpells;
	private final ConfigData<Boolean> onlyShowCastableSpells;

	private String strPrefix;
	private String strNoSpells;

	private SpellFilter filter;

	public ListSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		spellsToHide = getConfigStringList("spells-to-hide", null);

		reloadGrantedSpells = getConfigDataBoolean("reload-granted-spells", true);
		onlyShowCastableSpells = getConfigDataBoolean("only-show-castable-spells", false);

		strPrefix = getConfigString("str-prefix", "Known spells:");
		strNoSpells = getConfigString("str-no-spells", "You do not know any spells.");
	}

	@Override
	protected void initialize() {
		super.initialize();

		filter = getConfigSpellFilter("filter");
	}

	@Override
	public CastResult cast(SpellData data) {
		if (!(data.caster() instanceof Player caster)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		Spellbook spellbook = SpellEngine.getSpellbook(caster);
		ComponentLike extra = Component.space();
		if (data.hasArgs() && spellbook.hasAdvancedPerm("list")) {
			Player player = PlayerUtil.matchSinglePlayer(data.args()[0]);
			if (player != null) {
				spellbook = SpellEngine.getSpellbook(player);

				extra = Component.text()
					.append(Component.text(" ("))
					.append(player.displayName())
					.append(Component.text(") "));
			}
		}

		if (reloadGrantedSpells.get(data)) spellbook.addGrantedSpells();

		boolean onlyShowCastableSpells = this.onlyShowCastableSpells.get(data);
		Spellbook finalSpellbook = spellbook;

		List<Spell> spells = SpellEngine.getSpellsOrdered()
			.stream()
			.filter(spell -> shouldListSpell(spell, finalSpellbook, onlyShowCastableSpells))
			.sorted()
			.toList();

		if (spells.isEmpty()) {
			sendMessage(strNoSpells, caster, data);
			return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
		}

		TextComponent.Builder message = Component.text()
			.append(ComponentUtil.getMiniMessage(strPrefix))
			.append(extra);

		boolean prev = false;
		for (Spell spell : spells) {
			if (shouldListSpell(spell, spellbook, onlyShowCastableSpells)) {
				if (prev) message.append(Component.text(", "));

				message.append(ComponentUtil.getMiniMessage(spell.getName()));
				prev = true;
			}
		}

		caster.sendMessage(ComponentUtil.getMessageText(message));
		playSpellEffects(data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	public boolean castFromConsole(CommandSender sender, String[] args) {
		Component message;

		Collection<Spell> spells = SpellEngine.spells();
		if (args != null && args.length > 0) {
			Player player = PlayerUtil.matchSinglePlayer(args[0]);
			if (player == null) {
				sender.sendPlainMessage("No such player.");
				return true;
			}

			spells = SpellEngine.getSpellbook(player).getSpells();
			message = Component.text(player.getName() + "'s spells: ");
		} else message = Component.text("All spells: ");

		boolean prev = false;
		for (Spell spell : spells) {
			if (prev) message = message.append(Component.text(", "));

			message = message.append(ComponentUtil.getMiniMessage(spell.getName()));
			prev = true;
		}

		sender.sendMessage(message);

		return true;
	}

	@Override
	public @NotNull Iterable<@NotNull String> stringSuggestions(@NotNull CommandContext<CommandSourceStack> context, @NotNull CommandInput input) {
		CommandSourceStack stack = context.sender();

		CommandSender executor = Objects.requireNonNullElse(stack.getExecutor(), stack.getSender());
		if (executor instanceof Player caster) {
			Spellbook spellbook = SpellEngine.getSpellbook(caster);
			if (!spellbook.hasAdvancedPerm("list")) return Collections.emptyList();
		} else if (!(executor instanceof ConsoleCommandSender)) return Collections.emptyList();

		return TxtUtil.tabCompletePlayerName(executor);
	}

	private boolean shouldListSpell(Spell spell, Spellbook spellbook, boolean onlyShowCastableSpells) {
		if (spell.isHelperSpell()) return false;
		if (!spellbook.hasSpell(spell, false)) return false;
		if (onlyShowCastableSpells && (!spellbook.canCast(spell) || spell instanceof PassiveSpell)) return false;
		if (spellsToHide != null && spellsToHide.contains(spell.getInternalName())) return false;
		return filter.check(spell);
	}

	public List<String> getSpellsToHide() {
		return spellsToHide;
	}

	public String getStrPrefix() {
		return strPrefix;
	}

	public void setStrPrefix(String strPrefix) {
		this.strPrefix = strPrefix;
	}

	public String getStrNoSpells() {
		return strNoSpells;
	}

	public void setStrNoSpells(String strNoSpells) {
		this.strNoSpells = strNoSpells;
	}

	public SpellFilter getFilter() {
		return filter;
	}

	public void setFilter(SpellFilter filter) {
		this.filter = filter;
	}

}
