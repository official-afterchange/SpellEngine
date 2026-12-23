package me.afterchange.spellengine.spells.targeted;

import org.junit.jupiter.api.Test;

import org.bukkit.util.BlockVector;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StructureSpellTest {

	@Test
	void theCheckedBlocksFollowTheRotationAndTheMirror() {
		assertEquals(new BlockVector(1, 2, 3), StructureSpell.transform(1, 2, 3, StructureRotation.NONE, Mirror.NONE));
		assertEquals(new BlockVector(-3, 2, 1), StructureSpell.transform(1, 2, 3, StructureRotation.CLOCKWISE_90, Mirror.NONE));
		assertEquals(new BlockVector(-1, 2, -3), StructureSpell.transform(1, 2, 3, StructureRotation.CLOCKWISE_180, Mirror.NONE));
		assertEquals(new BlockVector(3, 2, -1), StructureSpell.transform(1, 2, 3, StructureRotation.COUNTERCLOCKWISE_90, Mirror.NONE));
		assertEquals(new BlockVector(1, 2, -3), StructureSpell.transform(1, 2, 3, StructureRotation.NONE, Mirror.LEFT_RIGHT));
		assertEquals(new BlockVector(-1, 2, 3), StructureSpell.transform(1, 2, 3, StructureRotation.NONE, Mirror.FRONT_BACK));
	}

}
