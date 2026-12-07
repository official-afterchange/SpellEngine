# Code audit — 2026-12-07

Audit of the plugin code at commit `f27919de`.

## Method

The codebase (about 920 files, 100k lines) was not read line by line. It was searched for common bug patterns:
maps keyed by `Player`, removal while iterating, async code touching the Bukkit API, SQL, empty `catch` blocks,
NaN vectors, and player lookups by name. The risky areas were then read in full: storage, the `Spellbook`
lifecycle, listeners, `DelayedSpellCast`, `RitualSpell`, `MinionSpell`, `ThrowBlockSpell`, the recent effects
and the plugin unload.

Build and tests at that commit: `./gradlew build` passes, 661 tests, 0 failures. No test covers `RitualSpell`.

## Bugs — `RitualSpell`

**Status:** items 1–3 fixed in #101, with tests in `RitualSpellTest`. Item 4 is unchanged.

File: `core/src/main/java/me/afterchange/spellengine/spells/instant/RitualSpell.java`

1. **`ConcurrentModificationException`** (`onPlayerQuit` / `onPlayerDeath`, lines 128–141).
   Both iterate `activeRituals.values()` and call `ritual.stop()`, which removes the ritual from that map
   (line 272). A participant quitting or dying throws.
   Fix: iterate a copy (`new ArrayList<>(activeRituals.values())`).
2. **An interrupted ritual can still succeed** (`ActiveRitual.run()`).
   When the caster moves, the loop breaks and `stop(strRitualInterrupted)` runs, but there is no `return`.
   If this is the last tick (`duration >= ritualDuration`), the success branch still runs and casts
   `spellToCast`; messages are also sent twice.
   Fix: `return` after handling the interruption.
3. **`set-cooldown-for-all` has no effect.**
   On success, `stop()` clears `channelers` before the `for (Player p : channelers.keySet())` loop that sets
   the cooldowns, so the other participants never get one.
   Fix: copy the channelers before `stop()`, or set the cooldowns first.
4. **Design to check.** A participant who is not the caster quitting or dying stops the whole ritual, while
   `run()` already handles a participant leaving gracefully (removes them and continues).

## Moderate

- **`Spellbook.spells.add`** (`Spellbook.java`, line 35) — **fixed**, tested by `SpellbookEffectTrackerTest`: `initializePlayerEffectTracker` runs even when the
  spell is already present (`ret == false`). This replaces the list of running effect cancelers, so those
  effects can no longer be cancelled. `addSpell` (line 259) does not check for duplicates.
  Fix: only initialize the tracker when `ret` is true.
- **Player lookup from the console** — **fixed**, tested by `ConsoleTargetTest`. Correction: the lines first
  listed here (`TeachSpell:168`, `ForgetSpell:203`, `ScrollSpell:258`) only drive tab completion and are
  harmless; casts by players already require a single matching player (`Bukkit.matchPlayer`). The real issues
  were in `castFromConsole`: `ForgetSpell` used `Bukkit.getPlayer`, which picks one of several players matching
  a partial name, and `ScrollSpell` took the first of several matches and threw
  `ArrayIndexOutOfBoundsException` when given only a player name. `TeachSpell`, `ForgetSpell` and `ScrollSpell`
  now use `Util.matchSinglePlayer`: the player with the exact name, otherwise the only one whose name starts with it.
- **`ExperienceBarManager`** — **fixed**, tested by `ExperienceBarManagerTest`: its map is keyed by `Player` and never cleared on quit — a small leak when a lock
  is not released. Fix: key by `UUID` and clear on quit.

## Edge cases (low priority)

- **`Spellbook.destroy()`** — **fixed**, tested in `SpellbookStorageTest`: if the player quit before loading
  finished with `saveWhenLoaded = true`, spells added in the meantime were lost. This happens when the
  spellbook is not preloaded (after a reload, or with spellbooks separated per world). They are now added to
  the stored spells (`StorageHandler.saveAddedBeforeLoad`).
- **Spellbooks separated per world** — **fixed**, tested by `PerWorldSpellbookTest`. The real cause: the
  spellbook switched world at `MONITOR` priority, so a spell taught and saved by another plugin's listener
  before then was saved under the new world with the old world's spells. It now switches at `LOWEST`.
- **`DatabaseStorage.write`** — **fixed**, tested by `DatabaseWriteTest`: if `rollback()` threw, its exception
  hid the original one; it is now added as a suppressed exception. Not an issue: MySQL comparing names
  case-insensitively, since spell internal names are stored in lower case.
- **`DelayedSpellCast.inBounds`** — **fixed**, tested by `CastTimeTest`: it compared coordinates only, not the
  world.
- **`PulserSpell.stop`** — **fixed**, not covered by a test (MockBukkit loads chunks at once): on unload, the
  blocks are now removed at once instead of after an async chunk load.
- **Design: late callbacks after an unload** — **fixed**, tested by `LateCallbackTest` and `SilenceSpellTest`.
  `SpellEngine.clearLoadedState()` sets every singleton to `null`. Listeners and scheduled tasks are already
  unregistered or cancelled on unload, so only callbacks outside the scheduler could reach that state:
  - `SpellEngine.whileLoaded(...)` now guards them: the callback does nothing if SpellEngine was unloaded or
    reloaded since. Used for the async chunk loads of `PulserSpell` and `TotemSpell`, and for the report of
    `ItemSerializeSpell`, whose async task called `SpellEngine.scheduleDelayedTask` after an unload. On
    unload, totems are now removed at once, as pulsers already were.
  - The login thread: `MagicPlayerListener.onPreLogin` no longer catches `NullPointerException`.
    `getStorageHandler()` and `getVariableManager()` return `null` while unloaded, and preloading into a closed
    storage is ignored instead of logged as an error.
  - Found on the way: `SilenceSpell` cast `spell-on-denied-chat` and sent its message on the chat thread.
    Both now run on the main thread.

  Not covered by a test: the `PulserSpell` and `TotemSpell` changes (MockBukkit does not implement
  `Block.canPlace` and `Block.isPassable`, which they use to place their block or totem).

## Checked, nothing to report

SQL injection (table prefix is validated, statements are prepared), the storage thread and its shutdown,
real-time `BuffSpell` durations, async `ItemSerializeSpell`, `ThrowBlockSpell`, `FlightPathSpell`,
`LevitateSpell`, `MinionSpell` (`targets` is a `ConcurrentHashMap`, so removing while iterating is safe),
and the cleanup of `BeamEffect` / `FloatingTextEffect`.

## Suggested order

1. ~~The three `RitualSpell` bugs, with tests reproducing each one.~~ Done (#101).
2. ~~The `Spellbook.spells.add` guard.~~ Done.
3. ~~Player lookup in the command spells, and `ExperienceBarManager` keyed by `UUID`.~~ Done.
4. ~~The edge cases above.~~ Done.
