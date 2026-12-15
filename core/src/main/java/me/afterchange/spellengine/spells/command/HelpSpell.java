package me.afterchange.spellengine.spells.command;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.Collections;

import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.suggestion.BlockingSuggestionProvider;

import org.bukkit.entity.Player;
import org.bukkit.command.CommandSender;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.spells.CommandSpell;
import me.afterchange.spellengine.commands.parsers.SpellParser;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.text.ComponentUtil;
import me.afterchange.spellengine.util.text.TxtUtil;

public class HelpSpell extends CommandSpell implements BlockingSuggestionProvider.Strings<CommandSourceStack> {

	private String strUsage;
	private String strNoSpell;
	private String strDescLine;
	private String strCostLine;

	public HelpSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		strUsage = getConfigString("str-usage", "Usage: /cast " + name + " <spell>");
		strNoSpell = getConfigString("str-no-spell", "You do not know a spell by that name.");
		strDescLine = getConfigString("str-desc-line", "%s - %d");
		strCostLine = getConfigString("str-cost-line", "Cost: %c");
	}

	@Override
	public CastResult cast(SpellData data) {
		if (!(data.caster() instanceof Player caster)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		if (!data.hasArgs()) {
			sendMessage(strUsage, caster, data);
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		Spell spell = SpellEngine.getSpellByName(TxtUtil.arrayJoin(data.args(), ' '));
		Spellbook spellbook = SpellEngine.getSpellbook(caster);

		// Only the spells the player knows, never the internal helper spells (ops know every spell).
		if (spell == null || spell.isHelperSpell() || !spellbook.hasSpell(spell)) {
			sendMessage(strNoSpell, caster, data);
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		sendMessage(strDescLine, caster, data, "%s", spell.getName(), "%d", spell.getDescription());

		if (spell.getCostStr() != null && !spell.getCostStr().isEmpty())
			sendMessage(strCostLine, caster, data, "%c", spell.getCostStr());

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

		Spellbook spellbook = SpellEngine.getSpellbook(caster);
		return SpellEngine.spells().stream()
			.filter(spell -> !spell.isHelperSpell() && spellbook.hasSpell(spell))
			.map(spell -> SpellParser.escapeIfRequired(ComponentUtil.getPlainString(ComponentUtil.getMiniMessage(spell.getName()))))
			.toList();
	}

	public String getStrUsage() {
		return strUsage;
	}

	public void setStrUsage(String strUsage) {
		this.strUsage = strUsage;
	}

	public String getStrNoSpell() {
		return strNoSpell;
	}

	public void setStrNoSpell(String strNoSpell) {
		this.strNoSpell = strNoSpell;
	}

	public String getStrDescLine() {
		return strDescLine;
	}

	public void setStrDescLine(String strDescLine) {
		this.strDescLine = strDescLine;
	}

	public String getStrCostLine() {
		return strCostLine;
	}

	public void setStrCostLine(String strCostLine) {
		this.strCostLine = strCostLine;
	}

}
