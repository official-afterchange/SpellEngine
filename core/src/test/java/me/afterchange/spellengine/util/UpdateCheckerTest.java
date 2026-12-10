package me.afterchange.spellengine.util;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.Test;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.SpellEngineTestBase;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The update checker: which versions count as newer, and who is told about one.
 */
class UpdateCheckerTest extends SpellEngineTestBase {

	@Test
	void versionsAreComparedByNumberThenStage() {
		assertTrue(UpdateChecker.compareVersions("1.0-Beta-6", "1.0-Beta-5") > 0);
		assertTrue(UpdateChecker.compareVersions("1.0-Beta-10", "1.0-Beta-9") > 0, "numbers, not text");
		assertTrue(UpdateChecker.compareVersions("1.0-RC-1", "1.0-Beta-10") > 0);
		assertTrue(UpdateChecker.compareVersions("1.0", "1.0-RC-3") > 0, "a release comes after its pre-releases");
		assertTrue(UpdateChecker.compareVersions("1.1-Alpha-1", "1.0") > 0);
		assertTrue(UpdateChecker.compareVersions("1.0-Beta-4", "1.0-Beta-5") < 0);
		assertEquals(0, UpdateChecker.compareVersions("1.0-beta-5", "1.0-Beta-5"), "case is ignored");
		assertEquals(0, UpdateChecker.compareVersions("1.0.0", "1.0"));
		assertEquals(0, UpdateChecker.compareVersions("nightly", "1.0-Beta-5"), "an unreadable version is never newer");
	}

	@Test
	void aNewerReleaseIsShownToPlayersWithThePermission() {
		PlayerMock admin = addCaster();
		PlayerMock player = server.addPlayer();
		drain(admin);
		drain(player);

		UpdateChecker checker = started("v1.0-Beta-99");
		assertEquals("1.0-Beta-99", checker.getNewerVersion());
		assertTrue(drain(admin).stream().anyMatch(message -> message.contains("1.0-Beta-99")), "an op has every permission");
		assertTrue(drain(player).isEmpty());

		PlayerMock joining = server.addPlayer();
		joining.setOp(true);
		joining.disconnect();
		joining.reconnect();
		assertTrue(drain(joining).stream().anyMatch(message -> message.contains("1.0-Beta-99")), "told when joining");
	}

	@Test
	void theSameOrAnOlderReleaseIsNotShown() {
		PlayerMock admin = addCaster();
		drain(admin);

		assertNull(started("1.0-Beta-5").getNewerVersion());
		assertNull(started("1.0-Beta-4").getNewerVersion());
		assertTrue(drain(admin).isEmpty());
	}

	@Test
	void aFailedCheckShowsNothing() {
		UpdateChecker checker = new UpdateChecker("1.0-Beta-5", () -> CompletableFuture.failedFuture(new RuntimeException("offline")));
		checker.check();
		server.getScheduler().performOneTick();

		assertNull(checker.getNewerVersion());
	}

	/**
	 * A checker for version 1.0-Beta-5 whose check found this release.
	 */
	private UpdateChecker started(String latestTag) {
		UpdateChecker checker = new UpdateChecker("1.0-Beta-5", () -> CompletableFuture.completedFuture(latestTag));
		checker.start();
		checker.check();
		server.getScheduler().performOneTick();
		return checker;
	}

	private static List<String> drain(PlayerMock player) {
		List<String> messages = new ArrayList<>();
		Component message;
		while ((message = player.nextComponentMessage()) != null)
			messages.add(PlainTextComponentSerializer.plainText().serialize(message));
		return messages;
	}

}
