package me.afterchange.spellengine.runtime;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.Test;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.runtime.UpdateChecker;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The update checker: which versions count as newer, and who is told about one.
 */
class UpdateCheckerTest extends SpellEngineTestBase {

	@Test
	void semanticVersionsAreComparedByNumberThenPreRelease() {
		assertTrue(UpdateChecker.compareVersions("1.0.1", "1.0.0") > 0);
		assertTrue(UpdateChecker.compareVersions("1.1.0", "1.0.9") > 0);
		assertTrue(UpdateChecker.compareVersions("1.10.0", "1.9.0") > 0, "numbers, not text");
		assertTrue(UpdateChecker.compareVersions("2.0.0", "1.12.3") > 0);
		assertTrue(UpdateChecker.compareVersions("1.0.0", "1.0.1") < 0);
		assertEquals(0, UpdateChecker.compareVersions("1.2.3", "1.2.3"));
	}

	@Test
	void aReleaseComesAfterItsPreReleases() {
		assertTrue(UpdateChecker.compareVersions("1.1.0", "1.1.0-rc.2") > 0);
		assertTrue(UpdateChecker.compareVersions("1.1.0-rc.2", "1.1.0-rc.1") > 0);
		assertTrue(UpdateChecker.compareVersions("1.1.0-rc.10", "1.1.0-rc.9") > 0, "numbers, not text");
		assertTrue(UpdateChecker.compareVersions("1.1.0-rc.1", "1.1.0-beta.3") > 0);
		assertTrue(UpdateChecker.compareVersions("1.1.0-beta", "1.1.0-alpha.5") > 0);
		assertTrue(UpdateChecker.compareVersions("1.1.0-rc.1.1", "1.1.0-rc.1") > 0, "more identifiers come after");
		assertTrue(UpdateChecker.compareVersions("1.1.0-rc.1", "1.0.0") > 0);
	}

	@Test
	void buildMetadataPrefixAndCaseAreIgnored() {
		assertEquals(0, UpdateChecker.compareVersions("1.0.0+abc1234", "1.0.0"));
		assertEquals(0, UpdateChecker.compareVersions("v1.0.0", "1.0.0"));
		assertEquals(0, UpdateChecker.compareVersions("1.1.0-RC.1", "1.1.0-rc.1"));
	}

	@Test
	void anUnreadableVersionIsNeverNewer() {
		assertEquals(0, UpdateChecker.compareVersions("nightly", "1.0.0"));
		assertEquals(0, UpdateChecker.compareVersions("1.0-Beta-9", "1.0.0"), "versions from before 1.0.0 are not read");
		assertEquals(0, UpdateChecker.compareVersions("1.0", "1.0.0"));
		assertEquals(0, UpdateChecker.compareVersions("01.0.0", "1.0.0"), "no leading zeros");
	}

	@Test
	void aNewerReleaseIsShownToPlayersWithThePermission() {
		PlayerMock admin = addCaster();
		PlayerMock player = server.addPlayer();
		drain(admin);
		drain(player);

		UpdateChecker checker = started("v99.0.0");
		assertEquals("99.0.0", checker.getNewerVersion());
		assertTrue(drain(admin).stream().anyMatch(message -> message.contains("99.0.0")), "an op has every permission");
		assertTrue(drain(player).isEmpty());

		PlayerMock joining = server.addPlayer();
		joining.setOp(true);
		joining.disconnect();
		joining.reconnect();
		assertTrue(drain(joining).stream().anyMatch(message -> message.contains("99.0.0")), "told when joining");
	}

	@Test
	void theSameOrAnOlderReleaseIsNotShown() {
		PlayerMock admin = addCaster();
		drain(admin);

		assertNull(started("1.5.0").getNewerVersion());
		assertNull(started("1.4.2").getNewerVersion());
		assertTrue(drain(admin).isEmpty());
	}

	@Test
	void aFailedCheckShowsNothing() {
		UpdateChecker checker = new UpdateChecker("1.5.0", () -> CompletableFuture.failedFuture(new RuntimeException("offline")));
		checker.check();
		server.getScheduler().performOneTick();

		assertNull(checker.getNewerVersion());
	}

	/**
	 * A checker for version 1.5.0 whose check found this release.
	 */
	private UpdateChecker started(String latestTag) {
		UpdateChecker checker = new UpdateChecker("1.5.0", () -> CompletableFuture.completedFuture(latestTag));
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
