---
title: "Expression"
---

## Description:

An expression is a syntax that evaluates to a final value when executed. Some examples of this are:
- Messages with placeholders that are replaced with different values before being used. (e.g. `"%a casted a spell"`, `"Health: %var:meta_current_health:0%"`, etc.)
- [Variable Modification](/SpellEngine/variable-modification/) being triggered, where the value is stored back in the same variable.
- [`SlimeSizeSpell`](/SpellEngine/slimesizespell/), where the expression evaluated uses the slime's original size to apply the evaluated value to its size.



---
## Placeholders:

Here's a list of SpellEngine placeholders:
- For documentation, required parameters are in `<>`, optional are in `[]`.
- PAPI placeholders can be resolved by non-player entities - the expansion does its own logic for such cases.
- Variable placeholders do not work for non-player entities unless the variable is of a global type, or is `meta_current_health` or `meta_max_health`.
- You cannot put SpellEngine placeholders inside each other (e.g. `%var:%arg:1:0%:0%`). One must end before another is specified. You can however put PAPI's inner placeholders inside each other (e.g. `%a_{b_{c}}%`).

| Format | Description |
|:-------|:------------|
| `%var:<varName>:[precision]%` | Return the [recipient](#recipient)'s variable value. `precision` defines decimal places. |
| `%castervar:<varName>:[precision]%` | Same as above, but for the caster. |
| `%targetvar:<varName>:[precision]%` | Same as above, but for the target. |
| `%playervar:<player>:<varName>:[precision]%` | `player` can be the username of a player. |
| `%arg:<index>:<default>%`<br/><br/>The `default` parameter is<br/>optional | Returns the spell's cast argument value. `index` starts at 1. Spell arguments are passed from subspell to subspell, created either with the cast command (e.g. `/c spellName arg1 arg2 ...`) or with the [`args` sub-spell cast argument](/SpellEngine/cast-arguments/#args). |
| `%papi:<placeholder>%` | For [PlaceholderAPI](https://wiki.placeholderapi.com/) placeholders ([list](https://wiki.placeholderapi.com/users/placeholder-list/minecraft/)). Returns the placeholder's value parsed against the [recipient](#recipient). Supports inner PAPI placeholders with `{}` (e.g. `%papi:animations_<appear>{player_name}</appear>%`). |
| `%casterpapi:<placeholder>%` | Same as above, but for the caster. |
| `%targetpapi:<placeholder>%` | Same as above, but for the target. |
| `%playerpapi:<player>:<placeholder>%` | `player` can be a player's username. Only players who have already joined the server are found: for any other name, the placeholder is parsed without a player. |



---
## String:

* String expressions support [placeholder](#placeholders) text replacement.
* Additional placeholders used in string expressions are:
  - List:
    * `%a` for the caster's [Entity Name](#entity-name).
    * `%t` for the target's [Entity Name](#entity-name).
    * `%r` for the [recipient](#recipient)'s [Entity Name](#entity-name).
    * `%a_uuid` for the caster's UUID.
    * `%t_uuid` for the target's UUID.
    * `%r_uuid` for the [recipient](#recipient)'s UUID.


### Entity Name:

* If the entity is a player, this will return their username.
* If it's a non-player, it will return the entity's custom name first.
* If they don't have a custom name, it will return their configured name from `entity-names` in `general.yml`.
* If they don't have a configured name, it will return their custom or vanilla entity names (e.g. Zombie).



---
## Recipient:

Usually, the caster is also the recipient. In Buff spells, the recipient is the true target of the spell. Some spell effects, like the Toast effect, have an option called `use-viewer-as-default` which defines if the recipient should be the effect's viewer.



---
## Formatted Text:

* Formatted Text is normal string text which adds the [MiniMessage](https://docs.papermc.io/adventure/minimessage/format/) format with which you can add colors to your text (hex too), hover text, click actions, and some other features.
* You can also color text with legacy color codes [Minecraft uses](https://minecraft.wiki/w/Formatting_codes#Color_codes), or Spigot's where the code starts with `&` instead of `§`. You can specify legacy hex colors (e.g. `#c0ffee`) by using `&x&c&0&f&f&e&e` or `&#c0ffee` (but in MiniMessage that would look like `<color:#c0ffee>Text</color:#c0ffee>`).



---
## Rich Text:

Rich Text extends [string expressions](#string) by adding [Formatted Text](#formatted-text) to them. An example of Rich Text is: `str-cast-self: "<aqua>Health<white>: <red>%var:meta_current_health:0%<black>/</black>%var:meta_max_health:0%</red>"`

![Rich Text](https://files.jasperlorelai.eu/magicspells/images/expression_rich_text_example.png "Rich Text")



---
## Function:

:::caution
This is only possible It has to be an unchanging "constant" value in older versions.
:::

Function expression evaluates to one numeric output. Even if other types such as booleans are used through EvalEx, the final result will always resolve to a numeric value (where `true` will be `1`, and `false` will be `0`).

They support [placeholder](#placeholders) value replacement. An additional `power` [placeholder](#placeholders) is possible to use in these expressions, which refers to spell power (e.g. `damage: "4 * power"`).

Supported functions, operators, and constants: [EvalEx expressions](/SpellEngine/expression-evalex/).



---
## Testing:

If it isn't clear if an option has support for expressions instead of constant values, use a placeholder or a function with a predictable value that differs from its default value (e.g. `1+1` for functions, `"%arg:10:x%"` for strings - default value `x` is used since 10th arg wasn't supplied).
