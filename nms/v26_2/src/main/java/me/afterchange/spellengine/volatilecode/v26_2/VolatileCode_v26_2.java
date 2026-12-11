package me.afterchange.spellengine.volatilecode.v26_2;

import java.util.List;
import java.util.Collections;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;

import net.kyori.adventure.text.Component;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.advancement.AdvancementDisplay;

import net.minecraft.advancements.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.ImpossibleTrigger;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;

import me.afterchange.spellengine.volatilecode.VolatileCodeHelper;
import me.afterchange.spellengine.volatilecode.latest.VolatileCodeLatest;

/**
 * Paper 26.2: the rest of the latest NMS code works as is; only the advancement API used by toasts differs
 * (Advancement.Builder#display takes a background, and the packet takes advancements without a position).
 */
public class VolatileCode_v26_2 extends VolatileCodeLatest {

	public VolatileCode_v26_2(VolatileCodeHelper helper) throws Exception {
		super(helper);
	}

	@Override
	public void sendToastEffect(Player receiver, ItemStack icon, AdvancementDisplay.Frame frameType, Component text) {
		var iconNms = CraftItemStack.asTemplate(icon);
		var textNms = PaperAdventure.asVanilla(text);
		var description = PaperAdventure.asVanilla(Component.empty());
		AdvancementType frame;
		try {
			frame = AdvancementType.valueOf(frameType.name());
		} catch (IllegalArgumentException ignored) {
			frame = AdvancementType.TASK;
		}

		AdvancementHolder advancement = Advancement.Builder.advancement()
				.display(iconNms, textNms, description, null, frame, true, false, true)
				.addCriterion("impossible", new Criterion<>(new ImpossibleTrigger(), new ImpossibleTrigger.TriggerInstance()))
				.build(TOAST_KEY);

		AdvancementProgress progress = new AdvancementProgress();
		progress.update(new AdvancementRequirements(List.of(List.of("impossible"))));
		progress.grantProgress("impossible");

		ServerPlayer player = ((CraftPlayer) receiver).getHandle();
		player.connection.send(new ClientboundUpdateAdvancementsPacket(
				false,
				Collections.singleton(advancement),
				Collections.emptySet(),
				Collections.singletonMap(TOAST_KEY, progress),
				true
		));
		player.connection.send(new ClientboundUpdateAdvancementsPacket(
				false,
				Collections.emptySet(),
				Collections.singleton(TOAST_KEY),
				Collections.emptyMap(),
				true
		));
	}

}
