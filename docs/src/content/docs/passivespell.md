---
title: "PassiveSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/PassiveSpell.java)

> This spell extends its options from [Spell](/SpellEngine/spell-configuration/).
```yml
spell-class: ".PassiveSpell"
```



## Description:

Passive spells are different from the rest of the spells in a way that they cannot be cast by the cast command, by cast items (clicking) or as sub-spells (by another spell like the Multi spell). Instead, Passive spells are considered as [main spells](/SpellEngine/spell-chaining/#main-spells), and they are only cast successfully when the listener listed in `triggers` happens. Only then will the Passive spell process its sub-spells listed in `spells`.

Based on the trigger specified the sub-spells cast can target entities that have caused them. For instance, a `damage` trigger with `mode: take` fires whenever the caster is attacked. Attaching a pain spell with this trigger will hurt the attacker.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expression |
|:-------|:------------|:----:|:-------:|:-------------------:|
| `chance` | The likelihood that the passive spell will cast its sub-spells, in the interval `[0, 100]`. | Float | `100` | `true` |
| `delay` | The amount of time in ticks the passive spell will wait before casting spells. | Integer | `-1` | `true` |
| `can-trigger` | [Target list](/SpellEngine/valid-target-list/#mixed) | String List | `players` | `false` |
| `ignore-cancelled` | Even if the trigger was cancelled, for instance through other plugins, the passive spell's sub-spells will still be cast when enabled. | Boolean | `true` | `false` |
| `send-failure-messages` | If the casting failed due to the passive's cooldown or reagents (cost) missing, this controls whether the `str-on-cooldown`, `str-missing-reagents` & `str-cost` should be sent. | Boolean | `false` | `false` |
| `cancel-default-action` | Cancel the event that activated this passive spell. For example, cancelling a `damage` trigger would negate the damage. Note that only triggers with the **Cancellable** property can be cancelled. | Boolean | `false` | `false` |
| `require-cancelled-event` | If enabled the trigger must be cancelled for the passive spell to cast its sub-spells. | Boolean | `false` | `false` |
| `cancel-default-action-when-cast-fails` | Cancels the event if the `spells` failed to cast. | Boolean | `false` | `false` |
| `triggers` | A list of triggers that the passive spell will attach itself to, either with the [String Format Trigger](#string-format-trigger) or the [Section Format Trigger](#section-format-trigger). | List |  | `false` |
| `spells` | A list of [sub-spells](/SpellEngine/spell-chaining/#sub-spells) to cast. Some triggers pass a targeted entity or location involved in the trigger event the spell, if targeted, would be cast on. | String List |  | `false` |
| `cast-without-target` | When `true`, any targeted spells cast by the passive are cast without a targeted entity or location, even if one is available. | Boolean | `false` | `false` |


### Additional Placeholders:

* `str-on-cooldown`:
    - `%c`: Returns rounded cooldown.



### String Format Trigger:

**String Format Trigger** references the string after the listener is separated by a space. Some listeners have extra data which can be configured there (e.g. `ticks 1`).
```yml
triggers:
    # With string parameters:
    - <Listener Name> [String Parameters...]
    # Without string parameters:
    - <Listener Name>
```
```yml
# Example:
darkcloak:
    spell-class: ".PassiveSpell"
    triggers:
        - ticks 20
    spells:
        - darkcloak_invis
    modifiers:
        - lightlevel <7 required
```

Functional An event priority can be appended to your listener's name, separated by an `_` (e.g. `dismount_highestpriority`). This will let your server know in which order of priority to handle all event listeners.

| Priority | Description |
|:---------|:------------|
| `lowestpriority` | Event call is of very low importance and should be run first, to allow other plugins to customise the outcome further. |
| `lowpriority` | Event call is of low importance. |
| `normalpriority` | Event call is neither important nor unimportant and may run normally. |
| `highpriority` | Event call is of high importance. |
| `highestpriority` | Event call is critical and must have the final say in what happens to the event. |
| `monitorpriority` | Event is listened to purely for monitoring the outcome of an event. |


### Section Format Trigger:

| Option | Description | Type | Default |
|:------:|:------------|:----:|:-------:|
| `trigger` | Trigger name. | [Trigger](#triggers) |  |
| `priority` | Priority in execution. Functional | [Event Priority](https://jasperlorelai.eu/paperdocs/-/org/bukkit/event/EventPriority.html) | `normal` |
| .  .  . | Per-trigger options. |  |  |

```yml
# Example:
passive:
  spell-class: ".PassiveSpell"
  triggers:
    - trigger: <trigger name>
      priority: normal
      # . . .
```


#### Triggers:

- [`anvil`](/SpellEngine/passive-listener-anvil/)
- [`blockbreak`](/SpellEngine/passive-listener-block-break/)
- [`blockplace`](/SpellEngine/passive-listener-block-place/)
- [`bodyhit`](/SpellEngine/passive-listener-body-hit/)
- [`buff`](/SpellEngine/passive-listener-buff/)
- [`craft`](/SpellEngine/passive-listener-craft/)
- [`damage`](/SpellEngine/passive-listener-damage/)
- [`death`](/SpellEngine/passive-listener-death/)
- [`dismount`](/SpellEngine/passive-listener-dismount/)
- [`dropitem`](/SpellEngine/passive-listener-drop-item/)
- [`enchant`](/SpellEngine/passive-listener-enchant/)
- [`entitytarget`](/SpellEngine/passive-listener-entity-target/)
- [`enterbed`](/SpellEngine/passive-listener-enter-bed/)
- [`equip`](/SpellEngine/passive-listener-equip/)
- [`fish`](/SpellEngine/passive-listener-fish/)
- [`foodlevelchange`](/SpellEngine/passive-listener-food-level-change/)
- [`gamemodechange`](/SpellEngine/passive-listener-game-mode-change/)
- [`grindstone`](/SpellEngine/passive-listener-grindstone/)
- [`hitarrow`](/SpellEngine/passive-listener-hit-arrow/)
- [`hotbardeselect`](/SpellEngine/passive-listener-hotbar-deselect/)
- [`hotbarselect`](/SpellEngine/passive-listener-hotbar-select/)
- [`input`](/SpellEngine/passive-listener-input/)
- [`insideblock`](/SpellEngine/passive-listener-inside-block/)
- [`inventoryaction`](/SpellEngine/passive-listener-inventory-action/)
- [`inventoryclick`](/SpellEngine/passive-listener-inventory-click/)
- [`inventoryclose`](/SpellEngine/passive-listener-inventory-close/)
- [`inventoryopen`](/SpellEngine/passive-listener-inventory-open/)
- [`join`](/SpellEngine/passive-listener-join/)
- [`jump`](/SpellEngine/passive-listener-jump/)
- [`kill`](/SpellEngine/passive-listener-kill/)
- [`leavebed`](/SpellEngine/passive-listener-leave-bed/)
- [`leftclickblockcoord`](/SpellEngine/passive-listener-left-click-block-coord/)
- [`leftclickblocktype`](/SpellEngine/passive-listener-left-click-block-type/)
- [`leftclickitem`](/SpellEngine/passive-listener-left-click-item/)
- [`spellengineloaded`](/SpellEngine/passive-listener-spellengine-loaded/)
- [`manachange`](/SpellEngine/passive-listener-mana-change/)
- [`missarrow`](/SpellEngine/passive-listener-miss-arrow/)
- [`mount`](/SpellEngine/passive-listener-mount/)
- [`offhandswap`](/SpellEngine/passive-listener-offhand-swap/)
- [`pickupitem`](/SpellEngine/passive-listener-pickup-item/)
- [`playeranimate`](/SpellEngine/passive-listener-player-animate/)
- [`playermove`](/SpellEngine/passive-listener-player-move/)
- [`playermovetoblock`](/SpellEngine/passive-listener-player-move-to-block/)
- [`portalenter`](/SpellEngine/passive-listener-portal-enter/)
- [`portaleave`](/SpellEngine/passive-listener-portal-leave/)
- [`potioneffect`](/SpellEngine/passive-listener-potion-effect/)
- [`prepareenchant`](/SpellEngine/passive-listener-prepare-enchant/)
- [`quit`](/SpellEngine/passive-listener-quit/)
- [`regainhealth`](/SpellEngine/passive-listener-regain-health/)
- [`resourcepack`](/SpellEngine/passive-listener-resource-pack/)
- [`respawn`](/SpellEngine/passive-listener-respawn/)
- [`rightclickblockcoord`](/SpellEngine/passive-listener-right-click-block-coord/)
- [`rightclickblocktype`](/SpellEngine/passive-listener-right-click-block-type/)
- [`rightclickentity`](/SpellEngine/passive-listener-right-click-entity/)
- [`rightclickitem`](/SpellEngine/passive-listener-right-click-item/)
- [`sheepshear`](/SpellEngine/passive-listener-sheep-shear/)
- [`shoot`](/SpellEngine/passive-listener-shoot/)
- [`signbook`](/SpellEngine/passive-listener-sign-book/)
- [`smith`](/SpellEngine/passive-listener-smith/)
- [`spellcast`](/SpellEngine/passive-listener-spell-cast/)
- [`spellcasted`](/SpellEngine/passive-listener-spell-casted/)
- [`spellselect`](/SpellEngine/passive-listener-spell-select/)
- [`spelltarget`](/SpellEngine/passive-listener-spell-target/)
- [`spelltargeted`](/SpellEngine/passive-listener-spell-targeted/)
- [`startfly`](/SpellEngine/passive-listener-start-fly/)
- [`startglide`](/SpellEngine/passive-listener-start-glide/)
- [`startpose`](/SpellEngine/passive-listener-start-pose/)
- [`startsneak`](/SpellEngine/passive-listener-start-sneak/)
- [`startsprint`](/SpellEngine/passive-listener-start-sprint/)
- [`startswim`](/SpellEngine/passive-listener-start-swim/)
- [`stopfly`](/SpellEngine/passive-listener-stop-fly/)
- [`stopglide`](/SpellEngine/passive-listener-stop-glide/)
- [`stoppose`](/SpellEngine/passive-listener-stop-pose/)
- [`stopsneak`](/SpellEngine/passive-listener-stop-sneak/)
- [`stopsprint`](/SpellEngine/passive-listener-stop-sprint/)
- [`stopswim`](/SpellEngine/passive-listener-stop-swim/)
- [`teleport`](/SpellEngine/passive-listener-teleport/)
- [`ticks`](/SpellEngine/passive-listener-ticks/)
- [`unequip`](/SpellEngine/passive-listener-unequip/)
- [`worldchange`](/SpellEngine/passive-listener-world-change/)
