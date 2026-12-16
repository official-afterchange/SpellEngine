package me.afterchange.spellengine.spells.targeted;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.bukkit.entity.Player;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;

public class ParseSpell extends TargetedSpell implements TargetedEntitySpell {

	private final ConfigData<String> parseTo;
	private final ConfigData<String> operation;
	private final ConfigData<String> firstVariable;
	private final ConfigData<String> expectedValue;
	private final ConfigData<String> secondVariable;
	private final ConfigData<String> parseToVariable;
	private final ConfigData<String> variableToParse;

	public ParseSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		operation = getConfigDataString("operation", "normal"); //.toLowerCase();

		parseTo = getConfigDataString("parse-to", "");
		expectedValue = getConfigDataString("expected-value", "");
		parseToVariable = getConfigDataString("parse-to-variable", "");
		variableToParse = getConfigDataString("variable-to-parse", "");
		firstVariable = getConfigDataString("first-variable", "");
		secondVariable = getConfigDataString("second-variable", "");
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<Player> info = getTargetedPlayer(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!(data.target() instanceof Player target)) return noTarget(data);

		switch (operation.get(data)) {
			case "translate", "normal" -> {
				String expectedValue = this.expectedValue.get(data);

				String receivedValue = services.getVariableManager().getStringValue(variableToParse.get(data), target);
				if (!receivedValue.equalsIgnoreCase(expectedValue) && !expectedValue.contains("any")) break;

				services.getVariableManager().set(parseToVariable.get(data), target, parseTo.get(data));
			}
			case "difference" -> {
				double primary = services.getVariableManager().getValue(firstVariable.get(data), target);
				double secondary = services.getVariableManager().getValue(secondVariable.get(data), target);
				double diff = Math.abs(primary - secondary);

				services.getVariableManager().set(parseToVariable.get(data), target, diff);
			}
			case "append" -> {
				String expectedValue = this.expectedValue.get(data);

				String receivedValue = services.getVariableManager().getStringValue(variableToParse.get(data), target);
				if (!receivedValue.equalsIgnoreCase(expectedValue) && !expectedValue.contains("any")) break;

				String parseToVariable = this.parseToVariable.get(data);
				receivedValue = services.getVariableManager().getStringValue(parseToVariable, target) + receivedValue + parseTo.get(data);

				services.getVariableManager().set(parseToVariable, target, receivedValue);
			}
			case "regex", "regexp" -> {
				Pattern pattern = Pattern.compile(expectedValue.get(data));
				String parseTo = this.parseTo.get(data);

				String receivedValue = services.getVariableManager().getStringValue(variableToParse.get(data), target);
				Matcher matcher = pattern.matcher(receivedValue);

				StringBuilder found = new StringBuilder();
				while (matcher.find()) {
					if (!parseTo.isEmpty()) {
						// If there is replacement text, replace and exit.
						matcher.reset();
						found.append(matcher.replaceAll(parseTo));
						break;
					}

					// Otherwise, collect found text.
					found.append(matcher.group());
				}

				services.getVariableManager().set(parseToVariable.get(data), target, found.toString());
			}
			default -> {
				return new CastResult(PostCastAction.ALREADY_HANDLED, data);
			}
		}

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
