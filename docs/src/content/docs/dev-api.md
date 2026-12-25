---
title: "Dev API"
---

## Description:

On this page, we will document how to add custom **spells**, modifier **conditions**, passive **listeners**, etc. to SpellEngine.

The Java API lives in the `me.afterchange.spellengine` package, and `SpellEngine` is the main plugin class.

Jump to a section:
* [Adding the dependency](#adding-the-dependency)
* [Custom **spell** classes](#custom-spells)
* [Expressions](#expressions)
* [Custom modifier **conditions**, passive **listeners**, **variables**, and **spell effects**](#spell-addons)
* [Custom **No Magic Zone** types](#custom-no-magic-zone-types)
* [Migrating to **4.0.0**](#migrating-to-400)
* [Migrating to **3.0.0**](#migrating-to-300)
* [Migrating to **2.0.0**](#migrating-to-200)
* [Custom **CleanseSpell** cleansers](#custom-cleansers)
* [Custom **MobGoalEditSpell** goals](#custom-mob-goals)
* [The **Teams addon**](#teams-addon)



## API stability:

From 1.0, SpellEngine follows semantic versioning for its API: a minor or patch version does not break code that uses it, and changes that do are only made in a major version.

The API is what this page documents, and the public classes they rely on:
- the base classes and interfaces of spells (`Spell`, `InstantSpell`, `TargetedSpell`, `BuffSpell`, `PassiveSpell`, `TargetedEntitySpell`, `TargetedLocationSpell`...), conditions (`Condition`), passive listeners (`PassiveListener`), spell effects (`SpellEffect`), variables (`Variable`), no magic zones (`NoMagicZone`), cleansers and mob goals;
- the events in `me.afterchange.spellengine.events`;
- `SpellEngine.services()` and what it gives (since 3.0.0): the managers, `getSettings()` (the options of `general.yml`, a `GeneralSettings`) and `getSpellRegistry()` (the loaded spells, a `SpellRegistry`);
- `SpellData`, `CastResult`, `SpellFilter`, `SpellReagents` and `SpellCooldowns` in `me.afterchange.spellengine`;
- `MagicScheduler` (tasks) and `ErrorReporter` (errors) in `me.afterchange.spellengine.runtime`;
- the utilities in `me.afterchange.spellengine.util` and its packages by topic: `util.text` (`MessageUtil`, `ComponentUtil`...), `util.item`, `util.entity` (`TargetInfo`, `MobUtil`, `PlayerUtil`...), `util.world`, `util.config` (`ConfigData`, `MagicConfig`, `@Name`, `@DependsOn`...);
- the mana system (`ManaHandler`) and spellbook storage (`StorageHandler`, `AsyncStorageHandler`, `SpellbookData`).

Packages and classes annotated `@ApiStatus.Internal` are not part of the API and may change in any version: the commands, SpellEngine's own listeners, handlers, the access to server internals (`volatilecode`), generated parsers, trackers and the storage implementations. Your IDE flags their use.

##### [Back to top](#description)



## Migrating to 4.0.0:

4.0.0 changes two methods, so an addon compiled against 3.0.0 that calls them has to be compiled again. The [changelog](https://github.com/official-afterchange/SpellEngine/blob/main/CHANGELOG.md#400---2026-12-22) lists every change.
- `SteedSpell.getMounted()` maps each player's UUID to the UUID of their steed, instead of its entity id: find the steed with `Bukkit.getEntity(uuid)`.
- `SpellEngine.load()` returns `false` when the load failed (an error in the configuration files, or no spell), which the log explains.

New in 4.0.0, `Spell.renamedOption(option, oldOption)` reads an option renamed in your spell under its old name too, with a deprecation notice in the log at load:

```java
radius = getConfigDataInt(renamedOption("vertical-radius", "vert-radius"), 3);
```

##### [Back to top](#description)



## Migrating to 3.0.0:

3.0.0 moved what a load of SpellEngine makes into a `SpellEngineServices`, and removed the static getters of `SpellEngine`. The [changelog](https://github.com/official-afterchange/SpellEngine/blob/main/CHANGELOG.md#300---2026-12-21) lists every change; the main ones:
- The options of `general.yml`, the spells, the spellbooks and the managers are on `SpellEngine.services()`, with the same names: `SpellEngine.getSettings()` becomes `SpellEngine.services().getSettings()`, `SpellEngine.getConditionManager()` becomes `SpellEngine.services().getConditionManager()`, and so on for `getSpellbook(...)`, `getManaHandler()`, `getVariableManager()`, `getBuffManager()`, `getPassiveManager()`, `getCleanserManager()`, `getCustomGoalsManager()`...
- In a spell, a condition, a passive listener, a spell effect, a variable or a subspell, use its `services` field: the services of the load it was made in.
- `SpellEngine.spells()`, `getSpellByInternalName(...)`, `getSpellByInGameName(...)` and `getSpellByName(...)` are `getSpells()`, `getByInternalName(...)`, `getByInGameName(...)` and `getByName(...)` of `SpellEngine.services().getSpellRegistry()`.
- `SpellEngine.log(...)`, `error(...)` and `debug(...)` moved to `MagicLog` (`me.afterchange.spellengine.runtime`), `SpellEngine.registerEvents(...)` to `MagicEvents.register(...)`.
- The public field `SpellEngine.plugin` is private: use `SpellEngine.getInstance()`.
- Each load makes new services: do not keep them, or what they give, across a `/se reload`. Get them again from `SpellEngine.services()`, or listen to `SpellEngineLoadedEvent`.

```java
// 2.0.0
double radius = SpellEngine.getSettings().getGlobalRadius();
Spell spell = SpellEngine.getSpellRegistry().getByInternalName("fireball");

// 3.0.0
SpellEngineServices services = SpellEngine.services();
double radius = services.getSettings().getGlobalRadius();
Spell spell = services.getSpellRegistry().getByInternalName("fireball");
```

##### [Back to top](#description)



## Migrating to 2.0.0:

In 3.0.0, the `SpellEngine` getters below moved to `SpellEngine.services()`: see [Migrating to 3.0.0](#migrating-to-300).


2.0.0 reorganized the Java API. The [changelog](https://github.com/official-afterchange/SpellEngine/blob/main/CHANGELOG.md) lists every change; the main ones:
- Classes of `me.afterchange.spellengine.util` moved to packages by topic (`SpellData` and `CastResult` to `me.afterchange.spellengine`, `MagicConfig`, `@Name` and `@DependsOn` to `util.config`, `TargetInfo` to `util.entity`...): update your imports.
- The methods of `Util` moved to the class of their topic (`ComponentUtil.getMiniMessage`, `LocationUtil.rotateVector`, `PlayerUtil.matchSinglePlayer`...).
- `SpellEngine.scheduleDelayedTask`, `scheduleRepeatingTask` and `cancelTask` became `MagicScheduler.runLater`, `runRepeating` and `cancel`; `SpellEngine.handleException` became `ErrorReporter.report`.
- The `general.yml` getters of `SpellEngine` moved to `SpellEngine.getSettings()`, for example `SpellEngine.getSettings().getGlobalRadius()`.
- `SpellEngine.getSpells()` became `SpellEngine.spells()`; tags, names and incantations are on `SpellEngine.getSpellRegistry()`.

##### [Back to top](#description)



## Adding the dependency

SpellEngine is available through [JitPack](https://jitpack.io/#official-afterchange/SpellEngine). Use a release tag as version (such as `4.2.0`, listed on the [releases page](https://github.com/official-afterchange/SpellEngine/releases)), or `main-SNAPSHOT` for the latest commit. Add it as a compile-only dependency, next to the Paper API: the server provides SpellEngine at runtime. Your plugin must `depend` or `softdepend` on `SpellEngine` in its `plugin.yml`.

The artifact is the jar servers install: SpellEngine's own dependencies (EffectLib, cloud...) are inside it, relocated under `me.afterchange.spellengine.shaded`, so it brings no other dependency.

### Gradle:

```groovy
repositories {
    maven { url = "https://jitpack.io" }
}

dependencies {
    compileOnly("com.github.official-afterchange:SpellEngine:4.2.0")
}
```


### Maven:

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.official-afterchange</groupId>
    <artifactId>SpellEngine</artifactId>
    <version>4.2.0</version>
    <scope>provided</scope>
</dependency>
```



## Custom Spells:

* Custom spell classes can be placed in the root folder of the plugin or in any folder in the root starting with `"classes"`.
* SpellEngine loads custom spell classes if a spell uses the classified path in its `spell-class` property. If the spell is in the `me.afterchange.spellengine.spells` package, it may be left out (e.g. `spell-class: ".MultiSpell"`).
* All you have to do is to extend either the [Spell](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/Spell.java), [CommandSpell](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/CommandSpell.java), [InstantSpell](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/InstantSpell.java), [TargetedSpell](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/TargetedSpell.java), or [BuffSpell](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/BuffSpell.java) classes, and implement `cast(SpellData)` (or `castBuff(SpellData)` for buff spells).
* `TargetedSpell` classes may implement the following interfaces: [TargetedEntitySpell](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/TargetedEntitySpell.java), [TargetedEntityFromLocationSpell](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/TargetedEntityFromLocationSpell.java), or [TargetedLocationSpell](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/TargetedLocationSpell.java).
* Spells may be annotated with `@DependsOn` which contains a plugin or an array of them which the spell class will depend on being enabled before being loaded.
* [`/se validate`](/SpellEngine/commands/#se-validate) creates and initializes the spells without using them, while the loaded ones keep running. In a constructor or an `initialize` method, only read options: register listeners with `MagicEvents` (or `registerEvents()`) and start tasks with `MagicScheduler` (or `scheduleRepeatingTask()`), which do nothing then.

<details>
<summary>This example displays a basic instant spell.</summary>

```java
package com.example.instant;

import org.bukkit.entity.Player;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.spells.InstantSpell;

public class HelloWorldSpell extends InstantSpell {

	public HelloWorldSpell(MagicConfig config, String spellName) {
		super(config, spellName);
	}

	@Override
	public CastResult cast(SpellData data) {
		// Fail if the caster isn't a player.
		// In our case the message is only relevant if it was sent to a player.
		if (!(data.caster() instanceof Player caster)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		caster.sendMessage("Hello World!");
		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
```
```yml
hello_world:
    spell-class: "com.example.instant.HelloWorldSpell"
```
</details>


<details>
<summary>This example displays a basic targeted spell, and how to handle targets and spell effects in targeted spells.</summary>

```java
package com.example.targeted;

import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.spells.TargetedEntitySpell;

public class HelloWorldSpell extends TargetedSpell implements TargetedEntitySpell {

	public HelloWorldSpell(MagicConfig config, String spellName) {
		super(config, spellName);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);
		return helloWorld(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		return helloWorld(data);
	}

	private CastResult helloWorld(SpellData data) {
		if (!(data.target() instanceof Player target)) return noTarget(data);
		target.sendMessage("Hello World!");

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
```
```yml
hello_world_targeted:
    spell-class: "com.example.targeted.HelloWorldSpell"
```
</details>


<details>
<summary>This example includes configuration reading.</summary>

```java
package com.example.instant;

import org.bukkit.entity.Player;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.spells.InstantSpell;

public class RollDiceSpell extends InstantSpell {

	private final int min;
	private final int max;
	private final String strMessage;

	public RollDiceSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		min = getConfigInt("min", 0);
		max = getConfigInt("max", 10);
		strMessage = getConfigString("message", "Dice: ");
	}

	@Override
	public CastResult cast(SpellData data) {
		if (!(data.caster() instanceof Player caster)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		playSpellEffects(data);
		caster.sendMessage(strMessage + random.nextInt(min, max + 1));

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
```
```yml
roll_dice:
    spell-class: "com.example.instant.RollDiceSpell"
    min: 0
    max: 100
    message: "You rolled: "
```
</details>



## Expressions:

If you want an option to support variable replacement and other things expressions do, instead of grabbing the value using methods like:
```java
// In classes extending "Spell"
String key = getConfigString("key", "");
// Other config-reading cases:
ConfigurationSection config = /* */;
String key = config.getString("key", "");
```
You can use the `Spell#getConfigDataX`-variant methods or the `ConfigDataUtil` util class to get a `ConfigData<T>` wrapping object:
```java
// In classes extending "Spell"
ConfigData<String> key = getConfigDataString("key", "");
// Other config-reading cases:
ConfigurationSection config = /* */;
ConfigData<String> key = ConfigDataUtil.getString(config, "key", "");
```
With it, you can resolve its value during runtime:
```java
@Override
public CastResult cast(SpellData data) {
	playSpellEffects(data);
	String key = this.key.get(data);
	. . .
	return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
}
```

##### [Back to top](#description)



## Spell Addons:

* This section includes the creation of custom modifier **conditions**, passive **listeners**, **variables**, and **spell effects**.
* If you would like to add these features, you can use the API from your custom plugin. However, if you don't want to add a separate plugin, you could utilise a custom spell class to achieve this.
* The plugin must depend or soft depend on `SpellEngine`.
* Annotate your class with `@Name` holding its config name. You can also annotate it with `@DependsOn`, passing a plugin or an array of plugins required to be enabled before this addon is loaded.
* Create an event handler for the module you want to add, then add it through its manager there. The events are: `ConditionsLoadingEvent`, `PassiveListenersLoadingEvent`, `VariablesLoadingEvent`, and `SpellEffectsLoadingEvent`. You can fetch the specific manager from the event getters, or from `SpellEngine.services()`.
```java
@Name("always")
public class AlwaysCondition extends Condition { . . . }
. . .
@EventHandler
public void onConditionLoad(ConditionsLoadingEvent event) {
	event.getConditionManager().addCondition(AlwaysCondition.class);
}
```

##### [Back to top](#description)



## Custom No Magic Zone types:

A class extending `NoMagicZone` can be added to the no magic zone `type` list, from `NoMagicZonesLoadingEvent` (since 2.0.0), fired on each load before `zones.yml` is read. The class must be annotated with `@Name` holding its name, and may be annotated with `@DependsOn` listing required plugins that need to be loaded before the zone is:
```java
@Name("cuboid")
public class NoMagicZoneCuboid extends NoMagicZone { . . . }
. . .
@EventHandler
public void onZonesLoading(NoMagicZonesLoadingEvent event) {
	event.getZoneManager().addZoneType(NoMagicZoneCuboid.class);
}
```

##### [Back to top](#description)



## Custom Cleansers:

Registering custom cleansers for the [Cleanse Spell](/SpellEngine/cleansespell/) to list under its `remove` option is possible. You can find some examples of how to implement a cleanser [here](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/cleanse).

```java
@EventHandler
public void onLoading(SpellEngineLoadingEvent event) {
	SpellEngine.services().getCleanserManager().addCleanser(/* <Class which extends Cleanser>*/);
}
```

##### [Back to top](#description)



## Custom Mob Goals:

You can find some examples of how to implement a mob goal [here](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/util/ai/goals). The difference between PaperMC goals is that you extend `CustomGoal` instead, implement its `CustomGoal#initialize(ConfigurationSection)` method, and annotate the goal with `@Name` holding its goal key.

```java
@EventHandler
public void onLoading(SpellEngineLoadingEvent event) {
	SpellEngine.services().getCustomGoalsManager().addGoal(/* <Class which extends CustomGoal>*/);
}
```

##### [Back to top](#description)



## Teams addon:

Since 3.0.0, the [Teams addon](/SpellEngine/teams-addon/) (`SpellEngineTeams`) has an API, in the `me.afterchange.spellengine.teams` package. Add `depend: [SpellEngineTeams]` (or `softdepend`) to your `plugin.yml`, and compile against the `SpellEngineTeams` jar.

`SpellEngineTeams.teams()` gives the `TeamManager`:

```java
TeamManager teams = SpellEngineTeams.teams();

Team team = teams.getTeam(player);                    // null if the player is in no team (mobs never are)
Relation relation = teams.getRelation(caster, target); // NONE, TEAMMATE, ALLY or ENEMY
boolean blocked = teams.isBlocked(caster, target, spell.isBeneficial());

Team red = teams.getTeam("red");
boolean changed = teams.setTeam(player.getUniqueId(), red); // null takes the player out; false if cancelled
```

`TeamChangeEvent` is called before a player joins, leaves or changes team, with `getOldTeam()`, `getNewTeam()` (null for no team) and `getCause()`: `JOIN`, `LEAVE`, `ADD`, `REMOVE` (the commands), `DELETE` (the team was deleted) or `PLUGIN` (`setTeam(...)`). Cancelling it keeps the player in their team, except for `DELETE` (`isCancellable()` is false). `getPlayer()` is an `OfflinePlayer`, since admins can add players who are offline.

```java
@EventHandler
public void onTeamChange(TeamChangeEvent event) {
	if (event.getCause() == TeamChangeEvent.Cause.JOIN && inCombat(event.getPlayer())) event.setCancelled(true);
}
```

The command tells the player when the change is cancelled. Teams are changed with the [commands](/SpellEngine/teams-addon/#commands), or in `config.yml`.

##### [Back to top](#description)
