---
title: "Commands"
---

[Source code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/commands/)

## Command List:

| Command<br/><sub><code>&lt;&gt;</code> - required</sub><br/><sub><code>[]</code> - optional</sub> | Description | Permissions (Default) |
|:-------------------------------------------------------------------------------------------------:|:------------|:---------------------:|
| <a id=se-help></a> |  |  |
| `/se help [command]` | Displays command help or the list of existing commands. | `spellengine.command.help` (Everyone) |
| <a id=se-reload></a> |  |
| `/se reload [player]` | Reloads SpellEngine. If a player is specified, then it reloads their spellbook. | `spellengine.command.reload` (OP)<br/>`spellengine.command.reload.spellbook` (OP) |
| <a id=se-validate></a> |  |  |
| `/se validate` | Checks the configuration files without reloading SpellEngine: lists the broken files, the spells that would not load, the unknown spells, modifiers, triggers and options, and the deprecated features. The spells in use keep running. In game, the chat shows the first 10 lines and the console all of them. | `spellengine.command.validate` (OP) |
| <a id=se-reloadeffectlib></a> |  |  |
| `/se reloadeffectlib` | Reloads EffectLib, the shaded version inside SpellEngine. | `spellengine.command.reload.effectlib` (OP) |
| <a id=se-storage-migrate></a> |  |  |
| `/se storage migrate <txt\|sqlite\|mysql>` | Copies every spellbook of that [storage type](/SpellEngine/general-configuration/#storage) (with its settings in `general.yml`) into the storage in use. Spellbooks are merged: one the storage in use already has keeps its spells and gets the ones it lacks, so running it twice changes nothing. The other storage is only read. Online players get the copied spells at once. | `spellengine.command.storage.migrate` (OP) |
| <a id=se-taskinfo></a> |  |  |
| `/se taskinfo` | Displays information about how many SpellEngine and EffectLib Bukkit tasks are active. This is helpful for monitoring performance. | `spellengine.command.taskinfo` (OP) |
| <a id=se-resetcd></a> |  |  |
| `/se resetcd [player] [spell]` | Reset cooldown:<br/>- `player` can be `*` to refer to all online players.<br/>- `spell` can be `*` to refer to all spells. | `spellengine.command.resetcd` (OP) |
| <a id=se-mana-show></a> |  |  |
| `/se mana show`<br/>Alias: `/mana` | Display your mana. | `spellengine.command.mana.show` (OP) |
| <a id=se-mana-reset></a> |  |  |
| `/se mana reset [player]` | Reset mana of yourself or another player. | `spellengine.command.mana.reset` (OP) |
| <a id=se-mana-setmax></a> |  |  |
| `/se mana setmax [player] <amount>` | Set the max mana of yourself or another player. | `spellengine.command.mana.setmax` (OP) |
| <a id=se-mana-add></a> |  |  |
| `/se mana add [player] <amount>` | Add mana to yourself or another player. | `spellengine.command.mana.add` (OP) |
| <a id=se-mana-set></a> |  |  |
| `/se mana set [player] <amount>` | Set your or another player's mana to a new value. | `spellengine.command.mana.set` (OP) |
| <a id=se-mana-updaterank></a> |  |  |
| `/se mana updaterank [player]` | Update your or another player's mana rank if it does not match the targets's [mana rank permissions](/SpellEngine/permissions/#mana-ranks). | `spellengine.command.mana.updaterank` (OP) |
| <a id=se-variable-show></a> |  |  |
| `/se variable show <variable> [player]` | Display value of a variable. | `spellengine.command.variable.show` (OP) |
| <a id=se-variable-modify></a> |  |  |
| `/se variable modify <variable> <player> <varMod>` | Modify a variable's value. | `spellengine.command.variable.modify` (OP) |
| <a id=se-magicitem></a> |  |  |
| `/se magicitem <player> <magicItem> [amount] --drop-leftover` | Give players Magic Items. | `spellengine.command.magicitem` (OP) |
| <a id=se-util-listgoals></a> |  |  |
| `/se util listgoals [uuid]` | List a Mob's goals. | `spellengine.command.util.listgoals` (OP) |
| <a id=se-profile></a> |  |  |
| `/se profile <start\|stop\|report>` | Measure how long spells, event handlers and passive tick triggers take. `start` starts measuring from zero, `stop` stops measuring and keeps what was measured. `report` shows the 10 longest entries in chat, with the average time per tick (a tick lasts 50 ms), saves the full report to `profiling_report_<time>.txt` in the plugin folder (if anything was measured), then starts again from zero. | `spellengine.command.profilereport` (OP) |
| <a id=se-profilereport></a> |  |  |
| `/se profilereport` | Same as `/se profile report`. | `spellengine.command.profilereport` (OP) |
| <a id=se-debug></a> |  |  |
| `/se debug [level]` | Toggle SpellEngine debug mode. Optionally provide a debug level. | `spellengine.command.debug` (OP) |
| <a id=se-cast-self></a> |  |  |
| <code>/se cast self \<spell\> [-p](#power-parameter) [spellArgs]</code><br/>Alias: `/cast` & `/c` | Cast a spell. | `spellengine.command.cast.self` (Everyone)<br>`spellengine.command.cast.self.helper` (OP) - to be able to cast helper spells |
| <a id=se-cast-as></a> |  |  |
| <code>/se cast as \<player/UUID\> \<spell\> [-p](#power-parameter) [spellArgs]</code> | Force a player to cast a spell. | `spellengine.command.cast.as` (OP) |
| <a id=se-cast-on></a> |  |  |
| <code>/se cast on \<player/UUID\> \<spell\> [-p](#power-parameter) [spellArgs]</code> | Cast a spell on an entity. | `spellengine.command.cast.on` (OP) |
| <a id=se-cast-at></a> |  |  |
| `/se cast at <spell> <world> <x> <y> <z> [pitch] [yaw]`<br/><br/>Additional arguments are:<br/><code>[-p](#power-parameter) [spellArgs]</code> | Cast a spell at a location. | `spellengine.command.cast.at` (OP) |



## Power parameter:

- With this parameter you can define spell power the spell is cast with.
- Access to the power parameter can be toggled using the `spellengine.command.cast.power` permission (given to OPs only by default).
- You define it as a "flag":
  - `--power <power>` or `-p <power>` (e.g. `--power 1.5`)
