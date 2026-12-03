package dev.spellengine.events;

import org.bukkit.entity.Player;

import dev.spellengine.Spell;
import dev.spellengine.Spellbook;
import dev.spellengine.util.CastItem;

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
