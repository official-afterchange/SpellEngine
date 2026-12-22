package me.afterchange.spellengine;

import org.jetbrains.annotations.ApiStatus;
import java.io.File;
import java.util.Date;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.runtime.ErrorReporter;
import me.afterchange.spellengine.events.SpellCastEvent;
import me.afterchange.spellengine.events.SpellLearnEvent;
import me.afterchange.spellengine.events.SpellCastedEvent;
import me.afterchange.spellengine.events.SpellForgetEvent;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;
import me.afterchange.spellengine.runtime.MagicEvents;
import me.afterchange.spellengine.runtime.MagicLog;

@ApiStatus.Internal
public class MagicLogger implements Listener {

	private static final DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	private FileWriter writer;
	
	MagicLogger(SpellEngine plugin) {
		File file = new File(plugin.getDataFolder(), "log-" + System.currentTimeMillis() + ".txt");
		try {
			writer = new FileWriter(file, true);
			MagicEvents.register(this);
		} catch (IOException e) {
			ErrorReporter.report(e);
		}
	}
	
	void disable() {
		if (writer != null) {
			try {
				writer.flush();
				writer.close();
			} catch (IOException e) {
				ErrorReporter.report(e);
			}
		}
		writer = null;
	}
	
	@EventHandler(priority = EventPriority.MONITOR)
	public void onSpellLearn(SpellLearnEvent event) {
		log("LEARN" + 
				"; spell=" + event.getSpell().getInternalName() + 
				"; player=" + event.getLearner().getName() + 
				"; loc=" + formatLoc(event.getLearner().getLocation()) +
				"; source=" + event.getSource().name() +
				"; teacher=" + getTeacherName(event.getTeacher()) +
				"; cancelled=" + event.isCancelled());
	}
	
	@EventHandler(priority = EventPriority.MONITOR)
	public void onSpellForget(SpellForgetEvent event) {
		log("FORGET" + 
				"; spell=" + event.getSpell().getInternalName() + 
				"; player=" + event.getForgetter().getName() + 
				"; loc=" + formatLoc(event.getForgetter().getLocation()) +
				"; cancelled=" + event.isCancelled());
	}
	
	@EventHandler(priority = EventPriority.MONITOR)
	public void onSpellCast(SpellCastEvent event) {
		log("BEGIN CAST" + 
				"; spell=" + event.getSpell().getInternalName() + 
				"; caster=" + event.getCaster().getName() + 
				"; loc=" + formatLoc(event.getCaster().getLocation()) +
				"; state=" + event.getSpellCastState().name() +
				"; power=" + event.getPower() +
				"; cancelled=" + event.isCancelled());
	}
	
	@EventHandler(priority = EventPriority.MONITOR)
	public void onSpellTarget(SpellTargetEvent event) {
		LivingEntity caster = event.getCaster();
		log("TARGET ENTITY" +
				"; spell=" + event.getSpell().getInternalName() + 
				"; caster=" + (caster != null ? caster.getName() : "null") + 
				"; casterLoc=" + (caster != null ? formatLoc(caster.getLocation()) : "null") +
				"; target=" + getTargetName(event.getTarget()) + 
				"; targetLoc=" + formatLoc(event.getTarget().getLocation()) +
				"; cancelled=" + event.isCancelled());
	}
	
	@EventHandler(priority = EventPriority.MONITOR)
	public void onSpellTargetLocation(SpellTargetLocationEvent event) {
		log("TARGET LOCATION" +
				"; spell=" + event.getSpell().getInternalName() + 
				"; caster=" + event.getCaster().getName() + 
				"; casterLoc=" + formatLoc(event.getCaster().getLocation()) +
				"; targetLoc=" + formatLoc(event.getTargetLocation()) +
				"; cancelled=" + event.isCancelled());
	}
	
	@EventHandler(priority = EventPriority.MONITOR)
	public void onSpellCasted(SpellCastedEvent event) {
		log("END CAST" +
				"; spell=" + event.getSpell().getInternalName() + 
				"; caster=" + event.getCaster().getName() + 
				"; loc=" + formatLoc(event.getCaster().getLocation()) +
				"; state=" + event.getSpellCastState().name() +
				"; power=" + event.getPower() +
				"; result=" + event.getPostCastAction().name());
	}
	
	private String formatLoc(Location location) {
		return location.getWorld().getName() + ',' + location.getBlockX() + ',' + location.getBlockY() + ',' + location.getBlockZ();
	}
	
	private String getTargetName(LivingEntity target) {
		if (target instanceof Player) return target.getName();
		return target.getType().name();
	}
	
	private String getTeacherName(Object o) {
		if (o == null) return "none";
		if (o instanceof Player player) return "player-" + player.getName();
		if (o instanceof Spell spell) return "spell-" + spell.getInternalName();
		if (o instanceof Block block) return "block-" + formatLoc(block.getLocation());
		return o.toString();
	}
	
	private void log(String string) {
		if (writer == null) return;
		try {
			writer.write('[' + dateFormat.format(new Date()) + "] " + string + '\n');
		} catch (IOException e) {
			MagicLog.debugException(e);
		}
	}
	
}
