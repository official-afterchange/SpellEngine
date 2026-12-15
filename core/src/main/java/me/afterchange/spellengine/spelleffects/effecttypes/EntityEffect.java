package me.afterchange.spellengine.spelleffects.effecttypes;

import java.util.Set;
import java.util.HashSet;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.entity.EntityData;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.spelleffects.trackers.TimedMount;
import me.afterchange.spellengine.spelleffects.trackers.MountedEffectEntities;
import me.afterchange.spellengine.util.config.ConfigDataUtil;
import me.afterchange.spellengine.util.entity.MobUtil;

@Name("entity")
public class EntityEffect extends SpellEffect {

	public static final Set<Entity> entities = new HashSet<>();

	public static final String ENTITY_TAG = "MS_ENTITY";

	private EntityData entityData;

	protected ConfigData<Integer> duration;

	private ConfigData<Boolean> gravity;

	@Override
	protected void loadFromConfig(ConfigurationSection config) {
		ConfigurationSection section = config.getConfigurationSection("entity");
		if (section == null) return;

		entityData = new EntityData(section);

		duration = ConfigDataUtil.getInteger(section, "duration", 0);

		gravity = ConfigDataUtil.getBoolean(section, "gravity", false);
	}

	@Override
	protected Entity playEntityEffectLocation(Location location, SpellData data) {
		return entityData.spawn(location, data, entity -> {
			entity.setGravity(gravity.get(data));
		}, entity -> {
			postSpawn(entity);
			MobUtil.forEachPassenger(entity, this::postSpawn);
		});
	}

	private void postSpawn(Entity entity) {
		entity.setPersistent(false);
		entity.addScoreboardTag(ENTITY_TAG);
	}

	@Override
	protected Runnable playEffectEntity(Entity entity, SpellData data) {
		// On a position such as caster or target, the entities ride it for a while instead of standing still.
		if (entity != null && entityData != null && isMountingEntity().get(data)) {
			TimedMount.start(this, entity, data);
			return null;
		}

		return super.playEffectEntity(entity, data);
	}

	@Override
	public Runnable playEffectLocation(Location location, SpellData data) {
		Entity entity = playEntityEffectLocation(location, data);
		if (entity == null) return null;

		entities.add(entity);

		int duration = this.duration.get(data);
		if (duration > 0) MagicScheduler.runLater(() -> {
			entities.remove(entity);
			entity.remove();
		}, duration);

		return null;
	}

	@Override
	public void turnOff() {
		entities.forEach(Entity::remove);
		entities.clear();

		TimedMount.removeAll();
		MountedEffectEntities.removeFading();
	}

}
