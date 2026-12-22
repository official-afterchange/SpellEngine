---
title: "Entity Data"
---

## Description:

Entity data is a configuration section with data needed to summon an entity.



## Other Versions:





## Base Entity:

All options aren't forced to be constants but may be expressions instead - [functions](/SpellEngine/expression/#function) for numeric [string](/SpellEngine/expression/#string) for other types that should be evaluated into the appropriate type.

| Option | Description |
|:-------|:------------|
| `entity` | String with a case insensitive [Entity Type](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/EntityType.html). |
| `relative-offset` | [Vector](/SpellEngine/other-data-types/#vector) |
| `glowing` | Boolean |
| `visible-by-default` | Boolean |
| `custom-name-visible` | Boolean |
| `gravity` | Boolean |
| `silent` | Boolean |
| `no-physics` | Boolean |
| `persistent` | Boolean |
| `invulnerable` | Boolean |
| `visual-fire` | `true`, `false`, or `not_set` |
| `fire-ticks` | Integer |
| `freeze-ticks` | Integer |
| `velocity` | [Vector](/SpellEngine/other-data-types/#vector) |
| `pose` | [Pose](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Pose.html) |
| `pose-fixed` | Boolean,`false` by default |
| `yaw` | [Angle](/SpellEngine/other-data-types/#angle), `~0` by default. |
| `pitch` | [Angle](/SpellEngine/other-data-types/#angle), `~0` by default. |
| `scoreboard-tags` | Can be a list of [string expressions](/SpellEngine/expression/#string) of tags to add. Alternatively, it can be a configuration section with a `clear` boolean flag, and `add`/`remove` lists of [string expression](/SpellEngine/expression/#string) tags to modify the entity with. |
| `passengers` | List of [Entity Data](/SpellEngine/entity-data/) |
| `delayed-entity-data` | [Delayed Modification](#delayed-modification) List |



## Delayed Modification:

A list of delayed modifications to the initial entity data. Each entry in the list has the following options:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `entity-data` | Entity Data to be applied. | Config |  |
| `interval` | If greater than `0`, specifies the interval in ticks between applications of `entity-data`. | Long (Int) | `0` |
| `iterations` | If greater than `0`, specifies how many times the effect will appear | Long (Int) | `0` |
| `delay` | Specifies a delay in ticks before `entity-data` is first applied. | Long (Int) | `1` |

Note: if `iterations <= 0` and `interval <= 0`, the entry will only be applied once.


### Example:

```yml
Item-Display-Example-TMulti:
    spell-class: ".TargetedMultiSpell"
    spells:
      - Item-Display-Example
        
Item-Display-Example: 
    spell-class: ".targeted.DummySpell"
    effects:
      - position: target
        effect: entity
        entity:
          entity: item_display
          item: golden_sword
          glowing: false
          silent: true
          gravity: true
          visible-by-default: true
          scoreboard-tags: ""
          iterations: 1
          duration: 20
          velocity: 0,0,0
          relative-offset: 0,2,0
          billboard: none
          transformation:
            left-rotation: "0,0,0,1"
            right-rotation: "0,0,0,1"
            translation: "0,0,0"
            scale: "1,1,1"                  
          delayed-entity-data:
            - delay: 5
              interval: 1
              iterations: 1
              entity-data:
                item: iron_sword
            - delay: 10
              interval: 1
              iterations: 1
              entity-data:
                item: diamond_sword
```



## ItemStack Option:

[Vanilla item format](https://minecraft.wiki/w/Argument_types#item_stack) or [Magic Item String](/SpellEngine/magic-item-string/) (supports [string expressions](/SpellEngine/expression/#string))



## Entity-Specific Configuration:

Note that [Display Entities](#display-entities) are documented separately.

<!-- Living Entity -->
<details>
<summary>
  <h3 id="living-entity"><a href="https://jasperlorelai.eu/paperdocs/org.bukkit.entity/org/bukkit/entity/class-use/LivingEntity.html">Living Entity</a></h3>
</summary>

| Option | Description |
|--------|-------------|
| `ai` | Boolean |
| `can-pickup-items` | Boolean |
| `max-health` | Double |
| `potion-effects` | [Potion Effect List](/SpellEngine/potion-effect-list/) |
| `equipment` | [Equipment Config](#equipment-config) |

### Equipment Config:

Items defined in the [ItemStack](#itemstack-option) format:
- `main-hand`
- `off-hand`
- `helmet`
- `chestplate`
- `leggings`
- `boots`

</details>



<!-- Mob -->
<details>
<summary>
  <h3 id="mob"><a href="https://jasperlorelai.eu/paperdocs/org.bukkit.entity/org/bukkit/entity/class-use/Mob.html">Mob</a></h3>
</summary>

| Option | Description |
|--------|-------------|
| `aware` | Boolean |
| `equipment` | Config section containing either of the [drop-chance options](#drop-chance-options) for the respective equipment slots or `body` [Magic Item String](/SpellEngine/magic-item-string/) option. |
| `mob-goals` | Config section containing [Mob Goals](/SpellEngine/mob-goals/) configuration. Note that through Entity Data, the following options support expressions too: `remove-types`, `remove-vanilla`, `remove`. |


### Drop-Chance Options:

- Sets the `float` drop chance of the specified slot's item.
    * Chance of `0` will never drop.
    * Chance of `1` will always drop if killed by a player.
    * Chance greater than `1` will always drop if killed by anything.
- Options:
    * `main-hand-drop-chance`
    * `off-hand-drop-chance`
    * `helmet-drop-chance`
    * `chestplate-drop-chance`
    * `leggings-drop-chance`
    * `boots-drop-chance`
    * `body-drop-chance`

</details>



<!-- Abstract Horse -->
<details>
<summary>
  <h3 id="abstract-horse"><a href="https://jasperlorelai.eu/paperdocs/org.bukkit.entity/org/bukkit/entity/class-use/AbstractHorse.html">Abstract Horse</a></h3>
</summary>

| Option | Description | Default |
|--------|-------------|---------|
| `saddled` | Boolean | `false` |
</details>



<!-- Abstract Skeleton -->
<details>
<summary>
  <h3 id="abstract-skeleton"><a href="https://jasperlorelai.eu/paperdocs/org.bukkit.entity/org/bukkit/entity/class-use/AbstractSkeleton.html">Abstract Skeleton</a></h3>
</summary>

### `skeleton` section:

| Option | Description |
|:-------|:------------|
| `should-burn-in-day` | Boolean |
</details>



<!-- Ageable -->
<details>
<summary>
  <h3 id="ageable"><a href="https://jasperlorelai.eu/paperdocs/org.bukkit.entity/org/bukkit/entity/class-use/Ageable.html">Ageable</a></h3>
</summary>

| Option | Description |
|--------|-------------|
| `baby` | Boolean |
| `age` | Integer |
</details>



<!-- Attributable -->
<details>
<summary>
  <h3 id="attributable"><a href="https://jasperlorelai.eu/paperdocs/org.bukkit.entity/org/bukkit/attribute/class-use/Attributable.html">Attributable</a></h3>
</summary>

| Option | Description |
|--------|-------------|
| `attribute-modifiers` | [Attributes](/SpellEngine/attributes/) |
</details>



<!-- Damageable -->
<details>
<summary>
  <h3 id="damageable"><a href="https://jasperlorelai.eu/paperdocs/org.bukkit.entity/org/bukkit/entity/class-use/Damageable.html">Damageable</a></h3>
</summary>

| Option | Description |
|--------|-------------|
| `health` | Double |
</details>



<!-- Frictional -->
<details>
<summary>
  <h3 id="frictional"><a href="https://jasperlorelai.eu/paperdocs/org.bukkit.entity/io/papermc/paper/entity/class-use/Frictional.html">Frictional</a></h3>
</summary>

| Option | Description |
|:-------|:------------|
| `friction-state` | `true`, `false`, or `not_set` |
</details>



<!-- Nameable -->
<details>
<summary>
  <h3 id="nameable"><a href="https://jasperlorelai.eu/paperdocs/org.bukkit.entity/org/bukkit/class-use/Nameable.html">Nameable</a></h3>
</summary>

| Option | Description |
|--------|-------------|
| `custom-name` | [Rich Text](/SpellEngine/expression/#rich-text) |
</details>



<!-- Tameable -->
<details>
<summary>
  <h3 id="tameable"><a href="https://jasperlorelai.eu/paperdocs/org.bukkit.entity/org/bukkit/entity/class-use/Tameable.html">Tameable</a></h3>
</summary>

| Option | Description |
|:-------|:------------|
| `tamed` | Boolean |
| `tamed-owner` | Boolean option which sets the entity as `tamed` and sets the [Recipient](/SpellEngine/expression/#recipient) as the tamer. |
</details>



<!-- Chested "Horse" -->
<details>
<summary>
  <h3 id="chested-horse"><a href="https://jasperlorelai.eu/paperdocs/org.bukkit.entity/org/bukkit/entity/class-use/ChestedHorse.html">Chested "Horse"</a></h3>
</summary>

| Option | Description | Default |
|--------|-------------|---------|
| `chested` | Boolean | `false` |
</details>



<!-- Collar Colorable -->
<details>
<summary>
  <h3 id="collar-colorable"><a href="https://jasperlorelai.eu/paperdocs/org.bukkit.entity/io/papermc/paper/entity/class-use/CollarColorable.html">Collar Colorable</a></h3>
</summary>

| Option | Description |
|:------:|:-----------:|
| `collar-color` | [Dye Color](https://jasperlorelai.eu/paperdocs/-/org/bukkit/DyeColor.html) |
</details>



<!-- Steerable -->
<details>
<summary>
  <h3 id="steerable"><a href="https://jasperlorelai.eu/paperdocs/org.bukkit.entity/org/bukkit/entity/class-use/Steerable.html">Steerable</a></h3>
</summary>

| Option | Description | Default |
|--------|-------------|---------|
| `saddled` | Boolean | `false` |
</details>



<details>
<summary><h3 id="item"><code>item</code></h3></summary>

### `item` section:

| Option | Description |
|:-------|:------------|
| `dropped-item`  | [ItemStack](#itemstack-option) |
| `will-age` | Boolean |
| `pickup-delay` | Integer |
| `can-mob-pickup` | Boolean |
| `can-player-pickup` | Boolean |


### Base section:

Old option names/paths for backward support.

| Option | Description |
|:-------|:------------|
| `dropped-item` or `material` | [ItemStack](#itemstack-option) |
| `will-age` | Boolean |
| `pickup-delay` | Integer |
| `can-mob-pickup` | Boolean |
| `can-player-pickup` | Boolean |
</details>



<details>
<summary><h3 id="fallingblock"><code>falling_block</code></h3></summary>

### `falling-block` section:

| Option | Description |
|:-------|:------------|
| `block` | [Block Data](/SpellEngine/other-data-types/#block-data) |
| `cancel-drop` | Boolean |
| `hurt-entities` | Boolean |
| `damage-per-block` | Float |
| `max-damage` | Integer |


### Base section:

Old option names/paths for backward support.

| Option | Description |
|:-------|:------------|
| `falling-block` or `material` | [Block Data](/SpellEngine/other-data-types/#block-data) |
</details>



<details>
<summary><h3 id="armorstand"><code>armor_stand</code></h3></summary>

### `armor-stand` section:

| Option | Description |
|:-------|:------------|
|  | **Options below are supported here.** |
| `disable-slots` | Bool or a list of [EquipmentSlot](https://jasperlorelai.eu/paperdocs/-/org/bukkit/inventory/EquipmentSlot.html) |  |
| `equipment-locks` | List of configuration sections with options `slot` ([EquipmentSlot](https://jasperlorelai.eu/paperdocs/-/org/bukkit/inventory/EquipmentSlot.html)) and `lock` ([LockType](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/ArmorStand.LockType.html)) |


### Base section:

Use these options in the `armor-stand` section. They are supported in the base section for backwards support.

| Option | Description | Default |
|:-------|:------------|:--------|
| `small` | Boolean | `false` |
| `has-arms` | Boolean | `true` |
| `marker` | Boolean | `false` |
| `visible` | Boolean | `true` |
| `has-base-plate` | Boolean | `true` |
| `head-angle` | [Vector](/SpellEngine/other-data-types/#vector) |  |
| `body-angle` | [Vector](/SpellEngine/other-data-types/#vector) |  |
| `left-arm-angle` | [Vector](/SpellEngine/other-data-types/#vector) |  |
| `right-arm-angle` | [Vector](/SpellEngine/other-data-types/#vector) |  |
| `left-leg-angle` | [Vector](/SpellEngine/other-data-types/#vector) |  |
| `right-leg-angle` | [Vector](/SpellEngine/other-data-types/#vector) |  |
</details>



<details>
<summary><h3 id="coppergolem"><code>copper_golem</code></h3></summary>

### `copper-golem` section:

| Option | Description |
|:-------|:------------|
| `weathering-state` | [WeatheringCopperState](https://jasperlorelai.eu/paperdocs/-/io/papermc/paper/world/WeatheringCopperState.html) |
| `golem-state` | [Copper Golem State](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/CopperGolem.State.html) |
| `oxidizing` | Can be:<br/>- `unset` - oxidation happens naturally<br/>- `waxed` - oxidation is disabled<br/>- **Long** number of ticks until the next weathering state |
</details>



<details>
<summary><h3 id="cow"><code>cow</code></h3></summary>

### `cow` section:

| Option | Description |
|:-------|:------------|
| `variant` | [Cow Variant](/SpellEngine/registry/#cow-variants) |
| `sound-variant` | [Cow Sound Variant](/SpellEngine/registry/#cow-sound-variants) |
</details>



<details>
<summary><h3 id="creeper"><code>creeper</code></h3></summary>

| Option | Description | Default |
|--------|-------------|---------|
| `powered` | Boolean | `false` |
</details>



<details>
<summary><h3 id="mannequin"><code>mannequin</code></h3></summary>

### `mannequin` section:

| Option | Description | Type |
|:-------|:------------|:----:|
| `immovable` | Whether the mannequin cannot be pushed. | Boolean |
| `description` | Defaults to `null` instead of the vanilla "NPC" text (`</lang:entity.minecraft.mannequin.label>` component) to avoid nameplate shifting when `custom-name` is used and visible. | [Rich Text](/SpellEngine/expression/#rich-text) |
| `main-hand` | Which hand is the mannequin's main hand. | [MainHand](https://jasperlorelai.eu/paperdocs/-/org/bukkit/inventory/MainHand.html) |
| `skin-parts` |  Config section with boolean toggles for `cape`, `jacket`, `left-sleeve`, `right-sleeve`, `left-pants`, `right-pants`, and `hats`. | Config section |
| `profile` | Skin of the mannequin. | [Profile](#mannequin-profile) config section |


#### `mannequin` profile:

If the texture fields are used, they will override the profile fields. Otherwise, `name` or `uuid` will be used to resolve the Player profile from Mojang servers. If no profile is resolved, a random default skin will be used.

| Option | Description | Type |
|:-------|:------------|:----:|
| `name` | Name of the player whose skin is used. | String |
| `uuid` | UUID of the player whose skin is used. | UUID formatted String |
| `body`, `cape`, or `elytra` | Path to a `textures` folder in a resourcepack. | [Namespaced Key](https://minecraft.wiki/w/Resource_location) |
| `model` | Arm width of the skin: `classic` or `slim`. | [SkinModel](https://jasperlorelai.eu/paperdocs/-/org/bukkit/profile/PlayerTextures.SkinModel.html) |

</details>



<details>
<summary><h3 id="slime"><code>slime</code></h3></summary>

### `slime` section:

| Option | Description | Default |
|:-------|:------------|:-------:|
| `size` | Integer | `0` |


### Base section:

Old option names/paths for backward support.

| Option | Description | Default |
|:-------|:------------|:-------:|
| `size` | Integer | `0` |
</details>



<details>
<summary><h3 id="enderman"><code>enderman</code></h3></summary>

| Option | Description |
|--------|-------------|
| `carried-block` (old `material`) | [Block Data](/SpellEngine/other-data-types/#block-data) |
</details>



<details>
<summary><h3 id="shulker"><code>shulker</code></h3></summary>

### `shulker` section:

| Option | Description |
|:-------|:------------|
| `color` | [DyeColor](https://jasperlorelai.eu/paperdocs/-/org/bukkit/DyeColor.html) |
| `attach-face` | [Block Face](https://jasperlorelai.eu/paperdocs/-/org/bukkit/block/BlockFace.html) - Only cartesian block faces are allowed (N, E, S, W, up, and down) |
| `peek` | Float (`0.0` - `1.0`) |


### Base section:

Old option names/paths for backward support.

| Option | Description |
|:-------|:------------|
| `shulker-color` (old `color`) | [DyeColor](https://jasperlorelai.eu/paperdocs/-/org/bukkit/DyeColor.html) |
</details>



<!-- Sittable -->
<details>
<summary>
  <h3 id="sittable"><a href="https://jasperlorelai.eu/paperdocs/org.bukkit.entity/org/bukkit/entity/class-use/Sittable.html">Sittable</a></h3>
</summary>

| Option | Description |
|:-------|:------------|
| `sitting` | Boolean |
</details>



<details>
<summary><h3 id="sheep"><code>sheep</code></h3></summary>

### `sheep` section:

| Option | Description | Default |
|:-------|:------------|:-------:|
| `sheared` | Boolean | `false` |
| `color` | [DyeColor](https://jasperlorelai.eu/paperdocs/-/org/bukkit/DyeColor.html) |  |


### Base section:

Old option names/paths for backward support.

| Option | Description | Default |
|:-------|:------------|:-------:|
| `sheared` | Boolean | `false` |
| `sheep-color` (old `color`) | [DyeColor](https://jasperlorelai.eu/paperdocs/-/org/bukkit/DyeColor.html) |  |
</details>



<details>
<summary><h3 id="wolf"><code>wolf</code></h3></summary>

See [**Collar Colorable**](#collar-colorable).

### `wolf` section:

| Option | Description | Default |
|:-------|:------------|:-------:|
| `angry` | Boolean | `false` |
| `variant` | [Wolf Variant](/SpellEngine/registry/#wolf-variants) |  |


### Base section:

Old option names/paths for backward support.

| Option | Description | Default |
|:-------|:------------|:-------:|
| `angry` | Boolean | `false` |
| `color` | Old name for [**Collar Colorable** entities' `collar-color` option](#collar-colorable) |  |
| `wolf-variant` | [Wolf Variant](/SpellEngine/registry/#wolf-variants) |  |
</details>



<!-- Minecart -->
<details>
<summary>
  <h3 id="minecart"><a href="https://jasperlorelai.eu/paperdocs/org.bukkit.entity.minecart/org/bukkit/entity/class-use/Minecart.html">Minecart</a></h3>
</summary>

### `minecart` section:

| Option | Description |
|:-------|:------------|
| `max-speed` | Double |
| `slow-when-empty` | Boolean |
| `display-block-offset` | Integer |
| `display-block` | [Block Data](/SpellEngine/other-data-types/#block-data) |
| `command` | String, for `command_block_minecart`. |
</details>



<details>
<summary><h3 id="mushroomcow"><code>mushroom_cow</code></h3></summary>

| Option | Description |
|--------|-------------|
| `mooshroom-type` (old `type`) | [Variant](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/MushroomCow.Variant.html) |
</details>



<details>
<summary><h3 id="horse"><code>horse</code></h3></summary>

### `horse` section:

| Option | Description |
|:-------|:------------|
| `color` | [Horse Color](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Horse.Color.html) |  |
| `style` | [Horse Style](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Horse.Style.html) |  |


### Base section:

Old option names/paths for backward support.

| Option | Description | Default |
|:-------|:------------|:-------:|
| `horse-color` or `color` | [Horse Color](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Horse.Color.html) |  |
| `horse-style` or `style` | [Horse Style](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Horse.Style.html) |  |
</details>



<details>
<summary><h3 id="rabbit"><code>rabbit</code></h3></summary>

### `rabbit` section:

| Option | Description |
|:-------|:------------|
| `type` | [Rabbit Type](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Rabbit.Type.html) |


### Base section:

Old option names/paths for backward support.

| Option | Description |
|:-------|:------------|
| `rabbit-type` or `type` | [Rabbit Type](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Rabbit.Type.html) |
</details>



<!-- Raider -->
<details>
<summary>
  <h3 id="raider"><a href="https://jasperlorelai.eu/paperdocs/org.bukkit.entity/org/bukkit/entity/class-use/Raider.html">Raider</a></h3>
</summary>

### `raider` section:

| Option | Description |
|:-------|:------------|
| `patrol-leader` | Boolean |
| `can-join-raid` | Boolean |
| `celebrating` | Boolean |
</details>



<details>
<summary><h3 id="llama"><code>llama</code></h3></summary>

### `llama` section:

| Option | Description |
|:-------|:------------|
| `variant` | [Llama Color](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Llama.Color.html) |
| `decor` | [Material](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) |


### Base section:

Old option names/paths for backward support.

| Option | Description |
|:-------|:------------|
| `llama-variant` or `color` | [Llama Color](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Llama.Color.html) |
| `llama-decor` or `material` | Case insensitive [Material](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) as decor. |
</details>



<details>
<summary><h3 id="parrot"><code>parrot</code></h3></summary>

| Option | Description |
|--------|-------------|
| `parrot-variant` (old `type`) | [Variant](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Parrot.Variant.html) |
</details>



<details>
<summary><h3 id="villager"><code>villager</code></h3></summary>

### `villager` section:

| Option | Description |
|:-------|:------------|
| `type` | [Villager Type](/SpellEngine/registry/#villager-types) |
| `profession` (old `type`) | [Villager Profession](/SpellEngine/registry/#villager-professions) |


### Base section:

Old option names/paths for backward support.

| Option | Description |
|:-------|:------------|
| `villager-type` | [Villager Type](/SpellEngine/registry/#villager-types) |
| `villager-profession` (old `type`) | [Villager Profession](/SpellEngine/registry/#villager-professions) |
</details>



<details>
<summary><h3 id="vindicator"><code>vindicator</code></h3></summary>

### `vindicator` section:

| Option | Description |
|:-------|:------------|
| `johnny` | Boolean |
</details>



<details>
<summary><h3 id="phantom"><code>phantom</code></h3></summary>

### `phantom` section:

| Option | Description | Default |
|:-------|:------------|:-------:|
| `size` | Integer | `0` |
| `should-burn-in-day` | Boolean | `false` |


### Base section:

Old option names/paths for backward support.

| Option | Description | Default |
|:-------|:------------|:-------:|
| `size` | Integer | `0` |
| `should-burn-in-day` | Boolean | `false` |
</details>



<details>
<summary><h3 id="pig"><code>pig</code></h3></summary>

### `pig` section:

| Option | Description |
|:-------|:------------|
| `variant` | [Pig Variant](/SpellEngine/registry/#pig-variants) |
| `sound-variant` | [Pig Sound Variant](/SpellEngine/registry/#pig-sound-variants) |
</details>



<details>
<summary><h3 id="piglin"><code>piglin</code></h3></summary>

### `piglin` section:

| Option | Description |
|:-------|:------------|
| `can-hunt` | Boolean |
| `dancing` | Integer ticks |
</details>



<!-- Piglin Abstract -->
<details>
<summary>
  <h3 id="piglin-abstract"><a href="https://jasperlorelai.eu/paperdocs/org.bukkit.entity/org/bukkit/entity/class-use/PiglinAbstract.html">Piglin Abstract</a></h3>
</summary>

### `piglin` section:

| Option | Description |
|:-------|:------------|
| `immune-to-zombification` | Boolean |
</details>



<details>
<summary><h3 id="pufferfish"><code>pufferfish</code></h3></summary>

### `pufferfish` section:

| Option | Description | Default |
|:-------|:------------|:-------:|
| `puff-state` | Integer | `0` |


### Base section:

Old option names/paths for backward support.

| Option | Description | Default |
|:-------|:------------|:-------:|
| `size` | Integer | `0` |
</details>



<details>
<summary><h3 id="tropicalfish"><code>tropical_fish</code></h3></summary>

While its old `color`, `pattern-color` and `type` base options still work, they have been moved and renamed to be in a `tropical-fish` section.
| Option | Description |
|--------|-------------|
| `body-color` | [Color](https://jasperlorelai.eu/paperdocs/-/org/bukkit/DyeColor.html) |
| `pattern-color` | [Pattern Color](https://jasperlorelai.eu/paperdocs/-/org/bukkit/DyeColor.html) |
| `pattern` | [Pattern](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/TropicalFish.Pattern.html) |
```yml
entity: tropical_fish
tropical-fish:
  body-color:
  pattern:
  # . . .
```
</details>



<details>
<summary><h3 id="salmon"><code>salmon</code></h3></summary>

### `salmon` section:

| Option | Description |
|:-------|:------------|
| `variant` | [Salmon Variant](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Salmon.Variant.html) |
</details>



<details>
<summary><h3 id="cat"><code>cat</code></h3></summary>

### `cat` section:

| Option | Description |
|:-------|:------------|
| `variant` | [Cat Variant](/SpellEngine/registry/#cat-variants) |
| `sound-variant` | [Cat Sound Variant](/SpellEngine/registry/#cat-sound-variants) |


### Base section:

Old option names/paths for backward support.

| Option | Description |
|:-------|:------------|
| `cat-variant` or `type` | [Cat Variant](/SpellEngine/registry/#cat-variants) |
</details>



<details>
<summary><h3 id="chicken"><code>chicken</code></h3></summary>

### `chicken` section:

| Option | Description |
|:-------|:------------|
| `variant` | [Chicken Variant](/SpellEngine/registry/#chicken-variants) |
| `sound-variant` | [Chicken Sound Variant](/SpellEngine/registry/#chicken-sound-variants) |
</details>



<details>
<summary><h3 id="panda"><code>panda</code></h3></summary>

### `panda` section:

| Option | Description |
|:-------|:------------|
| `main-gene` | [Panda Gene](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Panda.Gene.html) |
| `hidden-gene` | [Panda Gene](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Panda.Gene.html) |


### Base section:

Old option names/paths for backward support.

| Option | Description |
|:-------|:------------|
| `main-gene` | [Panda Gene](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Panda.Gene.html) |
| `hidden-gene` | [Panda Gene](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Panda.Gene.html) |
</details>



<details>
<summary><h3 id="fox"><code>fox</code></h3></summary>

| Option | Description |
|--------|-------------|
| `fox-type` (old `type`) | [Fox Type](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Fox.Type.html) |
</details>



<details>
<summary><h3 id="axolotl"><code>axolotl</code></h3></summary>

### `axolotl` section:

| Option | Description |
|:-------|:------------|
| `variant` | [Variant](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Axolotl.Variant.html) |


### Base section:

Old option names/paths for backward support.

| Option | Description |
|:-------|:------------|
| `axolotl-variant` or `type` | [Variant](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Axolotl.Variant.html) |
</details>



<details>
<summary><h3 id="frog"><code>frog</code></h3></summary>

### `frog` section:

| Option | Description |
|:-------|:------------|
| `variant` | [Frog Variant](/SpellEngine/registry/#frog-variants) |


### Base section:

Old option names/paths for backward support.

| Option | Description |
|:-------|:------------|
| `frog-variant` or `type` | [Frog Variant](/SpellEngine/registry/#frog-variants) |
</details>



<details>
<summary><h3 id="goat"><code>goat</code></h3></summary>

### `goat` section:

| Option | Description |
|:-------|:------------|
| `has-left-horn` | Boolean |
| `has-right-horn` | Boolean |
| `screaming` | Boolean |
</details>



<details>
<summary><h3 id="hoglin"><code>hoglin</code></h3></summary>

### `hoglin` section:

| Option | Description |
|:-------|:------------|
| `immune-to-zombification` | Boolean |
| `able-to-be-hunted` | Boolean |
</details>



<details>
<summary><h3 id="interaction"><code>interaction</code></h3></summary>

### `interaction` section:

| Option | Description |
|:-------|:------------|
| `height` | Float |
| `width` | Float |
| `responsive` | Sets if this interaction entity should trigger a response when interacted with. | Boolean |


### Base section:

Old option names/paths for backward support.

| Option | Description |
|:-------|:------------|
| `interaction-height` | Float |
| `interaction-width` | Float |
| `responsive` | Sets if this interaction entity should trigger a response when interacted with. | Boolean |
</details>



<details>
<summary><h3 id="zombie"><code>zombie</code></h3></summary>

### `zombie` section:

| Option | Description | Default |
|:-------|:------------|:-------:|
| `should-burn-in-day` | Boolean | `false` |


### Base section:

Old option names/paths for backward support.

| Option | Description | Default |
|:-------|:------------|:-------:|
| `should-burn-in-day` | Boolean | `false` |
</details>



<details>
<summary><h3 id="zombienautilus"><code>zombie_nautilus</code></h3></summary>

### `zombie-nautilus` section:

| Option | Description |
|:-------|:------------|
| `variant` | [Zombie Nautilus Variant](/SpellEngine/registry/#zombie-nautilus-variants) |
</details>



<details>
<summary><h3 id="zombievillager"><code>zombie_villager</code></h3></summary>

### `zombie-villager` section:

| Option | Description |
|:-------|:------------|
| `type` | [Villager Type](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Villager.Type.html) |
| `profession` | [Villager Profession](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Villager.Profession.html) |
</details>



<details>
<summary><h3>
  <h1 id="display-entities">Display Entities</h1>
</h3></summary>

| Option | Description |
|--------|-------------|
| `transformation` | Config section with options from the [Transformation config](#transformation-config) below. |
| `teleport-duration` | Integer |
| `interpolation-duration` | Integer |
| `interpolation-delay` | Integer |
| `view-range` | Float |
| `shadow-radius` & `shadow-strength` | Float |
| `height` & `width` | Float |
| `billboard` | Can be [one of these](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Display.Billboard.html). |
| `glow-color-override` | [ARGB Color](/SpellEngine/other-data-types/#argb-color) |
| `brightness` | Config section with Integer options `block` & `sky`. |
| `spin` | Turns the display on itself without end. See [Display animations](#display-animations). Since `1.0-Beta-8.5`. |
| `animate-to` | Takes the display to another transformation over a duration. See [Display animations](#display-animations). Since `1.0-Beta-8.5`. |
| `frames` | Plays numbered items or blocks, like a flipbook. See [Display animations](#display-animations). Since `1.0-Beta-8.5`. |
| `pivot` | The point of the model that stays in place while the display turns or is scaled by `spin` and `animate-to`: a string `"x,y,z"`. Defaults to `0.5,0.5,0.5` (the center of the block) for a `block_display`, and `0,0,0` otherwise. Since `1.0-Beta-8.5`. |


### Transformation config:

Options left out keep their neutral value: no translation, no rotation and a scale of `1,1,1`. If an option is given but invalid, the whole transformation is ignored.

| Option | Description |
|--------|-------------|
| `left-rotation` | [Rotation config](#rotation-config). Defaults to no rotation. |
| `right-rotation` | [Rotation config](#rotation-config). Defaults to no rotation. |
| `translation` | A string `"x,y,z"` or a config section with those keys. Defaults to `0,0,0`. |
| `scale` | A string `"x,y,z"` or a config section with those keys. Defaults to `1,1,1`. |


#### Rotation config:

Either in:

* **Angle-axis form**: A config section with the following options.
  | Option | Description |
  |--------|-------------|
  | `angle` | Float [Radian](https://en.wikipedia.org/wiki/Radian) |
  | `axis` | [3D unit vector](https://en.wikipedia.org/wiki/Unit_vector); either a string `"x,y,z"` or a config section with those keys. |

* **Quaternion form**: Accepts a string `"x,y,z,w"`, a config section with those keys, or a list with 4 items.


### Display animations:

Since `1.0-Beta-8.5`. These options animate a display entity after it spawns, without writing each step in [`delayed-entity-data`](#delayed-modification). They can be combined: a display can spin while it shrinks and plays frames.

While the display turns or is scaled, its `pivot` stays in place: by default the center of the block of a `block_display`, so a cube centered with its `translation` keeps turning on itself.

#### `spin`:

Turns the display on itself, around its pivot, until it is removed. The server sends a new angle every `interval` ticks, and the client turns smoothly in between.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `speed` | Degrees per second. Negative turns the other way. | Float | `180` |
| `speed-variation` | A random amount up to this value is added to or taken from `speed`, for each display. | Float | `0` |
| `axis` | The axis to turn around: a string `"x,y,z"`. | Vector | `0,1,0` |
| `random-axis` | Whether each display turns around its own random axis, instead of `axis`. | Boolean | `false` |
| `interval` | Ticks between two angles sent to the client. It is shortened when the display would turn more than 170 degrees in one interval (the client would turn the other way). | Integer | `2` |

#### `animate-to`:

Takes the display from its `transformation` to another one, interpolated by the client. Parts left out keep their value.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `scale` | A number for the same scale on every axis, or a string `"x,y,z"`. | Vector |  |
| `translation` | A string `"x,y,z"`. When it is left out, the pivot stays in place; when it is given, it is used as is. | Vector |  |
| `left-rotation` | [Rotation config](#rotation-config). | Rotation |  |
| `right-rotation` | [Rotation config](#rotation-config). | Rotation |  |
| `duration` | Ticks to reach the target. | Integer | `10` |
| `delay` | Ticks before it starts (at least `1`, so that the client sees the starting transformation). | Integer | `0` |

#### `frames`:

Goes through numbered items (`item_display`) or blocks (`block_display`): `%frame%` in `item` or `block` is replaced by the frame's number. The first frame shows at once, and the display stays on the last one, unless `loop` is enabled.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `count` | Number of frames. | Integer |  |
| `start` | Number of the first frame. | Integer | `0` |
| `digits` | Pads the number with zeros to this many digits (`2`: `00`, `01`...). `0` does not pad. | Integer | `0` |
| `interval` | Ticks between two frames. | Integer | `1` |
| `delay` | Ticks before the first frame changes. | Integer | `0` |
| `loop` | Whether it starts again after the last frame. | Boolean | `false` |

Each frame is read once, when the spell loads: an invalid item or block is reported then.

#### Example:

```yml
effects:
    orb:
        position: projectile
        effect: entity
        entity:
            entity: block_display
            block: red_stained_glass
            transformation:
                translation: "-0.2,-0.2,-0.2"   # centers the cube
                scale: "0.4,0.4,0.4"
            spin:
                speed: 700
                speed-variation: 150
                random-axis: true
    trail:
        position: special
        effect: entity
        entity:
            entity: block_display
            block: red_stained_glass
            duration: 7
            transformation:
                translation: "-0.13,-0.13,-0.13"
                scale: "0.26,0.26,0.26"
            animate-to:
                scale: 0.02                       # shrinks around its center
                duration: 6
    impact:
        position: target
        effect: entity
        entity:
            entity: item_display
            duration: 17
            billboard: center
            item: 'paper[item_model="my_pack:fx/impact/f%frame%"]'
            frames:
                count: 16
                digits: 2                         # f00 ... f15, one per tick
```

When a display rides an entity through [`mount-entity`](/SpellEngine/spell-effects/#mount-options), the mount moves it: its `spin` and `animate-to` are not played, its `frames` are.


### Display Specific Options:

<details>
<summary><h3 id="blockdisplay"><code>block_display</code></h3></summary>

| Option | Description |
|--------|-------------|
| `block` | [Block Data](/SpellEngine/other-data-types/#block-data) |
</details>



<details>
<summary><h3 id="itemdisplay"><code>item_display</code></h3></summary>

| Option | Description |
|--------|-------------|
| `item` | [ItemStack](#itemstack-option) |
| `item-display-transform` | [Item Display Transform](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/ItemDisplay.ItemDisplayTransform.html) |
</details>



<details>
<summary><h3 id="textdisplay"><code>text_display</code></h3></summary>

| Option | Description |
|--------|-------------|
| `text` | [Rich Text](/SpellEngine/expression/#rich-text) |
| `line-width` | Integer |
| `background` | [ARGB Color](/SpellEngine/other-data-types/#argb-color) |
| `text-opacity` | Integer |
| `shadow` | Boolean |
| `see-through` | Boolean |
| `default-background` | Boolean |
| `alignment` | [Text Alignment](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/TextDisplay.TextAlignment.html) |
</details>

</details>
