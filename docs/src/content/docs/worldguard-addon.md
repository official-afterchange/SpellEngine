---
title: "WorldGuard Addon"
---

## Description:

**SpellEngineWorldGuard** (`SpellEngineWorldGuard-<version>.jar`) adds [WorldGuard](https://enginehub.org/worldguard) region flags to allow or block spells.

Since 2.0.0 it also provides the WorldGuard [conditions](/SpellEngine/modifiers/) ([`inregion`](/SpellEngine/condition-in-region/), [`worldguardbooleanflag`](/SpellEngine/condition-world-guard-boolean-flag/), [`worldguardmembership`](/SpellEngine/condition-world-guard-membership/), [`worldguardstateflag`](/SpellEngine/condition-world-guard-state-flag/)) and the [`worldguard` no-magic zone type](/SpellEngine/no-magic-zones/). Before 2.0.0 they were part of the main plugin.

It requires SpellEngine and WorldGuard. Its configuration is in `plugins/SpellEngineWorldGuard/config.yml`.

A blocked spell behaves like a spell cast in a [No Magic Zone](/SpellEngine/no-magic-zones/): it fails, no cooldown is applied and no reagents are taken.



## Flags:

Set them with `/rg flag <region> <flag> <value>`.

| Flag | Values | Description |
|:-----|:------:|:------------|
| `spellengine-cast` | `allow` / `deny` | `deny` blocks every spell in the region. |
| `spellengine-blocked-spells` | Spell list | Spells (internal names, comma-separated) that are blocked in the region, even if `spellengine-cast` is `allow`. |
| `spellengine-allowed-spells` | Spell list | Spells that stay allowed even if `spellengine-cast` is `deny`. |

Spell names are case-insensitive. `spellengine-blocked-spells` always takes priority over `spellengine-allowed-spells`.

Flags follow the usual WorldGuard rules: region priority, inheritance from parent regions and the `__global__` region.


### Examples:

```
/rg flag spawn spellengine-cast deny
/rg flag spawn spellengine-allowed-spells heal,teleport
/rg flag arena spellengine-blocked-spells meteor,explode
```



## Configuration:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `deny-message` | Message sent to the player when a spell is blocked. Empty for no message. `%spell` is replaced by the spell name. | [Rich Text](/SpellEngine/expression/#rich-text) | `"&cMagic is not allowed here."` |
| `message-cooldown` | Minimum delay in milliseconds between two messages for the same player. | Integer | `1000` |
| `block-targets-in-region` | Also blocks spells cast from outside when their target (entity or location) is in a region where the spell is blocked. | Boolean | `true` |



## Permissions:

| Permission | Default | Description |
|:-----------|:-------:|:------------|
| `spellengine.worldguard.bypass` | `false` | Ignores all the flags of this addon. |
