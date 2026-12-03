package dev.spellengine.spells.passive;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;

import org.jetbrains.annotations.NotNull;

import dev.spellengine.util.Name;
import dev.spellengine.util.SpellFilter;
import dev.spellengine.util.OverridePriority;
import dev.spellengine.events.SpellSelectionChangedEvent;
import dev.spellengine.spells.passive.util.PassiveListener;

@Name("spellselect")
public class SpellSelectListener extends PassiveListener {

	private SpellFilter filter;

	@Override
	public void initialize(@NotNull String var) {
		if (var.isEmpty()) return;
		filter = SpellFilter.fromLegacyString(var);
	}

	@OverridePriority
	@EventHandler
	public void onSpellSelect(SpellSelectionChangedEvent event) {
		if (!(event.getCaster() instanceof Player caster)) return;
		if (!canTrigger(caster)) return;
		if (filter != null && !filter.check(event.getSpell())) return;
		passiveSpell.activate(caster);
	}

}
