package me.afterchange.spellengine.events;

import org.bukkit.entity.Player;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.util.item.CastItem;

public class SpellSelectionChangedEvent extends SpellEvent {

	private CastItem castItem;
	private Spellbook spellbook;

	public SpellSelectionChangedEvent(Spell spell, Player caster, CastItem castItem, Spellbook spellbook) {
		super(spell, caster);
		this.castItem = castItem;
		this.spellbook = spellbook;
	}
	
	public CastItem getCastItem() {
		return castItem;
	}
	
	public Spellbook getSpellbook() {
		return spellbook;
	}

}
