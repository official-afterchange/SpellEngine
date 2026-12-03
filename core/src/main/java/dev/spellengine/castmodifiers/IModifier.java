package dev.spellengine.castmodifiers;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import dev.spellengine.util.SpellData;
import dev.spellengine.util.ModifierResult;
import dev.spellengine.events.SpellCastEvent;
import dev.spellengine.events.ManaChangeEvent;
import dev.spellengine.events.SpellTargetEvent;
import dev.spellengine.events.SpellTargetLocationEvent;
import dev.spellengine.events.SpellEngineGenericPlayerEvent;

public interface IModifier {

	boolean apply(SpellCastEvent event);
	boolean apply(ManaChangeEvent event);
	boolean apply(SpellTargetEvent event);
	boolean apply(SpellTargetLocationEvent event);
	boolean apply(SpellEngineGenericPlayerEvent event);

	ModifierResult apply(LivingEntity caster, SpellData data);
	ModifierResult apply(LivingEntity caster, LivingEntity target, SpellData data);
	ModifierResult apply(LivingEntity caster, Location target, SpellData data);

	boolean check(LivingEntity livingEntity);
	boolean check(LivingEntity livingEntity, LivingEntity entity);
	boolean check(LivingEntity livingEntity, Location location);

}
