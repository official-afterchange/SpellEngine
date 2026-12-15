package me.afterchange.spellengine.spells.targeted;

import org.bukkit.entity.Player;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.prompt.ChatPrompt;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.util.prompt.ChatPromptManager;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.SharedResource;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;

public class ConversationSpell extends TargetedSpell implements TargetedEntitySpell {

	// Shared by every spell of this class: created by the first, stopped when the last turns off.
	private static final SharedResource<ChatPromptManager> PROMPTS = new SharedResource<>(ChatPromptManager::stop);

	private final ChatPrompt prompt;

	public ConversationSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		prompt = ChatPrompt.fromConfig(getConfigSection("conversation"), spellName);

		PROMPTS.acquire(ChatPromptManager::new);
	}

	@Override
	public CastResult cast(SpellData data) {
		if (prompt == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		TargetInfo<Player> info = getTargetedPlayer(data);
		if (info.noTarget()) return noTarget(info);
		data = info.spellData();

		conversate(info.target(), data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (prompt == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		if (!(data.target() instanceof Player player)) return noTarget(data);

		conversate(player, data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	private void conversate(Player target, SpellData data) {
		PROMPTS.get().start(target, prompt, data);

		playSpellEffects(data);
	}

	@Override
	protected void turnOff() {
		super.turnOff();

		PROMPTS.release();
	}

}
