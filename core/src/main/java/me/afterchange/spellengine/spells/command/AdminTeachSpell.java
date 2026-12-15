package me.afterchange.spellengine.spells.command;

import java.util.Set;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Collection;
import java.util.stream.Collectors;

import org.incendo.cloud.bukkit.parser.PlayerParser;
import org.incendo.cloud.suggestion.SuggestionProvider;
import org.incendo.cloud.parser.aggregate.AggregateParser;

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
import me.afterchange.spellengine.commands.parsers.VarargsParser;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.SpellUtil;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.PlayerUtil;

// NOTE: THIS DOES NOT PERFORM MANY SAFETY CHECKS, IT IS MEANT TO BE FAST FOR ADMINS
// NOTE: THIS CURRENTLY ONLY CASTS FROM CONSOLE

public class AdminTeachSpell extends CommandSpell {

	private static final SuggestionProvider<CommandSourceStack> SUGGESTIONS = AggregateParser
		.<CommandSourceStack>builder()
		.withComponent("player", PlayerParser.playerParser())
		.withComponent("spells", VarargsParser.varargsParser(new SpellParser<>()))
		.withDirectMapper(Object.class, ((commandContext, context) -> new Object()))
		.build()
		.suggestionProvider();

	private final String strUsage;
	private final String strNoTarget;
	private final String strNoSpellbook;
	private final String strNoSpells;
	private final String strUnknownNodes;
	private final String strComplete;

	public AdminTeachSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		strUsage = getConfigString("str-usage", "Usage: <player> <spell permission name> [spell permission name...]");
		strNoTarget = getConfigString("str-no-target", "Player '%player' is not online.");
		strNoSpellbook = getConfigString("str-no-spellbook", "The spellbook of '%player' is not loaded.");
		strNoSpells = getConfigString("str-no-spells", "No spell matches the given permission names.");
		strUnknownNodes = getConfigString("str-unknown-nodes", "No spell matches: %nodes");
		strComplete = getConfigString("str-complete", "Taught %count spell(s) to %player.");
	}

	@Override
	public CastResult cast(SpellData data) {
		return new CastResult(PostCastAction.ALREADY_HANDLED, data);
	}

	@Override
	public boolean castFromConsole(CommandSender sender, String[] args) {
		// Format is <target> <node> <node> <...>
		if (args.length < 2) {
			sender.sendMessage(strUsage);
			return true;
		}

		Player targetPlayer = PlayerUtil.matchSinglePlayer(args[0]);
		if (targetPlayer == null) {
			sender.sendMessage(strNoTarget.replace("%player", args[0]));
			return true;
		}

		Spellbook spellbook = SpellEngine.getSpellbook(targetPlayer);
		if (spellbook == null || spellbook.getSpells() == null) {
			sender.sendMessage(strNoSpellbook.replace("%player", targetPlayer.getName()));
			return true;
		}

		Set<String> nodeSet = new HashSet<>(Arrays.asList(args).subList(1, args.length));

		// The spell map is not thread safe (a reload replaces it on the main thread), so this stays synchronous.
		Collection<Spell> spells = SpellUtil.getSpellsByPermissionNames(SpellEngine.spells(), nodeSet);
		if (spells.isEmpty()) {
			sender.sendMessage(strNoSpells);
			return true;
		}

		Set<String> unknownNodes = new HashSet<>(nodeSet);
		spells.forEach(spell -> unknownNodes.remove(spell.getPermissionName()));
		if (!unknownNodes.isEmpty())
			sender.sendMessage(strUnknownNodes.replace("%nodes", unknownNodes.stream().sorted().collect(Collectors.joining(", "))));

		spells.forEach(spellbook::addSpell);
		spellbook.save();

		sender.sendMessage(strComplete
			.replace("%count", String.valueOf(spells.size()))
			.replace("%player", targetPlayer.getName())
		);
		return true;
	}

	@Override
	public SuggestionProvider<CommandSourceStack> suggestionProvider() {
		return SUGGESTIONS;
	}

}
