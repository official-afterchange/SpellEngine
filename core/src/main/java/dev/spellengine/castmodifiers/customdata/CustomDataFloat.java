package dev.spellengine.castmodifiers.customdata;

import dev.spellengine.util.SpellData;
import dev.spellengine.events.SpellCastEvent;
import dev.spellengine.util.config.ConfigData;
import dev.spellengine.events.ManaChangeEvent;
import dev.spellengine.events.SpellTargetEvent;
import dev.spellengine.util.config.FunctionData;
import dev.spellengine.events.SpellTargetLocationEvent;
import dev.spellengine.events.MagicSpellsGenericPlayerEvent;

public class CustomDataFloat extends CustomData {

	private String invalidText;
	private boolean isValid = false;
	private ConfigData<Float> customData;

	public CustomDataFloat(String data) {
		if (data == null) {
			invalidText = "Number was not defined.";
			return;
		}

		try {
			float value = Float.parseFloat(data);
			customData = spellData -> value;
		} catch (NumberFormatException e) {
			customData = FunctionData.build(data, Double::floatValue, 0f);
			if (customData == null) {
				invalidText = "Number or function is invalid.";
				return;
			}
		}

		isValid = true;
	}

	@Override
	public boolean isValid() {
		return isValid;
	}

	@Override
	public String getInvalidText() {
		return invalidText;
	}

	public float get(SpellData data) {
		return customData.get(data);
	}

	public static float from(CustomData data, SpellData spellData) {
		return ((CustomDataFloat) data).get(spellData);
	}

	public static float from(CustomData data, SpellCastEvent event) {
		return ((CustomDataFloat) data).get(event.getSpellData());
	}

	public static float from(CustomData data, ManaChangeEvent event) {
		return ((CustomDataFloat) data).get(new SpellData(event.getPlayer()));
	}

	public static float from(CustomData data, SpellTargetEvent event) {
		return ((CustomDataFloat) data).get(event.getSpellData());
	}

	public static float from(CustomData data, SpellTargetLocationEvent event) {
		return ((CustomDataFloat) data).get(event.getSpellData());
	}

	public static float from(CustomData data, MagicSpellsGenericPlayerEvent event) {
		return ((CustomDataFloat) data).get(new SpellData(event.getPlayer()));
	}

}
