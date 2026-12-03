package me.afterchange.spellengine.castmodifiers.customdata;

import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.events.SpellCastEvent;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.events.ManaChangeEvent;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.util.config.FunctionData;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;
import me.afterchange.spellengine.events.SpellEngineGenericPlayerEvent;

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

	public static float from(CustomData data, SpellEngineGenericPlayerEvent event) {
		return ((CustomDataFloat) data).get(new SpellData(event.getPlayer()));
	}

}
