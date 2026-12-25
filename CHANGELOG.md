# Changelog

Every SpellEngine version, newest first. The format follows [Keep a Changelog](https://keepachangelog.com), and
versions follow [Semantic Versioning](https://semver.org) since `1.0.0` (see [Versions](README.md#versions)).
Full notes, with links to the [documentation](https://official-afterchange.github.io/SpellEngine/), are on each
[release](https://github.com/official-afterchange/SpellEngine/releases).

## [Unreleased]

### Added
- Placeholders for [PlaceholderAPI](https://placeholderapi.com/), usable in scoreboards, tab lists, menus...: the mana, the
  selected spell, the cooldowns, the charges, the known spells, the buffs and the variables of a player. See
  [Placeholders](https://official-afterchange.github.io/SpellEngine/placeholders/).
- `/se validate` checks the configuration files without reloading: it lists the broken files, the spells that would not
  load, the unknown spells, modifiers, triggers and options, and the deprecated features. The spells in use keep running.
  It also works after a failed load.

### Fixed
- `ParticleProjectileSpell`: a projectile flying exactly on the limit between two blocks, such as one shot perfectly level
  from a full block with the default `start-y-offset`, went through walls.
- `meta_current_health` and `meta_max_health` were `0` in the expressions when the caster or the target was a mob: they now
  give its health, so `damage: "(%targetvar:meta_max_health% - %targetvar:meta_current_health%) / 2"` works on mobs too.
- `SilenceSpell`: without a spell filter, the target could still cast every spell. It can now cast none.
- `CarpetSpell` (targeted) and `BombSpell`: a reload or a server stop removed the block a player had placed where a carpet
  or a bomb had been broken, a chest for example.
- The blocks a spell places for a while (`WallSpell`, `EntombSpell`, `CarpetSpell` (targeted), `BombSpell`, and
  `MaterializeSpell` with a `reset-delay`) could be kept: pistons no longer move them, and broken, blown up, washed away or
  without support, they drop nothing. Only a wall with `prevent-drops: false` still drops.
- `EntombSpell` with `allow-breaking: false` and `WallSpell` with `prevent-breaking: true`: explosions no longer break them.
- `CarpetSpell` (targeted): with a `duration`, a carpet replaced by a player could leave the other ones in place.
- `MinionSpell`: a minion stayed in the world for good if the server stopped while its owner was offline.
- `LevitateSpell`: after leaving the server while levitating a target, the first cast did nothing.
- `ConjureSpell`: an expired item still worked to hit entities, and an expired armor to protect.

## [4.2.0] - 2026-12-24

### Added
- Paper 26.4 support, with the same jar as 26.2 and 26.3: the commands register on it. The Skript addon has to wait for a
  Skript version that starts on 26.4.

### Fixed
- WorldGuard addon: the server refused to load it since `2.0.0` (`Invalid plugin.yml`).

## [4.1.0] - 2026-12-23

### Changed
- The documentation moved from the GitHub wiki to https://official-afterchange.github.io/SpellEngine/, built from `docs/` with Starlight:
  it has a search, and each change of the code comes with its documentation in the same pull request.

### Added
- `SpellEngineSkript`, a new addon: spells in [Skript](https://github.com/SkriptLang/Skript) (`2.17.2` or newer). Twelve
  events (cast, target, damage, learn, buff, mana...), effects to cast (also at a target), teach and forget spells, and the
  cooldowns, the buffs, the mana, the variables and the magic items. See [Skript Addon](https://official-afterchange.github.io/SpellEngine/skript-addon/).
- `check-plugins` (`true` by default) in the spells that placed blocks without asking the protection plugins:
  `VinesSpell`, `TreeSpell`, `StructureSpell`, `TransmuteSpell`, `PulserSpell`, `EntombSpell`, `BombSpell`,
  `CarpetSpell` (targeted), `FarmSpell`, `NovaSpell` (with `fake-blocks: false`), `WalkwaySpell`, `LilywalkSpell`,
  `LifewalkSpell` and `FrostwalkSpell`, and in the `nova` effect (with `fake-blocks: false`). **Players can no
  longer use them to build in protected areas**: refused blocks are left out, and a tree or a structure is refused as a
  whole. `check-plugins: false` gives the old behaviour back.
- For addons: `Spell.clearCooldowns()` ends the cooldowns of every caster, the charges used and the `server-cooldown`.
  `Spell.setCooldown(...)` only starts the `server-cooldown` when it also activates the shared cooldowns, as a cast does.
- For addons: `SpellEngineBlockPlaceCheckEvent`, a block place event called by these spells to ask before they place a block.

### Fixed
- `MagicBondSpell`: two entities bonded to each other no longer make each other cast forever. Each entity casts at most
  once for a cast.
- `OffhandCooldownSpell`: the display no longer replaces the item in the off hand of the player, and can no longer be
  taken, which gave free items. It is removed on death, logout and reload.
- `SpellBarSpell`: the spells cast from the bar that ask the protection plugins (`WallSpell`, `BuildSpell`,
  `DestroySpell`...) are no longer refused by the bar itself.
- Buffs: `cancel-on-give-damage` works together with `cancel-on-take-damage`, and with projectiles.
- `PlayerMenuSpell` with a `radius` and `RecallSpell` with a `max-range` no longer throw when a player or the mark is in
  another world: it is out of range.
- `server-cooldown`: `/se resetcd <player>`, `ModifyCooldownSpell` and `shared-cooldowns` no longer start it for everyone.
  `/se resetcd *` ends it, and gives the charges back.
- `HasteSpell` no longer removes the speed the player has from a potion or a beacon.
- `DrainlifeSpell` gives nothing when nothing was taken from the target (cancelled damage, mob without hunger, empty food
  bar...).
- `BeamSpell`, `BlockBeamSpell` and `OrbitSpell` are no longer stopped by the air above the surface of a fluid.
- `SpellEngineLoadedEvent` and the `spellengineloaded` passive trigger can cast spells: SpellEngine still refused every
  cast at that moment.
- `BuffStartEvent` gives the caster of the buff: it gave none, or the one of the previous cast.

### Removed
- `DrainlifeSpell`: `ignore-armor` and `avoid-damage-modification`, which did nothing, are no longer read.

## [4.0.0] - 2026-12-22

### Changed
- `SteedSpell`, for addons (breaking): `getMounted()` maps each player to the UUID of their steed, instead of its
  entity id.
- For addons: `SpellEngine.load()` returns whether the load worked.
- `HomingMissileSpell`: the `special` effects play every `special-effect-interval` ticks (2 by default), instead of every
  tick plus every interval. `hit-ground` casts `spell-on-hit-ground` without `stop-on-hit-ground` too, once each time
  the missile gets in the ground.
- `FoodSpell`: `saturation` is added to the player's, like `food`; `max-saturation` (0 by default: no cap) caps it.
- `advancement` condition: an advancement without namespace is a Minecraft one (`story/mine_stone`), and an unknown one
  is an error.
- `OrbitSpell`: without `can-hit`, the orbit hits what `can-target` allows.
- `ParticleCloudSpell`: the cloud only applies to what `can-target` allows.
- `DisarmSpell`: `prevent-theft` makes the target the owner of the dropped item, which Minecraft keeps with the item:
  the protection now lasts through chunk unloads.
- `EmpowerSpell`, `ClaritySpell` and `SpellHasteSpell` only act on casts that go ahead: a cast on cooldown, without its
  reagents or cancelled no longer uses the buff.
- `general.yml`: `entity-names.snowman` is now `snow_golem`, the name of the entity type; `snowman` was never read.
- The jar relocates ANTLR and exp4j (embedded by EffectLib), which other plugins also embed, and no longer includes
  compile-time annotations nor an EffectLib script.
- `NOTICE.md` and `3rd_party_licenses/LICENSE-MIT` list the libraries the jar includes, with their copyright notices.
- Options renamed like those of the other spells. The old names still work, with a deprecation notice in the log
  at load:
  - `AreaScanSpell`: `fail-if-not-found` is `fail-if-no-targets`, as in `AreaEffectSpell`.
  - `DestroySpell` and `PortalSpell`: `vert-radius` and `horiz-radius` are `vertical-radius` and `horizontal-radius`.
    `DestroySpell`: `falling-block-max-height` is `falling-block-max-damage`, what it is.
  - `PotionEffectSpell`: `spell-power-affects-duration` and `spell-power-affects-strength` are `power-affects-duration`
    and `power-affects-strength`. `ReflectSpell`: `spell-power-affects-reflected-power` is
    `power-affects-reflected-power`.
  - `InvulnerabilitySpell`: `spell-damage-causes` is `spell-damage-types`, as in `ResistSpell`.
  - `TotemSpell` and `PulserSpell`: `cap-per-player` is `cap-per-entity`, as in `WallSpell`.
- Modifier collections (`collection` condition): the failure messages of their checks are only sent when the collection
  fails as a whole. A collection passing with `pass-condition: ANY` sent them although the spell went ahead.
- WorldGuard addon: `worldguardstateflag` and `worldguardbooleanflag` give the value WorldGuard gives at the location,
  with `__global__`, parent regions and regions of the same priority, instead of the flag of the top region only. They
  also find the flags that plugins enabled after the addon register.
- For addons: `Spell.renamedOption(option, oldOption)` reads a renamed option under its old name too.

### Fixed
- `ConjureBookSpell`: the arguments put in the book (`{{0}}`...) can no longer add MiniMessage tags, such as a click
  event that would run a command as the player reading the book.
- `PermissionSpell` and `ExternalCommandSpell`: a reload no longer leaves the temporary permissions to the player for
  good. `ExternalCommandSpell` gives its `temporary-permissions` for each command only, so the commands after a `DELAY`
  get them too.
- `FlightPathSpell`: casting it again during a flight no longer leaves the player able to fly after it, and a slow
  flight is no longer taken for a stuck one.
- `FlySpell`: a player offline during a reload no longer keeps the flying for good.
- `GillsSpell` and `WindwalkSpell`: a player is saved without the buff's head or flying, so the buff running out, or a
  reload, while the player is offline no longer loses their helmet or leaves them able to fly. A failed `GillsSpell`
  recast no longer loses the helmet either.
- `ConjureSpell` (and the other spells adding items to an inventory): an item that does not fit no longer adds part of
  itself before being given or dropped again whole.
- `ItemProjectileSpell`: a reload removes the thrown items, which stayed on the ground for anyone to pick up.
- `SteedSpell`: a reload, a death or a logout removes the steed, which stayed saddled in the world.
- `BlockBeamSpell`: the head item of a beam's armor stands can no longer be taken.
- `WallSpell`: with `check-plugins`, a refused wall no longer leaves a block in the protected area.
- `ImbueSpell`: an imbued item casts its spell like a normal cast, with its cooldown, permission, no-magic zones and
  modifiers; only the reagents are skipped, as the imbuing pays for every use.
- `NovaSpell` (`fake-blocks: false`): the blocks are put back as they were, instead of the nova's own, and a reload
  ends the novas. A nova whose radius does not grow now ends.
- `NovaEffect` (`fake-blocks: false`): a reload puts the blocks back.
- `EntombSpell` and `MaterializeSpell`: removing the blocks no longer removes a block a player placed there since.
- `DestroySpell`: no longer removes or throws unbreakable blocks (barrier, portal frame, command block...) or
  containers.
- `ReplaceSpell`: two replacements over the same block give the original block back, with its content (chest, sign...).
- `MaterializeSpell`: the shape is placed around the targeted block (the default `1x1` area put its block diagonally),
  an `area` wider than one row no longer fails without `patterns`, a pattern no longer changes the `block-type` of the
  next casts, and the shape no longer replaces the blocks already there.
- `LoopSpell` without `interval` no longer freezes the server when its target dies, nor with `only-count-on-success`
  and sub-spells that never succeed (each iteration gets 100 tries).
- A `spell-class` that is no spell, or that needs a missing plugin, only skips that spell: Paper no longer disables
  SpellEngine.
- An error in `zones.yml` (such as `point1: 1,2`) only skips that zone, with a message, instead of stopping the load
  and leaving every spell unusable.
- `/se reload` works after a failed load, so a fixed configuration can be loaded without restarting the server, and
  says when the load fails.
- `BuffSpell`: a `use-cost` without `use-cost-interval` no longer throws at each use; the log says that cost is never
  charged.
- Sub-spells: an unknown `mode` keeps the default mode, with a message, instead of throwing at each cast. A sub-spell
  cast in `partial` mode no longer throws with a `reagents` modifier.
- Modifiers: a condition without its own value (`age cast spell`, `targeting power 2`) is initialized, so `age` is no
  longer always false and `targeting` no longer throws. `durability` reads `helm`, and refuses an invalid entry.
  `namepattern` refuses an invalid regex, and a modifier collection using itself no longer loops forever. An empty
  variable modifier (`variable myvar;`) no longer fails the spell.
- `ConcurrentModificationException` in `LifewalkSpell`, `FlamewalkSpell` and `WindglideSpell` when the buff ends, in
  `ProjectileModifySpell` when its spell launches a projectile, and in `TagEntitySpell` with `operation: clear`.
- Errors at each cast in `SlimeSizeSpell`, `MultiSpell` (`cast-random-spell-instead` with a `DELAY`),
  `HoldRightSpell`, `GripSpell`, `TotemSpell`, `PathfindToSpell`, `CastAtMarkSpell`, `PortalSpell`,
  `SpellbookSpell`, `KeybindSpell`, `ConjureSpell` (no `items`), `DisarmSpell` (empty hand), `HomingProjectileSpell`
  (`spell-interval: 0`), `FrostwalkSpell` (`leave-frozen`), the `passengers` and `mounts` targets of spells cast without
  a caster, and the projectiles stopped by one of their own spells.
- An invalid cast item is skipped instead of making the cast-item checks throw.
- Mana: a `starting-mana` over `max-mana`, a listener setting too much mana, or an empty `symbol` no longer break the
  mana bar. `LifeLengthTracker` no longer throws between a death and the respawn.
- WorldGuard addon: the region conditions no longer throw in a world where WorldGuard regions are turned off.
- `FarmSpell` with `targeted: true` failed when it found a target; the crop age no longer carries over to the next crops.
- `ArmorSpell` with `replace: false` no longer refuses to cast on a player without armor.
- `ReachSpell`: `disallowed-place-blocks` applies to placing (it blocked breaking those blocks), a click places one
  block (the off hand and the vanilla placement no longer add more), each placement counts as a use, the target is
  aimed from the player of the buff, and breaking in creative removes the block.
- `defaults.yml`: the short class names (`".instant.LeapSpell"`) apply.
- Dialogs: a `text` input without `multiline-options` is no longer left out.
- Passive triggers: `potioneffect` filters its actions and causes, and works without argument; `inventoryopen` and
  `inventoryclose` work without argument; `equip` and `unequip` check every changed slot; `missarrow` is no longer
  triggered by an arrow that hit an entity; `teleport` reads the old cause names in lower case; `anvil`, `smith` and
  `grindstone` check the new result; `portalenter` and `portalleave` use the configured priority.
- Dance casting: sequences with `D` (double jump) work, and the dancer gets back the flying they had before the dance,
  also when it times out or they log out.
- `soundpersonal` effect: the volume and the pitch are no longer swapped. `title` effect: the fades of less than a
  second (10 ticks by default) are no longer cut to nothing. `particlespersonal` effect: the trail and vibration
  origins apply. `fireworks` effect: no black fade by default, and an invalid color is reported.
- `ProjectileModifySpell`: `cone` is in degrees, as documented.
- `DowseSpell` finds the nearest entity, not the farthest.
- `HomingProjectileSpell`: `potion-color` applies to thrown potions.
- `DestroySpell`: `falling-block-damage` deals damage with the default `falling-block-max-height` (0: no cap).
- `CarpetSpell`: `remove-on-touch` works without `spell-on-touch`.
- `DisarmSpell` and `LightningSpell` (`require-entity-target`) play their effects.
- `StonevisionSpell` shows the blocks back with their state (stairs, doors...).
- `ScrollSpell`: with `max-uses: 0` (no cap), the given uses are kept instead of making every scroll unlimited.
- Modifiers: `power` and `addpower` work in `location-modifiers`. `openslots` no longer counts the armor slots.
- `/se mana updaterank` updates every selected player, not only up to the first one whose rank changes.
- Variables: `timestamp_minutes`, `timestamp_hours` and `timestamp_days` are exact; a global string variable resets to
  its `default-value`.
- `zones.yml`: the examples have `disallow-all: false`, without which they blocked every spell.
- Build: only `plugin.yml` goes through the version replacement, which also turned the `\n` of the messages in the
  other files into line breaks.
- Off hand: a tome, an imbued item or an expired conjured item used from the off hand no longer removes the item of the
  main hand; a scroll is no longer cast twice by one click. The `rightclickblocktype`, `rightclickblockcoord` and
  `rightclickentity` triggers fire once a click.
- The `inventoryclick`, `death`, `startswim`, `stopswim` and `missarrow` triggers follow `ignore-cancelled`.
- Casting with cast items: the short pause after dropping an item or using a block applies without a global cooldown
  too, and a spell that ignores the global cooldown no longer waits for it.
- Memory: `KeybindSpell`, `HoldRightSpell` and the cast items forget the players who leave. `SpawnEntitySpell` forgets
  the entities that are removed, and stops watching their attacks. `RewindSpell` forgets the rewinds that stop, also
  without a caster. `CarpetSpell` (buff) no longer starts a cast "falling".
- `HomingMissileSpell`: turning one spell off no longer stops the missiles of the others.
- `RewindSpell` plays the positions back in order when the target went through the same one twice.
- The buff trigger, the removal of SpellEngine's leftover entities and `MinionSpell` work on the entities of chunks that
  load or unload: they used the chunk events, which come before the entities.
- Commands: the parsers and Brigadier mappings of cloud-minecraft-extras are loaded, their service files now naming
  their relocated classes.
- WorldGuard addon: a no-magic zone without `region` or `world`, or with a region that does not exist, is reported
  once instead of at every cast.
- Two errors in the same millisecond no longer write the same file in `errors/`.
- Teams addon: `/seteams reload` no longer leaves the jar's `config.yml` open.
- The glow handler is added on the network thread, once, and only for real players, like the other packet handlers.
- Messages: the `stoppose`, `prepareenchant` and `rightclickblocktype` triggers name themselves (and the invalid block
  type) in their errors; `BowSpell` says "invalid magic item"; the spell logger separates the target with `;`;
  "OCCURRED".

## [3.0.0] - 2026-12-21

### Added
- `TempoSpell`: `attack-speed-multiplier` slows down or speeds up how fast the target's attacks recharge, like
  `speed-multiplier` for its movement (`1` by default: unchanged). Only players have an attack speed.
- Teams addon: spell conditions `inteam <team>` (`inteam *` for any team), `sameteam` and `allyteam`.
- Teams addon: `change-cooldown` (`60` seconds by default) is how long a player waits after joining or leaving a team
  before they can `/seteams join` one again, so they cannot switch to the enemy team in a fight. Admins and
  `/seteams add` are not held by it.
- Teams addon, for addons: `TeamChangeEvent` is called before a player joins, leaves or changes team, with its cause.
  Cancelling it keeps the player in their team, except when the team is deleted. `TeamManager` (from
  `SpellEngineTeams.teams()`) gives the teams, the team of a player, and `setTeam(...)`.

### Changed
- Teams addon (breaking): rewritten. Players are put in a team with `/seteams join` (the team must be `open`, or they
  need `spellengineteams.join.<team>`) or by an admin with `/seteams add`, and their team is saved in `members.yml`,
  instead of coming from a permission. The options `use-cache`, `clear-cache-on-death`, `permission`, `can-target` and
  `cant-target` are removed: old configs are to be written again. Teams have `display-name`, `friendly-fire`, `open`
  and `allies` (an alliance counts both ways). A harmful spell spares teammates (unless `friendly-fire`) and allies, a
  beneficial spell only skips enemies. `/seteams` (alias of `/spellengineteams`) has `list`, `info`, `join` and `leave`
  for everyone (`spellengineteams.use`), and `create`, `delete`, `add`, `remove`, `set`, `ally`, `unally` and `reload`
  for admins (`spellengineteams.manage`); changes are saved in `config.yml` at once. The messages are in `config.yml`,
  in MiniMessage.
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
- `.buff.WindwalkSpell` gives the old fly speed back when it ends by running out of uses or cost: the player kept the
  spell's `fly-speed`. With several players, the max altitude and the cost are applied to each of them again: one
  player near the ground stopped them for the others. A recast applies the new fly speed at once.
- Teams addon: a beneficial spell is no longer blocked on players without a team, nor on teammates of a team with
  friendly fire. Operators are no longer put in the first team.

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

[4.1.0]: https://github.com/official-afterchange/SpellEngine/releases/tag/4.1.0
[4.0.0]: https://github.com/official-afterchange/SpellEngine/releases/tag/4.0.0
[3.0.0]: https://github.com/official-afterchange/SpellEngine/releases/tag/3.0.0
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
