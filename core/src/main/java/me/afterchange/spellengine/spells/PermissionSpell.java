package me.afterchange.spellengine.spells;

import java.util.Set;
import java.util.List;
import java.util.HashSet;

import org.bukkit.permissions.PermissionAttachment;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.config.ConfigData;

public class PermissionSpell extends InstantSpell {

	private final ConfigData<Integer> duration;

	private final List<String> permissionNodes;

	// The permissions given and not yet taken back, so that a reload takes them back too: the server
	// removes an attachment with a duration through a task, which a reload cancels.
	private final Set<PermissionAttachment> attachments = new HashSet<>();

	public PermissionSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		duration = getConfigDataInt("duration", 0);
		permissionNodes = getConfigStringList("permission-nodes", null);
	}

	@Override
	public CastResult cast(SpellData data) {
		if (permissionNodes == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		int duration = this.duration.get(data);
		if (duration <= 0) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		PermissionAttachment attachment = data.caster().addAttachment(SpellEngine.getInstance());
		for (String node : permissionNodes) attachment.setPermission(node, true);
		attachments.add(attachment);

		MagicScheduler.runLater(() -> {
			if (attachments.remove(attachment)) attachment.remove();
		}, duration);

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	public void turnOff() {
		attachments.forEach(PermissionAttachment::remove);
		attachments.clear();
	}

}
