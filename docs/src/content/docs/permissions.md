---
title: "Permissions"
---

## Command Permissions:

Command permissions are documented on the [Commands](/SpellEngine/commands/) page.



## Mana Ranks:

Mana ranks can be assigned using the permission `spellengine.rank.(rank)`.



## OP Permissions:

:::note
**Avoid using wildcard permissions** `*` or `spellengine.*` because it can set some unwanted permissions, like `spellengine.notarget`. Only use the wildcards we document.
:::

| Permission | Default | Description |
|:----------:|:-------:|:------------|
| `spellengine.noreagents` | OPs, depending on `ops-ignore-reagents` in `general.yml`, which defaults to `true`. | Allows the player to cast without needing reagents (`cost`). |
| `spellengine.nocooldown` | OPs, depending on `ops-cooldowns` in `general.yml`, which defaults to `true`. | Allows casting without being affected by cooldowns. |
| `spellengine.nocasttime` | OPs, depending on `ops-cast-times` in `general.yml`, which defaults to `true`. | Allows casting without being affected by cast times. |
| `spellengine.notarget` | `false` | Prevents being targeted by any targeted spells. |
| `spellengine.silent` | `false` | Prevents cast messages from being broadcast to players (e.g. `str-cast-self`, `str-cast-others`, etc.) |
| `spellengine.update` | OPs | Shows that a newer SpellEngine release is available, when [`update-checker`](/SpellEngine/general-configuration/) finds one and when joining. |



## Advanced Permissions:

| Permission | Default | Description |
|:----------:|:-------:|:------------|
| `spellengine.advanced.list` | `false` | Documented in [`ListSpell`](/SpellEngine/listspell/#description). |
| `spellengine.advanced.forget` | `false` | Documented in [`ForgetSpell`](/SpellEngine/forgetspell/#description). |
| `spellengine.advanced.scroll` | `false` | Unused |
| `spellengine.advanced.*` | OPs, depending on `default-all-perms-false` in `general.yml` being `false`, which it is by default. | All three permissions **from above** will added by this parent permission. |
| `spellengine.advanced.spellbook` | `false` | Documented in [`SpellbookSpell`](/SpellEngine/spellbookspell/#description). |
| `spellengine.advanced.imbue` | `false` | Documented in [`ImbueSpell`](/SpellEngine/imbuespell/#description). |
| `spellengine.advanced.` + (`EnderchestSpell` name) | `false` | Documented in [`EnderchestSpell`](/SpellEngine/enderchestspell/#description). |
| `spellengine.advanced.` + (`RecallSpell` name) | `false` | Documented in [`RecallSpell`](/SpellEngine/recallspell/#description). |



## Spell Permissions:

When it comes to default spells, normal users do not know any spells when they first log in, other than `help` and `list`, because they are configured with `always-granted: true`. OPs have all spells because `general.yml` generates with `ops-have-all-spells` set to `true`. These spells are lent, not saved: deopped players lose the ones they did not learn.

OPs may teach spells to other players using the `/c teach` command spell. They can also grant the spells using grant permissions (`tempgrant` or `grant`). Spells can also be configured to be auto-granted using `always-granted: true` or through [Helper Spells](/SpellEngine/spell-chaining/#helper-spells).

| Permission | Default | Description |
|:----------:|:-------:|:------------|
| <a id=grant></a> |  |  |
| `spellengine.grant.`+[`(permission-name)`](#spell-permission-name) | `false` | This permission automatically grants the spells to a player without them needing to learn it, even if they don't have the `learn` permission for it. However, it will only be granted once their spellbook is reloaded using the [`/se reload [player]`](/SpellEngine/commands/#se-reload) command or by re-logging. The spell will not be removed from their spellbook once the permission is removed either, as you will have to cast a [`ForgetSpell`](/SpellEngine/forgetspell/) on them instead. If all of your spells are granted this way, and none are taught, you can make the player forget all spells (`*`). |
| `spellengine.grant.*` | `false` | Gives the above permission for all spells. |
| <a id=tempgrant></a> |  |  |
| `spellengine.tempgrant.`+[`(permission-name)`](#spell-permission-name) | `false` | This permission is similar to the `grant` permission, however, the player's spell book does not need to be reloaded, nor do you need to make the player forget the spell, as the player is considered to own the spell while they have this permission for it. |
| `spellengine.tempgrant.*` | `false` | Gives the above permission for all spells. |
| <a id=learn></a> |  |  |
| `spellengine.learn.`+[`(permission-name)`](#spell-permission-name) | [Spell Default](#spell-default) | Players with this permission are allowed to learn the associated spells. |
| `spellengine.learn.*` | [Spell Default](#spell-default) | Gives the above permission for all spells. |
| <a id=cast></a> |  |  |
| `spellengine.cast.`+[`(permission-name)`](#spell-permission-name) | [Spell Default](#spell-default) | Players with this permission are allowed to cast the associated spells. |
| `spellengine.cast.*` | [Spell Default](#spell-default) | Gives the above permission for all spells. |
| <a id=teach></a> |  |  |
| `spellengine.teach.`+[`(permission-name)`](#spell-permission-name) | [Spell Default](#spell-default) | Players with this permission are allowed to teach the associated spells to other players. They will need to learn a [`TeachSpell`](/SpellEngine/teachspell/) in order to utilise it. |
| `spellengine.teach.*` | [Spell Default](#spell-default) | Gives the above permission for all spells. |


### Spell Permission Name:

Refers to a spell's `permission-name`, which defaults to the spell's internal name. Multiple spells can have the same `permission-name`, meaning one permission could control multiple spells.


### Spell Default:

Default permission value depends on `default-all-perms-false` in `general.yml` being `false`, which it is by default. This means that by default, all players are given said permission. You can optionally turn toggle that option off if you want to give out that permission for specific spells, but in most servers you don't need to change this.
