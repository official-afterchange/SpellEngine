package me.afterchange.spellengine.runtime;

import java.io.File;

import org.junit.jupiter.api.Test;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.runtime.Profiler;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Profiling reports.
 */
class ProfilerTest extends SpellEngineTestBase {

	@Test
	void noFileIsWrittenWhenNothingWasMeasured() {
		SpellEngine.getInstance().getProfiler().stop();

		Profiler.Report report = SpellEngine.getInstance().profilingReport();

		assertNotNull(report);
		assertTrue(report.entries().isEmpty());
		assertEquals(0, report.durationMillis());
		File[] reports = plugin.getDataFolder().listFiles((dir, name) -> name.startsWith("profiling_report_"));
		assertTrue(reports == null || reports.length == 0);
	}

	@Test
	void durationStopsWhenProfilingStops() throws InterruptedException {
		Profiler profiler = new Profiler();
		profiler.start();
		profiler.add("test", 1_000_000);
		profiler.stop();

		Thread.sleep(100);

		Profiler.Report report = profiler.takeReport();
		assertEquals(1, report.entries().size());
		assertTrue(report.durationMillis() < 100, "measured " + report.durationMillis() + "ms after stopping");
	}

}
