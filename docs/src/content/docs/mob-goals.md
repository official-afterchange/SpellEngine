---
title: "Mob Goals"
---

## Description:

Custom goals are removed from entities during server restart and sometimes during chunk unload (where the entity is). At the moment to have persistent goals you have to apply them along with a [`TagEntitySpell`](/SpellEngine/tagentityspell/), then on the [`spellengineloaded`](/SpellEngine/passive-listener-spellengine-loaded/) passive trigger target all entities with an [`AreaEffectSpell`](/SpellEngine/areaeffectspell/) with `ignore-radius`, filtering for entities with the applied tag, then re-apply the same goals with [`MobGoalEditSpell`](/SpellEngine/mobgoaleditspell/) or [`ApplyEntityDataSpell`](/SpellEngine/applyentitydataspell/).



## Configuration:

`remove-all` supports dynamic values through [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type |
|:-------|:------------|:----:|
| `remove-all` | Whether every goal of the mob is removed. | Boolean |
| `remove-types` | Removes the goals of these types. | List of [GoalType](https://jasperlorelai.eu/paperdocs/-/com/destroystokyo/paper/entity/ai/GoalType.html) |
| `remove-vanilla` | While you could use `remove` with the appropriate [namespaced key](https://minecraft.wiki/w/Resource_location) (`minecraft:...`), the key sometimes differs from the `VanillaGoal` field name. | List of [VanillaGoal](https://jasperlorelai.eu/paperdocs/-/com/destroystokyo/paper/entity/ai/VanillaGoal.html) |
| `remove` | `spellengine` is the default namespace if left unspecified. | List of [Namespaced Keys](https://minecraft.wiki/w/Resource_location) |
| `add` | Goals to add to the mob. | List of [Goal Data](#goal-data) |


### Goal Data:

| Option | Description | Type |
|:-------|:------------|:----:|
| `goal` | Required name of goal to add. | String |
| `priority` | Lower numbers run first. | Integer, `0` by default |
| `data` | Pass possibly required additional data to a goal. | Config section | 



## Example:

```yml
remove-all: true
add:
  - goal: path_to
    priority: 1
    data:
      position:
        x: "%var:meta_location_x%"
        y: "%var:meta_location_y%"
        z: "%var:meta_location_z%"
      distance-allowed: 10
```



## Built-in goals:

- You can add Vanilla mob goals by using the [Antigone plugin addon](https://jasperlorelai.eu/antigone).
- These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.


### `look_at_entity_type`:

Due to default values, `data` in this goal is optional.

| Option | Type | Default |
|:-------|:----:|:-------:|
| `range` | Float | `10` |
| `chance` | Float in interval `[0, 100]` | `100` |
| `only-horizontal` | Boolean | `false` |
| `type` | [Entity Type](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/EntityType.html) | `player` |


### `path_to`:

In this goal `data` is required because `position` is required.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `speed` | Walk speed. | Double | `1` |
| `position` | Position in the same world as the entity, hence a vector. | [Vector](/SpellEngine/other-data-types/#vector) |  |
| `distance-allowed` | Distance above which to activate the goal. | Double | `1` |
