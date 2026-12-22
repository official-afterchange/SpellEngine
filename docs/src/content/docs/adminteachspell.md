---
title: "AdminTeachSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/command/AdminTeachSpell.java)

```yml
spell-class: ".command.AdminTeachSpell"
```



## Description:

* The spell grants the targeted player the listed spells by permission nodes. It does not handle child nodes.
* This spell can only be cast from the console. It performs few safety checks as it is only meant to be fast for Admins.
* The cast command format should look like this: `c <internalSpellName> <targetPlayer> <node> <node> <...>`.



## Configuration:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `str-usage` | Sent when the player or the nodes are missing. | String | `"Usage: <player> <spell permission name> [spell permission name...]"` |
| `str-no-target` | Sent when the player is not online. `%player`: given name. | String | `"Player '%player' is not online."` |
| `str-no-spellbook` | Sent when the player's spellbook is not loaded. `%player`: player name. | String | `"The spellbook of '%player' is not loaded."` |
| `str-no-spells` | Sent when no spell matches the given nodes. | String | `"No spell matches the given permission names."` |
| `str-unknown-nodes` | Sent when some nodes match no spell. `%nodes`: those nodes. | String | `"No spell matches: %nodes"` |
| `str-complete` | Sent when the spells were taught. `%count`: number of spells, `%player`: player name. | String | `"Taught %count spell(s) to %player."` |
