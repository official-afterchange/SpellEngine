package me.afterchange.spellengine.castmodifiers;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.util.ModifierResult;
import me.afterchange.spellengine.events.SpellCastEvent;
import me.afterchange.spellengine.events.ManaChangeEvent;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;
import me.afterchange.spellengine.events.SpellEngineGenericPlayerEvent;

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
