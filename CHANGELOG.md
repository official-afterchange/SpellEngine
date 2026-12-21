# Changelog

Every SpellEngine version, newest first. The format follows [Keep a Changelog](https://keepachangelog.com), and
versions follow [Semantic Versioning](https://semver.org) since `1.0.0` (see [Versions](README.md#versions)).
Full notes, with links to the wiki, are on each [release](https://github.com/official-afterchange/SpellEngine/releases).

## [Unreleased]

### Added
- `TempoSpell`: `attack-speed-multiplier` slows down or speeds up how fast the target's attacks recharge, like
  `speed-multiplier` for its movement (`1` by default: unchanged). Only players have an attack speed.
- `.targeted.LockOnSpell` locks the caster on a target, like the lock-on of action games: the valid target in sight
  nearest to where the caster looks, within `range` and `max-angle`. While the lock lasts, the camera of the caster
  turns smoothly towards the target (`camera-follow`, `camera-speed`, `camera-dead-zone`), by angles the client adds
  to its own rotation so it does not pull against the mouse, the target glows for the caster only (`glow`,
  `glow-color`), and the targeted spells of the caster aim at it when it is in their range and in sight. Cast again to
  lock the next target, or to let go when there is none. A target that goes beyond `max-distance` or stays out of sight
  for `lose-sight-time` is lost, and is locked again when it comes back in view (within `relock-angle` of where the
  caster looks) before `relock-time`. The lock ends when the target dies or leaves, when it stays lost for
  `relock-time`, or after `duration`. `spell-on-lock` and `spell-on-unlock` are cast on the target.
- `use-lock-on` on every spell: whether it aims at the target locked by its caster (`true` by default, `false` for
  beneficial spells).
- Modifier condition `lockedon`: the caster has locked a target, or, with a target, has locked that one.

### Changed
- For addons (breaking): what a load of SpellEngine makes (the options of `general.yml`, the spells, the spellbooks
  and the managers) is in a `SpellEngineServices`, from `SpellEngine.services()`, or `getServices()` and the
  `services` field in a spell. Each load makes a new one. The static getters of `SpellEngine` are removed:
  - `SpellEngine.getSettings()`, `getSpellbook(...)`, `getSpellbooks()`, `getSpellRegistry()`, `getManaHandler()`,
    `setManaHandler(...)`, `getVariableManager()`, `getStorageHandler()`, `setStorageHandler(...)`,
    `getStorageType()`, `createStorage(...)`, `getMagicConfig()`, `getUnknownOptions()`, `teachSpell(...)`, the
    managers (`getBuffManager()`, `getNoMagicZoneManager()`, `getConditionManager()`, `getPassiveManager()`...) and
    `getEffectManager()`, `setupEffectlib()`, `disposeEffectlib()`, `resetEffectlib()`: same names on
    `SpellEngine.services()`.
  - `SpellEngine.spells()`, `getSpellByInternalName(...)`, `getSpellByInGameName(...)`, `getSpellByName(...)` and
    `getSpellsOrdered()`: `getSpells()`, `getByInternalName(...)`, `getByInGameName(...)`, `getByName(...)` and
    `getSpellsOrdered()` of `SpellEngine.services().getSpellRegistry()`.
  - `SpellEngine.log(...)`, `error(...)`, `debug(...)`, `isDebug()`, `setDebug(...)`, `getDebugLevel()` and
    `setDebugLevel(...)`: `me.afterchange.spellengine.runtime.MagicLog`.
  - `SpellEngine.registerEvents(...)`: `MagicEvents.register(...)` (`me.afterchange.spellengine.runtime`).
  - `SpellEngine.getProfiler()`, `profilingReport()` and `getCommandManager()` are instance methods, from
    `SpellEngine.getInstance()`. `addProfile(...)`, `hasProfilingEnabled()`, `getProfilingTotalTime()` and
    `getProfilingRuns()` are removed: use the `Profiler`.
  - The public field `SpellEngine.plugin` is private: use `SpellEngine.getInstance()`.
- For addons (breaking): `new Spellbook(player)` becomes `new Spellbook(services, player)`, and the constructors of
  `CastListener`, `MagicPlayerListener`, `MagicSpellListener`, `MagicChatListener`, `LeftClickListener`,
  `RightClickListener`, `ConsumeListener` and `VariableListener` take the `SpellEngineServices` of their load.
- For addons (breaking): what a load kept in static fields is in its `SpellEngineServices`, and goes with its unload:
  - The magic items: `SpellEngine.services().getMagicItems()` (`MagicItems.getMagicItems()` still gives them).
  - The recipes: `CustomRecipes` is no longer static, use `SpellEngine.services().getCustomRecipes()`.
  - `ModifierSet.modifierListener`: `SpellEngine.services().getModifierListener()`. `ModifierSet.initializeModifierListeners()`
    and `ModifierSet.unload()` are removed.
  - `SpellAnimation.getAnimations()`: `SpellEngine.services().getAnimations()`.
- For addons: `Condition`, `SpellEffect`, `PassiveListener`, `Variable` and `Subspell` have a `services` field, the
  services of the load they were made in, like spells.
- For addons (breaking): `me.afterchange.spellengine.handlers.DebugHandler` is removed, its methods are in `MagicLog`:
  `debugException(...)` for the exceptions shown with `debug-exceptions` (`debugGeneral`, `debugIllegalArgumentException`,
  `debugIOException`...), `debugNumberFormat(...)`, `debugNull(...)` and `badEnumValue(...)` (`debugBadEnumValue`).
  `isNullCheckEnabled()` and `isSpellPreImpactEventCheckEnabled()` are `MagicLog.isDebug()`.

### Fixed
- One spell failing to initialize (such as a `.RandomSpell` without `spells`) no longer stops the whole load: the
  spells after it, the variables, spell effects, conditions and passive triggers were not loaded, and SpellEngine
  stayed unloaded. The spell is reported with its error, and the others load. A spell failing to turn off no longer
  stops the unload either.
- `.RandomSpell` reports a missing `spells` list and an option without a weight instead of failing.
- `.ExternalCommandSpell`: `command-to-block` blocks its commands. It compared each command with the whole list, so it
  never blocked any. A command is matched by its name (blocking `home` blocks `/home` and `/home base`, not `/homes`),
  with or without its `/` and in any case.
- `.ExternalCommandSpell`: an error in its commands (such as an invalid `DELAY`) no longer leaves the chat of the player
  blocked with `block-chat-output: true`.
- `.targeted.DisarmSpell` with `dont-drop: true` no longer destroys the item it takes when SpellEngine reloads or stops,
  or when the target leaves, before the end of `disarm-duration`: the item is given back at once.
- The `light` spell effect no longer leaves a light block on players' screens when SpellEngine reloads while it shows.
- `.instant.MarkSpell` and `.command.SpellbookSpell` no longer lose every saved mark or spellbook when one is in a world
  that is not loaded (deleted, renamed or loaded later): saving failed after the file was emptied. Such an entry is now
  kept as it is until its world is back, and the files are written to a temporary file first, so an error never
  empties them.
- `.command.KeybindSpell` keeps keybinds by player unique id instead of name, so they follow a player who changes name
  and do not go to another one taking it. The files named after a player are moved the first time.

## [2.0.0] - 2026-12-15

### Changed
- For addons (breaking): the options of `general.yml` moved from static methods of `SpellEngine` to
  `me.afterchange.spellengine.config.GeneralSettings`. Replace `SpellEngine.getGlobalRadius()` with
  `SpellEngine.getSettings().getGlobalRadius()`, and so on for each option. `SpellEngine.profilingEnabled()`, a
  duplicate of `hasProfilingEnabled()`, is removed.
- WorldGuard support is all in the SpellEngineWorldGuard addon (breaking): the `inregion`,
  `worldguardmembership`, `worldguardbooleanflag` and `worldguardstateflag` conditions and the `worldguard`
  no-magic zone type now need `SpellEngineWorldGuard-<version>.jar`. Without it, their error says which addon to install.
- For addons (breaking): the loaded spells are in a `SpellRegistry`, from `SpellEngine.getSpellRegistry()`.
  `SpellEngine.getSpells()` is removed (use `SpellEngine.spells()`), as are `getSpellsByTag()`, `getSpellNames()`,
  `getIncantations()`, `getClassLoaders()` and `createSpellClassLoader(...)`, now on the registry.
- For addons (breaking): tasks and errors moved out of `SpellEngine` into `me.afterchange.spellengine.runtime`.
  `SpellEngine.scheduleDelayedTask`, `scheduleRepeatingTask` and `cancelTask` become `MagicScheduler.runLater`,
  `runRepeating` and `cancel`, and `SpellEngine.handleException` becomes `ErrorReporter.report`.
- For addons (breaking): the cooldown state of a spell is in `SpellCooldowns` (the `cooldowns` field of `Spell`). The
  protected fields `nextCast`, `sharedCooldowns`, `charges`, `serverCooldown`, `chargeStates`, `nextCastServer` and
  `rechargeSound` of `Spell` are removed, and `Spell.SharedCooldown` becomes `SpellCooldowns.SharedCooldown`. The
  public methods (`onCooldown`, `getCooldown`, `setCooldown`, `getCharges`, `getCooldowns`) do not change.
- For addons (breaking): the classes of `me.afterchange.spellengine.util` are grouped by topic. Update the imports:
  - `me.afterchange.spellengine`: `SpellData`, `SpellFilter`, `SpellReagents`, `CastResult`, `ModifierResult`.
  - `util.item`: `CastItem`, `ItemUtil`, `InventoryUtil`.
  - `util.entity`: `MobUtil`, `EntityData`, `AttributeUtil`, `TargetInfo`, `ValidTargetChecker`, `ValidTargetList`,
    `TargetBooleanState`, `DelayableEntity`, `DisplayAnimation`.
  - `util.world`: `LocationUtil`, `BlockUtils`, `BoundingBox`, `Angle`, `Rotation`, `TemporaryBlockSet`, `BlockPlatform`.
  - `util.text`: `MessageUtil`, `TxtUtil`, `ColorUtil`, `RegexUtil`.
  - `util.config`: `MagicConfig`, `ConfigReaderUtil`, `Name`, `DependsOn`, `OverridePriority`, `DeprecationNotice`.
  - `runtime`: `Profiler`, `UpdateChecker`. `variables`: `VariableMod`.

- For addons (breaking): the methods of `Util` moved to the class of their topic; `Util` keeps `enumValueSafe` and
  `checkPluginsEnabled`.
  - `util.text.ComponentUtil` (new): MiniMessage, legacy and plain text (`getMiniMessage`, `getItemMiniMessage`,
    `getMessageText`, `getPlainString`, `getStringFromComponent`, `getStrictString`, `getLegacyColor`, `colorize`...).
  - `TxtUtil`: `arrayJoin`, `splitParams`. `ColorUtil`: `getColorsFromString`.
  - `ItemUtil`: `getMaterial`, `getMaterialList`. `InventoryUtil`: `removeFromInventory`, `addToInventory`.
  - `util.entity.PotionUtil` (new): `buildPotionEffect`, `buildSuspiciousStewPotionEffect`, `getPotionEffects`.
  - `util.entity.PlayerUtil` (new): `getUniqueId`, `forgetUniqueId`, `matchSinglePlayer`, `forEachPlayerOnline`,
    `addExperience`, `setSkin`.
  - `MobUtil`: `getMaxHealth`, `setMaxHealth`, `playHurtEffect`, `forEachPassenger`, `getNearestEntity`.
  - `LocationUtil`: `rotateVector`, `applyRelativeOffset`, `applyAbsoluteOffset`, `applyOffsets`, `getDirection`,
    `getYawOfVector`, `faceTarget`, `getVectorToTarget`, `makeFinite`.
  - `BlockUtils`: `hasCollisionsIn`, `getCollidingBoxes`.

  Spell classes of addons need the new `MagicConfig` import in their `(MagicConfig, String)` constructor.

### Fixed
- The `inventoryclick` and `potioneffect` triggers no longer throw an error when their value is only spaces.
- Tasks that some spells, effects and storage ran directly through Bukkit now also go through `MagicScheduler`: their
  errors are saved in the errors folder, like those of the other tasks.

### Removed
- `.instant.WallSpell` (deprecated in 1.1.0): use `.targeted.WallSpell`, same options. The error names the replacement.
- `mark-entities` of `.instant.MarkSpell` and `recall-target` of `.instant.RecallSpell` (deprecated in 1.1.0): use
  `.targeted.MarkSpell` and `.targeted.RecallSpell`. A spell that still sets them gets an error saying so.

### Added
- For addons: `NoMagicZonesLoadingEvent`, fired on each load before zones.yml is read, to add zone types.

## [1.1.0] - 2026-12-15

### Added
- `tag-modifiers` section: modifiers written once for a spell tag (`modifiers`, `target-modifiers`,
  `location-modifiers`) and added to every spell that has the tag, after its own modifiers. A tag no spell has is
  reported as an unused option.
- `.targeted.MarkSpell`: marks the entity the caster looks at (the mark follows it). It is a mark spell for
  `RecallSpell`, `CastAtMarkSpell`, `RemoveMarksSpell` and the `hasmark` condition.
- `.targeted.RecallSpell`: brings the entity the caster looks at to the caster's mark.

### Changed
- `WallSpell` is a targeted spell: `.targeted.WallSpell`.
- `CreatureTargetSpell` extends `TargetedSpell`, like the other spells of its package (no configuration change).

### Deprecated
- `mark-entities` of `.instant.MarkSpell` and `recall-target` of `.instant.RecallSpell`: an instant spell does not
  aim. Use `.targeted.MarkSpell` and `.targeted.RecallSpell`. They still work, with a deprecation warning, until 2.0.0.
- `.instant.WallSpell`: use `.targeted.WallSpell`. It still works, with a deprecation warning, until 2.0.0.

### Fixed
- Magic items: `block-data` was also read as a `durability`, which failed on every item that set it.

## [1.0.0] - 2026-12-15

First stable version: the end of the `1.0-Beta` series. It has everything from `1.0-Beta-9.1`.

### Changed
- Versions follow Semantic Versioning: `1.0.1` for fixes, `1.1.0` for new features, `2.0.0` for changes that break
  configurations. Test builds are pre-releases (`1.1.0-rc.1`), pull request builds carry their commit (`1.0.0+abc1234`).
- The update checker reads semantic versions only. It used to read `1.0-Beta-9.1` as beta 91, so a later beta looked
  older.
- The CI tests pull requests only, and releases build their jars without running the tests again.

## [1.0-Beta-9.1] - 2026-12-15

### Added
- `TempoSpell`: slows a target down or speeds it up for a while (movement speed, and jumps that keep their height in
  slow or fast motion).
- `light` spell effect: a fake light block shown to nearby players, never placed in the world. On a projectile's
  `special` position, it lights up its path.
- `LightwalkSpell`: `visible-to: everyone` with `view-distance`, `follow: look` with `max-distance`, `update-interval`.

### Fixed
- With `frames`, an `item` or `block` holding `%frame%` no longer logs `Invalid item model key`.

## [1.0-Beta-9] - 2026-12-14

Everything from `1.0-Beta-8.1` to `1.0-Beta-8.5` as a stable release, plus:

### Added
- `bodyhit` passive trigger: which body part was hit (`head`, `torso`, arms, legs) and from which side, for melee,
  projectiles and spells.

## [1.0-Beta-8.5] - 2026-12-14

### Added
- Display animations on display entities: `spin`, `animate-to` and `frames` (flipbooks), with a `pivot`.
- Template `presets`: named sets of parameters a spell picks with `preset`.

## [1.0-Beta-8.4] - 2026-12-14

### Added
- Spell templates: a group of spells written once in a `templates` section with `${parameter}` holes, used with
  `template` and `params`.

## [1.0-Beta-8.3] - 2026-12-14

### Fixed
- `SpellBarSpell`: the real hotbar items no longer flash on an open spell bar.

## [1.0-Beta-8.2] - 2026-12-14

### Added
- `SpellBarSpell`: other plugins can change the spell icons of an open bar (`SpellBarIconEvent`).

## [1.0-Beta-8.1] - 2026-12-14

### Added
- `SpellBarSpell`: other plugins can decide who opens a spell bar (`SpellBarToggleEvent`, `toggle`, `open`, `close`,
  `isOpenFor`), `show-held-item`, `menu-toggle-item`.

## [1.0-Beta-8] - 2026-12-12

### Added
- `SpellBarSpell`: a hotbar of spells, assigned in a menu and cast like items.
- `StealItemSpell`: steals the item a player or mob holds.
- `TeleportSpell`: `target-location`. `TotemSpell`: `independent`. `VelocitySpell`: `blocked-directions`,
  `keep-speed`. `MarkSpell`: `mark-entities`. `RecallSpell`: `recall-target`.

### Changed
- `ReflectSpell` reflects every kind of spell, including spells aimed at a location next to the entity.

### Fixed
- `ReflectSpell` no longer floods the console with "Spell preimpact event had a null target", and no longer reflects
  spells an entity casts on itself.

## [1.0-Beta-7] - 2026-12-11

### Added
- Paper 26.2 support, with the same jar as 26.3.

### Fixed
- Spell files are read in name order, so the same spell defined twice always resolves the same way.

## [1.0-Beta-6] - 2026-12-10

### Added
- Update checker: tells operators when a newer release is out.
- Anonymous usage statistics with bStats (can be turned off).

### Changed
- `HelpSpell` only describes the spells the player knows, never helper spells.

### Fixed
- `MarkSpell` with `permanent-marks` lost the marks of offline players; partial player names could pick the wrong
  player; `%playerpapi%` with an unknown name froze the server; `RandomSpell`, `RepairSpell`, `CastAtMarkSpell`,
  `SwitchSpell`, `DestroySpell`, `DiscoverRecipeSpell`, `PathfindToSpell`, `OffhandCooldownSpell` and the Teams addon
  commands.

## [1.0-Beta-5] - 2026-12-10

### Added
- `mount-entity` on `entity` effects: display entities ride the entity, with mount animations.
- `beam` and `floatingtext` spell effects.
- `WaterwalkSpell` walks on a solid surface. `MinionSpell` teleports to its owner when too far.
- Storage `type: none` and `remove-ungranted-spells`. EffectLib update.

### Changed
- `ConversationSpell` no longer uses Bukkit's Conversation API; `prompt-text` supports MiniMessage and variables.

### Fixed
- Teams addon with `target-self`, `ConversationSpell`, `ExternalCommandSpell` `str-blocked-output`, `RitualSpell`,
  partial display entity `transformation`, `SilenceSpell` `spell-on-denied-chat` thread.

## [1.0-Beta-4] - 2026-12-06

### Changed
- With `ops-have-all-spells`, ops' spells are lent, not saved to their spellbook.
- `/c forget <player> *` keeps `always-granted` spells.

### Fixed
- `block-chat-output` and `store-chat-output` with `/c`; `/se profile report` before any profiling.

## [1.0-Beta-3] - 2026-12-06

### Added
- Spellbook storage in SQLite or MySQL, and `/se storage migrate`.
- Unknown option warnings after loading, with the closest valid option.
- `/se profile start|stop|report`.
- Addon API on JitPack.

### Removed
- Paper 26.1.2 and 26.2 support (26.3 only).
- `temporary-op` in `ExternalCommandSpell`; target selectors in its player arguments unless `allow-target-selectors`.
- Vault and GriefPrevention support; ProtocolLib, PacketEvents and LibsDisguises dependencies.

## [1.0-Beta-2] - 2026-12-03

### Changed
- Java package `me.afterchange.spellengine`, API classes and events renamed `SpellEngine*`, `spellengine:` namespaces,
  `spellengineloaded` passive trigger. Builds and releases are automated.

### Added
- New options for the `ender`, `spawn`, `explosion` and `lightning` effects, `ItemSerializeSpell`, `AdminTeachSpell`
  messages, `TomeSpell` `tome-items`.

### Removed
- NoCheatPlus support and the anticheat exemption system.

## [1.0-Beta-1] - 2026-12-03

First release of SpellEngine, an independent fork of MagicSpells: `SpellEngine` name and data folder, `/se`
commands, `spellengine.` permissions.

### Removed
- MagicXP, `ConjureFireworkSpell`, the Factions, Shop, Memory and Towny addons, deprecated options and Java API.

[2.0.0]: https://github.com/official-afterchange/SpellEngine/releases/tag/2.0.0
[1.1.0]: https://github.com/official-afterchange/SpellEngine/releases/tag/1.1.0
[1.0.0]: https://github.com/official-afterchange/SpellEngine/releases/tag/1.0.0
[1.0-Beta-9.1]: https://github.com/official-afterchange/SpellEngine/releases/tag/1.0-Beta-9.1
[1.0-Beta-9]: https://github.com/official-afterchange/SpellEngine/releases/tag/1.0-Beta-9
[1.0-Beta-8.5]: https://github.com/official-afterchange/SpellEngine/releases/tag/1.0-Beta-8.5
[1.0-Beta-8.4]: https://github.com/official-afterchange/SpellEngine/releases/tag/1.0-Beta-8.4
[1.0-Beta-8.3]: https://github.com/official-afterchange/SpellEngine/releases/tag/1.0-Beta-8.3
[1.0-Beta-8.2]: https://github.com/official-afterchange/SpellEngine/releases/tag/1.0-Beta-8.2
[1.0-Beta-8.1]: https://github.com/official-afterchange/SpellEngine/releases/tag/1.0-Beta-8.1
[1.0-Beta-8]: https://github.com/official-afterchange/SpellEngine/releases/tag/1.0-Beta-8
[1.0-Beta-7]: https://github.com/official-afterchange/SpellEngine/releases/tag/1.0-Beta-7
[1.0-Beta-6]: https://github.com/official-afterchange/SpellEngine/releases/tag/1.0-Beta-6
[1.0-Beta-5]: https://github.com/official-afterchange/SpellEngine/releases/tag/1.0-Beta-5
[1.0-Beta-4]: https://github.com/official-afterchange/SpellEngine/releases/tag/1.0-Beta-4
[1.0-Beta-3]: https://github.com/official-afterchange/SpellEngine/releases/tag/1.0-Beta-3
[1.0-Beta-2]: https://github.com/official-afterchange/SpellEngine/releases/tag/1.0-Beta-2
[1.0-Beta-1]: https://github.com/official-afterchange/SpellEngine/releases/tag/1.0-Beta-1
