---
title: "Valid Target List"
---

## Mixed:
With this version, you can use either the [string-based](#string-based) or [list-based](#list-based) target lists.

## String based:
This version should contain [target elements](#target-elements) separated by a comma in a string/text form.
```yml
can-target: element1,element2,element3
```

## List based:
This version should contain [target elements](#target-elements) in a YAML string list.
```yml
can-target:
    - element1
    - element2
    - element3
# same as
can-target: [element1,element2,element3]
```

## Target elements:
- `self` or `caster`
- `player` or `players`
- `invisible` or `invisibles`
- `nonplayer` or `nonplayers`
- `monster` or `monsters`
- `animal` or `animals`
- `mount` or `mounts`
- `rider`, `riders`, `passenger` or `passengers`
- `castermount` or `selfmount`
- `casterpassenger` or `selfpassenger`
- `entitytarget` or `mobtarget`
- `markerstand`, `markerstands`, `markerarmorstand`, or `markerarmorstands`
- [Entity Type](/SpellEngine/registry/#entity-type)
- [Entity Type Tags](/SpellEngine/registry/#entity-tags) - Must start with `#` (e.g. `#undead`).
- [Game Mode](https://jasperlorelai.eu/paperdocs/-/org/bukkit/GameMode.html) - When listed, players in that game mode will be valid targets for these spells. This does not change the behaviour of the `player`/`players` options, which still only allow players in adventure and survival.
