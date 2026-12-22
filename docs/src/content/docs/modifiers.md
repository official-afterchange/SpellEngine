---
title: "Modifiers"
---

## Description:

Modifiers allow an action to take place when a condition is met upon a spell being cast. For example, spells can require a condition to pass to be cast successfully.

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers)



## Configuration:

There are two types of modifier configurations:
* Single - Action done based on one condition.
* Modifier collections - Action to do based on multiple conditions. A pass condition can be specified where you can decide if the collection passes when ALL conditions pass or if ANY of the listed conditions passing is enough for the whole collection to pass. XOR defines that the collection can pass only if one of the listed conditions passes.

You can take a closer look at modifier collections [on this guide](/SpellEngine/modifier-collections/), but on this page, we will only cover modifiers that are paired with a condition and an action for the condition.

Modifiers are a general spell option that contains a list of strings. Each of these strings contains a modifier, a pair with one condition and one action. The format for a modifier can be seen below. What's specified in round brackets is always required, what's specified in square brackets is only required if the condition or action expects a `var` value - more about these variables will be covered on the Modifier Conditions and Modifier Actions pages.

#### <code>([condition](#conditions)) [condition var] ([action](#actions)) [action var]<code>

You can specify a string to be sent to the caster of the spell if all modifiers fail to cast using the option `str-modifier-failed`. You can also send a string if a specific modifier fails by separating the message from the modifier with `$$`. Here's an example:
```yml
modifiers:
    - onground require$$You must be on the ground to cast this spell!
    # Color code supported
    - day required$$&4It must be &6day &4for this spell to cast successfully.
```

If you prepend the character `!` (and surround the modifier string in quotes because YAML will screech at you), the condition outcome would be inverted. Say your modifier is `day require`. An inverted version, a condition that would only pass if it's nighttime, could be `day deny` and `night require`, but it can also be `"!day require"`.

You might ask what the point of this is. There is a modifier action `castinstead (spell)` that will cast a different specified spell if the condition passes. So you could have something like `day castinstead setNight`.

Some conditions do not have a dualistic sibling (e.g. night and day), an inverted version of the condition. Say you configured the modifier `facing` to cast a spell if you're facing west - you would use `facing west castinstead (spell)`. Now, if you want this other spell to only be cast if the caster is not facing west but some other direction, you can use `"!facing west castinstead (spell)"`.



### Tag modifiers:

Since `1.1.0`. Modifiers written once for a [spell tag](/SpellEngine/spell-filter/#description) and added to every spell that has the tag, in the `tag-modifiers` section of any spell file. A rule that concerns a whole group of spells, such as "control spells are weaker against a giant", is then written in one place instead of in each spell, and a new spell of the group follows it as soon as it has the tag.

```yml
tag-modifiers:
    control:
        target-modifiers:
            - "variablestringequals race:giant power 0.5"
    healing:
        modifiers:
            - buffactive rage deny$$You are too angry to heal.

stun:
    spell-class: ".targeted.StunSpell"
    tags: [control, duel]
```

| Key | Description |
|:----|:------------|
| `modifiers` | Added to the [`modifiers`](/SpellEngine/spell-configuration/#common-options) of every spell with the tag. |
| `target-modifiers` | Added to its `target-modifiers`. |
| `location-modifiers` | Added to its `location-modifiers`. |

- A tag's modifiers come after the spell's own modifiers. A spell with several tags gets the modifiers of each, in the order the tags are written in `tag-modifiers`.
- The predefined tags work too, quoted: `"spellengine:beneficial"`, `"spellengine:helper-spell"`. Tags used in `tag-modifiers` cannot contain a dot.
- `tag-modifiers` can be written in several files: each tag is added once (the last file read wins for the same tag). `tag-modifiers` is a reserved name, like `templates` or `variables`: no spell can be called this way.
- A tag in `tag-modifiers` that no spell has is reported as an unused option when the spells load, so a typo in a tag name does not go unnoticed.
- A [spell template](/SpellEngine/spell-templates/) can give tags to all the spells it creates, so that a whole family of spells follows the same rules.



## Conditions:

### String Format Condition:

**String Format Condition** references the simple list of strings:
```yml
- (condition) [condition arg] (action) [action arg]
```


### Section Format Condition:

(Not implemented yet.)


#### Conditions:

- [`absorption`](/SpellEngine/condition-absorption/)
- [`advancement`](/SpellEngine/condition-advancement/)
- [`age`](/SpellEngine/condition-age/)
- [`alive`](/SpellEngine/condition-alive/)
- [`allyteam`](/SpellEngine/condition-ally-team/)
- [`always`](/SpellEngine/condition-always/)
- [`angle`](/SpellEngine/condition-angle/)
- [`attribute`](/SpellEngine/condition-attribute/)
- [`attributebase`](/SpellEngine/condition-attribute-base/)
- [`attributedefault`](/SpellEngine/condition-attribute-default/)
- [`beneficial`](/SpellEngine/condition-beneficial/)
- [`biome`](/SpellEngine/condition-biome/)
- [`blocking`](/SpellEngine/condition-blocking/)
- [`blocktag`](/SpellEngine/condition-block-tag/)
- [`buffactive`](/SpellEngine/condition-buff-active/)
- [`buildable`](/SpellEngine/condition-buildable/)
- [`burnable`](/SpellEngine/condition-burnable/)
- [`canpickupitems`](/SpellEngine/condition-can-pickup-items/)
- [`cast`](/SpellEngine/condition-cast/)
- [`chance`](/SpellEngine/condition-chance/)
- [`chestcontains`](/SpellEngine/condition-chest-contains/)
- [`clientname`](/SpellEngine/condition-client-name/)
- [`climbing`](/SpellEngine/condition-climbing/)
- [`collection`](/SpellEngine/condition-collection/)
- [`collidable`](/SpellEngine/condition-collidable/)
- [`customname`](/SpellEngine/condition-custom-name/)
- [`customnamevisible`](/SpellEngine/condition-custom-name-visible/)
- [`data`](/SpellEngine/condition-data/)
- [`day`](/SpellEngine/condition-day/)
- [`displayname`](/SpellEngine/condition-display-name/)
- [`distance`](/SpellEngine/condition-distance/)
- [`durability`](/SpellEngine/condition-durability/)
- [`elevation`](/SpellEngine/condition-elevation/)
- [`entitytype`](/SpellEngine/condition-entity-type/)
- [`entitytypetag`](/SpellEngine/condition-entity-type-tag/)
- [`facing`](/SpellEngine/condition-facing/)
- [`falling`](/SpellEngine/condition-falling/)
- [`fixedpose`](/SpellEngine/condition-fixed-pose/)
- [`fixedtime`](/SpellEngine/condition-fixed-time/)
- [`flying`](/SpellEngine/condition-flying/)
- [`food`](/SpellEngine/condition-food/)
- [`gamemode`](/SpellEngine/condition-game-mode/)
- [`gliding`](/SpellEngine/condition-gliding/)
- [`hasitemamount`](/SpellEngine/condition-has-item-amount/)
- [`hasitemprecise`](/SpellEngine/condition-has-item-precise/)
- [`hasmark`](/SpellEngine/condition-has-mark/)
- [`hasrecipe`](/SpellEngine/condition-has-recipe/)
- [`hasscoreboardtag`](/SpellEngine/condition-has-scoreboard-tag/)
- [`hasspell`](/SpellEngine/condition-has-spell/)
- [`hastarget`](/SpellEngine/condition-has-target/)
- [`health`](/SpellEngine/condition-health/)
- [`holding`](/SpellEngine/condition-holding/)
- [`holdingprecise`](/SpellEngine/condition-holding-precise/)
- [`hoveringwith`](/SpellEngine/condition-hovering-with/)
- [`inblock`](/SpellEngine/condition-in-block/)
- [`incuboid`](/SpellEngine/condition-in-cuboid/)
- [`innomagiczone`](/SpellEngine/condition-in-no-magic-zone/)
- [`input`](/SpellEngine/condition-input/)
- [`inregion`](/SpellEngine/condition-in-region/)
- [`inteam`](/SpellEngine/condition-in-team/)
- [`isnpc`](/SpellEngine/condition-is-npc/)
- [`lastdamagetype`](/SpellEngine/condition-last-damage-type/)
- [`lastlife`](/SpellEngine/condition-last-life/)
- [`leaping`](/SpellEngine/condition-leaping/)
- [`leashed`](/SpellEngine/condition-leashed/)
- [`level`](/SpellEngine/condition-level/)
- [`levitated`](/SpellEngine/condition-levitated/)
- [`levitating`](/SpellEngine/condition-levitating/)
- [`lightlevel`](/SpellEngine/condition-light-level/)
- [`lineofsight`](/SpellEngine/condition-line-of-sight/)
- [`lookingatblock`](/SpellEngine/condition-looking-at-block/)
- [`loopactive`](/SpellEngine/condition-loop-active/)
- [`mana`](/SpellEngine/condition-mana/)
- [`maxmana`](/SpellEngine/condition-max-mana/)
- [`moonphase`](/SpellEngine/condition-moon-phase/)
- [`name`](/SpellEngine/condition-name/)
- [`namepattern`](/SpellEngine/condition-name-pattern/)
- [`night`](/SpellEngine/condition-night/)
- [`offhand`](/SpellEngine/condition-offhand/)
- [`offhandprecise`](/SpellEngine/condition-offhand-precise/)
- [`onblock`](/SpellEngine/condition-on-block/)
- [`oncooldown`](/SpellEngine/condition-on-cooldown/)
- [`onfire`](/SpellEngine/condition-on-fire/)
- [`onground`](/SpellEngine/condition-on-ground/)
- [`onleash`](/SpellEngine/condition-on-leash/)
- [`onsameteam`](/SpellEngine/condition-on-same-team/)
- [`onteam`](/SpellEngine/condition-on-team/)
- [`openslots`](/SpellEngine/condition-open-slots/)
- [`outside`](/SpellEngine/condition-outside/)
- [`overblock`](/SpellEngine/condition-over-block/)
- [`overground`](/SpellEngine/condition-over-ground/)
- [`ownedbuffactive`](/SpellEngine/condition-owned-buff-active/)
- [`ownedloopactive`](/SpellEngine/condition-owned-loop-active/)
- [`oxygen`](/SpellEngine/condition-oxygen/)
- [`passable`](/SpellEngine/condition-passable/)
- [`permission`](/SpellEngine/condition-permission/)
- [`pitch`](/SpellEngine/condition-pitch/)
- [`playercount`](/SpellEngine/condition-player-count/)
- [`playeronline`](/SpellEngine/condition-player-online/)
- [`pluginenabled`](/SpellEngine/condition-plugin-enabled/)
- [`pose`](/SpellEngine/condition-pose/)
- [`potioneffect`](/SpellEngine/condition-potion-effect/)
- [`power`](/SpellEngine/condition-power/)
- [`pulseractive`](/SpellEngine/condition-pulser-active/)
- [`raining`](/SpellEngine/condition-raining/)
- [`receivingredstone`](/SpellEngine/condition-receiving-redstone/)
- [`replaceable`](/SpellEngine/condition-replaceable/)
- [`riding`](/SpellEngine/condition-riding/)
- [`riptiding`](/SpellEngine/condition-riptiding/)
- [`roof`](/SpellEngine/condition-roof/)
- [`rotation`](/SpellEngine/condition-rotation/)
- [`sameteam`](/SpellEngine/condition-same-team/)
- [`saturation`](/SpellEngine/condition-saturation/)
- [`signtext`](/SpellEngine/condition-sign-text/)
- [`silent`](/SpellEngine/condition-silent/)
- [`sleeping`](/SpellEngine/condition-sleeping/)
- [`slotselected`](/SpellEngine/condition-slot-selected/)
- [`sneaking`](/SpellEngine/condition-sneaking/)
- [`solid`](/SpellEngine/condition-solid/)
- [`spellcaststate`](/SpellEngine/condition-spell-cast-state/)
- [`spellselected`](/SpellEngine/condition-spell-selected/)
- [`spelltag`](/SpellEngine/condition-spell-tag/)
- [`sprinting`](/SpellEngine/condition-sprinting/)
- [`storm`](/SpellEngine/condition-storm/)
- [`swimming`](/SpellEngine/condition-swimming/)
- [`targeting`](/SpellEngine/condition-targeting/)
- [`targetmaxhealth`](/SpellEngine/condition-target-max-health/)
- [`testforblock`](/SpellEngine/condition-test-for-block/)
- [`thundering`](/SpellEngine/condition-thundering/)
- [`time`](/SpellEngine/condition-time/)
- [`totemactive`](/SpellEngine/condition-totem-active/)
- [`underblock`](/SpellEngine/condition-under-block/)
- [`underwater`](/SpellEngine/condition-underwater/)
- [`uptime`](/SpellEngine/condition-uptime/)
- [`usingitem`](/SpellEngine/condition-using-item/)
- [`variable`](/SpellEngine/condition-variable/)
- [`variablematches`](/SpellEngine/condition-variable-matches/)
- [`variablestringequals`](/SpellEngine/condition-variable-string-equals/)
- [`velocityactive`](/SpellEngine/condition-velocity-active/)
- [`wearing`](/SpellEngine/condition-wearing/)
- [`wearinginslot`](/SpellEngine/condition-wearing-in-slot/)
- [`wearingprecise`](/SpellEngine/condition-wearing-precise/)
- [`world`](/SpellEngine/condition-world/)
- [`worldguardbooleanflag`](/SpellEngine/condition-world-guard-boolean-flag/)
- [`worldguardmembership`](/SpellEngine/condition-world-guard-membership/)
- [`worldguardstateflag`](/SpellEngine/condition-world-guard-state-flag/)
- [`yaw`](/SpellEngine/condition-yaw/)

##### [**Back To Top**](#configuration)



### Operator:

When `[operator]` is mentioned in the **ConditionVar**, the following operators have to be specified:
- Equals: `=` or `:`
- Less than: `<`
- Greater than: `>`



## Actions:

Some of these actions support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Action | Description | Value | Value supports expressions |
|:-------|:------------|:-----:|:--------------------------:|
| `required` or `require` | If the condition fails to pass, the spell will fail. |  |  |
| `denied` or `deny` | If the condition passes, the spell will fail. |  |  |
| `power` or `empower` or `multiply` | If the condition passes, the Spell Power will be multiplied by the amount specified in **Value**. | Spell Power (Float) | `true` |
| `addpower` or `add` | If the condition passes, the amount specified in **Value** will be added to the current Spell Power. | Spell Power (Float) | `true` |
| `cooldown` | If the condition passes, the spell's cooldown will be set to the amount specified in **Value**. | Cooldown Seconds (Float) | `true` |
| `reagents` | If the condition passes, the spell's reagent cost quantity will be multiplied by the amount specified in **Value**. | Multiplier (Float) | `true` |
| `casttime` | If the condition passes, the spell's `cast-time` will be set to the amount specified in **Value**. | Cast Time seconds (Float) | `true` |
| `stop` | If the condition passes, no other modifiers for the spell will be processed. |  |  |
| `continue` | If the condition fails to pass, no other modifiers for the spell will be processed. |  |  |
| `cast` | If the condition passes, the spell specified in **Value** will be cast. | Internal Spell Name | `false` |
| `castinstead` | If the condition passes, the spell specified in **Value** will be cast instead of this spell. | Internal Spell Name | `false` |
| `variable` | If the condition passes, the variable modification specified in **Value** will be done. | [VarMod](/SpellEngine/variable-modification/#variable-modifier-action) | `true` |
| `string` | If the condition passes, the string variable specified in **Value** will be set to the new value. | Format: `stringVar newValue`. | |
| `message` | If the condition passes, this sends a message to the caster. | [Rich Text](/SpellEngine/expression/#rich-text) | `true` |

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/ModifierType.java)

##### [**Back To Top**](#configuration)
