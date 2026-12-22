---
title: "General Configuration"
---

## Configuration:

This section details the [`general.yml`](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/resources/general.yml) file and all the options within it.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `debug` | Turns on the debug feature. This will print out a lot of extra information in the console when using the plugin. | Boolean | `false` |
| `debug-null` | Defines if SpellEngine should debug null throwables. | Boolean | `true` |
| `debug-number-format` | Defines if SpellEngine should debug number formatting throwables. | Boolean | `true` |
| `debug-exceptions` | Defines if SpellEngine should debug other exceptions (illegal states, I/O and reflection errors, etc.). | Boolean | `true` |
| `debug-level` | This determines how much debug information should be printed. This is a scale of 1 to 4, with 1 being only the most basic debug info, and 4 being absolutely everything. | Integer | `3` |
| `tab-complete-internal-names` | Defines if commands should tab-complete internal names or not. | Boolean | `false` |
| `terminate-effectlib-instances` | Whether it should terminate all effectlib effect instances when the `effectlib-instance-limit` is reached, otherwise it just won't play further effectlib effects. | Boolean | `true` |
| `enable-error-logging` | This will turn on or off the error logging feature. While on, any errors that occur will generate a file in an errors folder. You may want to turn this off if you run into a spell generating errors at incredibly fast speeds, as it can cause a massive amount of error files to pile up if you don't take care of the issue fast. | Boolean | `true` |
| `warn-unknown-options` | After loading, lists the options written in the configuration files that SpellEngine never read, with the closest valid option when there is one (`spells.yml: unused option 'fireball.cooldwn' (did you mean 'cooldown'?)`). Such options have no effect: usually a typo, an option of another spell or effect type, or an option that only applies with another setting. Sections with `enabled: false` and spells that failed to load are not checked. | Boolean | `true` |
| `enable-logging` | Writes every spell learned, forgotten and cast to a `log-<timestamp>.txt` file in the plugin folder, with the player, location and outcome. | Boolean | `false` |
| `enable-profiling` | Starts the profiler when SpellEngine loads, to measure how long spells, event handlers and passive tick triggers take. It can also be started and stopped in game with [`/se profile`](/SpellEngine/commands/#se-profile). | Boolean | `false` |
| `update-checker` | One minute after the server starts, then every 12 hours, checks GitHub for a newer SpellEngine release. A newer one is written in the console and shown to players with `spellengine.update` (OPs by default) right away and when they join, with a link to download it. Nothing is downloaded or installed. A reload does not check again if the last check is less than an hour old. | Boolean | `true` |
| `error-log-limit` | The most error files kept in the errors folder: the oldest are deleted. `-1` or `0` keeps them all. An error repeated within a minute (same type, thrown from the same place) is logged and written once, then counted. | Integer | `100` |
| `text-color` | Legacy option, prefer `text-format`. The default color code for SpellEngine messages. Follows [Minecraft Color Codes](https://minecraft.wiki/w/Formatting_codes#Color_codes) but without the `§` symbol prefix. | String | `3` |
| `text-format` | The default formatting for SpellEngine messages, reyling on the passed `text` placeholder as the message. | [MiniMessage](https://docs.papermc.io/adventure/minimessage/format/) | ``<dark_aqua><text></dark_aqua>`` |
| `broadcast-range` | The default range in blocks that certain string messages in spells should broadcast, such as `str-cast-others`. | Integer | `20` |
| `effectlib-instance-limit` | It's the limit for effectlib effect instances. | Integer | `20000` |
| `ops-have-all-spells` | Whether opped players know every spell. The spells are lent, not saved in their spellbook: a player who is deopped no longer knows them on their next join or reload, except the ones they learned. | Boolean | `true` |
| `default-all-perms-false` | Whether to negate [spell permissions](/SpellEngine/permissions/#spell-permissions) (and [some "advanced" permissions](/SpellEngine/permissions/#advanced-permissions)) by default so that you can set which ones you'd like to have given to all players yourself. | Boolean | `false` |
| `ignore-grant-perms` | Defines if SpellEngine should ignore [`grant` permissions](/SpellEngine/permissions/#grant) while adding spells to player spellbooks and checking if a player's spellbook has a spell. | Boolean | `false` |
| `ignore-grant-perms-fake-value` | If `ignore-grant-perms` is `true`, this option being `true` means all spells are given to all players. If it's `false`, **which is recommended**, ops still respect `ops-have-all-spells`, but other players are not given spells by their [`grant` permissions](/SpellEngine/permissions/#grant). | Boolean | `true` |
| `ignore-cast-perms` | Defines if a player can cast a spell. | Boolean | `false` |
| `enable-tempgrant-perms` | Defines if [`tempgrant` permissions](/SpellEngine/permissions/#tempgrant) should be enabled or not. | Boolean | `true` |
| `separate-player-spells-per-world` | Whether to create separate spellbooks for a player per world. This would allow you to have different kinds of spell sets per world. | Boolean | `false` |
| `allow-cycle-to-no-spell` | The option to let players cycle to "no spell" on any bound item. | Boolean | `false` |
| `reverse-bow-cycle-buttons` | Defines, if cycling spells while holding a bow, should function with reverse buttons - left to cycle, right to cast. | Boolean | `true` |
| `cast-bound-bow-spells-from-offhand` | Disables casting triggered by shooting a bow in the offhand. | Boolean | `false` |
| `bow-cycle-spells-sneaking` | Defines if bows should cycle spells while the player is sneaking instead. | Boolean | `true` |
| `always-show-message-on-cycle` | The option to always show `str-spell-change` when cycling through spells. | Boolean | `false` |
| `only-cycle-to-castable-spells` | This option determines whether the player will be able to scroll through all spells bound to that item, or only the ones that they know. | Boolean | `true` |
| `spell-icon-slot` | Defines the slot where to display the spell icon on. | Integer | `-1` |
| `allow-cast-with-fist` | This allows players to bind things to their fists. | Boolean | `false` |
| `cast-with-left-click` | This option, if true, will force default casting to be done through left-clicking. | Boolean | `true` |
| `cast-with-right-click` | This option, if true, will force default casting to be done through right-clicking. | Boolean | `false` |
| `respect-item-cooldowns` | When `true`, an item with a cooldown (white hotbar overlay) cannot be used to cast or cycle spells. | Boolean | `false` |
| `cycle-spells-with-offhand-action` | Defines if SpellEngine should cycle spells with the offhand action instead. | Boolean | `false` |
| `ignore-default-bindings` | Whether to ignore all set cast-item options in spells. | Boolean | `false` |
| `check-world-pvp-flag` | Whether to check if PVP is enabled in a world before harming another player. | Boolean | `true` |
| `check-scoreboard-teams` | Defines if SpellEngine should check for scoreboard teams' friendly fire before looking for a target. | Boolean | `false` |
| `show-str-cost-on-missing-reagents` | Defines if SpellEngine should send info of missing reagents. | Boolean | `true` |
| `los-ray-size` | Determines the size of the ray used for checking the line of sight to entities when retrieving an entity target. | Double | `0.2` |
| `los-ignore-passable-blocks` | When `true`, passable blocks (blocks that do not have any colliding parts that stop movement) are ignored for entity/location targeting. For example, air and tall grass are passable. | Boolean | `true` |
| `los-fluid-collision-mode` | Determines whether or not fluids are collided with when retrieving entity/location targets. | [Fluid Collision Mode](https://jasperlorelai.eu/paperdocs/-/org/bukkit/FluidCollisionMode.html) | `always` |
| `los-transparent-blocks` | A list of blocks that count as "transparent" in line-of-sight dependent spells, such as targeted spells. It also determines whether beam and particle projectiles (among others) will go through the blocks listed. | String List | `[air, cave_air, void_air]` |
| `global-radius` | Global radius limit for all spells that support it. | Integer | `500` |
| `global-cooldown` | Cooldown, in milliseconds, affecting cast items. It can be disabled on spells with `ignore-global-cooldown` under [Spell Configuration](/SpellEngine/spell-configuration/). | Integer | `500` |
| `cast-on-animate` | Defines if SpellEngine cast items should activate on arm animation instead of real clicks. | Boolean | `false` |
| `use-exp-bar-as-cast-time-bar` | Whether to use the exp bar as a cast time bar. When waiting for a cast time to go through, the bar will slowly move from left to right as if being filled with exp. It will revert to its normal state after the spell has been cast. | Boolean | `true` |
| `cooldowns-persist-through-reload` | Whether to force cooldowns to remain as they were through a reload of the plugin. | Boolean | `true` |
| `entity-names` | [Documented below.](#entity-names) |  |  |
| `sound-on-cooldown` | Defines the sound to be played when a spell fails to be cast because of active cooldown. | String |  |
| `sound-missing-reagents` | Defines the sound to be played when a spell fails to be cast because of missing reagents. | String |  |
| `str-unknown-spell` | The string message sent if a player attempts to cast a spell they don't know. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You do not know a spell with that name."` |
| `str-spell-change` | The string message sent when a player switches between spells on a bound item. Additional placeholder `%s` can be used to return the spell's name. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You are now using the %s spell."` |
| `str-spell-change-empty` | The string message sent when the player switches to no spell at all. Requires `allow-cycle-to-no-spell` to be set to true. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You are no longer using a spell."` |
| `str-on-cooldown` | Additional placeholders:<br>- `%s`: Spell's name.<br>- `%c`: Spell's rounded cooldown. | [Rich Text](/SpellEngine/expression/#rich-text) | `"That spell is on cooldown (%c seconds remaining)."` |
| `str-missing-reagents` | The string message for when a player does not have the right reagents available to cast a spell. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You do not have the required reagents for that spell."` |
| `str-cant-cast` | The string message sent if a player is unable to cast a spell for some reason. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You can't cast that spell right now."` |
| `str-cant-bind` | The string message sent if a player is unable to bind a spell to the held item. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You cannot bind that spell to that item."` |
| `str-wrong-world` | The string message for when a player attempts to cast a spell that is not permitted in that world by the spell's config. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You cannot cast that spell here."` |
| `console-name` | The name to use for the console in any string arguments. | String | `"Admin"` |
| `buff-check-interval` | Defines the interval by which buff spells are checked if they should stop in [No Magic Zones](/SpellEngine/no-magic-zones/) or if they have expired. | Integer | `1` |
| `ops-ignore-reagents` | Whether to let opped players ignore all costs. | Boolean | `false` |
| `ops-ignore-cooldowns` | Whether to let opped players ignore all cooldowns. | Boolean | `false` |
| `ops-ignore-cast-times` | Whether to let opped players ignore all cast times. | Boolean | `false` |
| `hide-magic-items-tooltips` | Whether to hide the tooltips of magic items. | Boolean | `false` |
| `enable-dance-casting` | Defines if dance casting should be enabled. | Boolean | `true` |


### Storage:

The options below must be under a `storage` section. They set where player spellbooks (learned spells and custom cast items) are saved.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `type` | `txt` saves one file per player in `plugins/SpellEngine/spellbooks/`. `sqlite` saves to a single database file. `mysql` saves to a MySQL or MariaDB server, which lets several servers share spellbooks. An unknown value falls back to `txt`. | String | `txt` |
| `table-prefix` | Prefix of the database table name (`sqlite` and `mysql`). The table is named `<prefix>spellbooks`. Letters, digits and underscores only. | String | `spellengine_` |
| `sqlite.file` | Database file, relative to `plugins/SpellEngine/`. | String | `spellbooks.db` |
| `mysql.host` | Server address. | String | `localhost` |
| `mysql.port` | Server port. | Integer | `3306` |
| `mysql.database` | Database name. It must already exist; the table is created automatically. | String | `spellengine` |
| `mysql.username` | User name. | String | `spellengine` |
| `mysql.password` | Password. | String | `''` |
| `mysql.properties` | Extra [connection properties](https://dev.mysql.com/doc/connector-j/en/connector-j-reference-configuration-properties.html), such as `useSSL=false&serverTimezone=UTC`. | String | `''` |

Spellbooks are read and written off the main thread with every storage type, so a slow disk or database does not lag the server. A player's spellbook is read while they log in, so their spells are there as soon as they join. (When spellbooks are separated per world, or after `/se reload`, a database spellbook is read in the background and its spells appear a moment later.) If the database cannot be reached, the error is logged and that player's spellbook is not saved until it loads, so stored spells are never overwritten.

Changing `type` does not move existing spellbooks: after switching, run [`/se storage migrate <old type>`](/SpellEngine/commands/#se-storage-migrate) to copy them into the new storage. For example, to move from text files to MySQL: set `type: mysql`, fill in the `mysql` settings, run `/se reload`, then `/se storage migrate txt`.

```yaml
storage:
    type: mysql
    table-prefix: spellengine_
    mysql:
        host: db.example.com
        port: 3306
        database: minecraft
        username: spellengine
        password: secret
        properties: 'useSSL=false'
```


### Glow Spell Scoreboard Teams:

The options below must be under a `glow-spell-scoreboard-teams` section. They are [general scoreboard team options](https://minecraft.wiki/w/Scoreboard#Teams) that can affect client behaviour and apply to the scoreboard teams created by the [`GlowSpell`](/SpellEngine/glowspell/).

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `see-friendly-invisibles` | Whether players on the same team see each other when invisible. | Boolean | `false` |
| `name-tag-visibility` | May be `always`, `never`, `hideForOtherTeams`, or `hideForOwnTeam`. | String | `always` |
| `collision-rule` | May be `always`, `never`, `pushOtherTeams`, or `pushOwnTeam`. | String | `always` |


### Cast Item Configuration:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `ignore-cast-item-enchants` | If true, cast items will be used regardless of what enchantments are on them. If the cast-item is a stick, all sticks will work, even if they have enchantments on them. | Boolean | `true` |
| `ignore-cast-item-names` | Whether to ignore named cast items. If the cast-item is a stick, all sticks, regardless of their name, will work. If disabled, you can use colored names to differentiate cast items. | Boolean | `false` |
| `ignore-cast-item-amount` | Whether to ignore the number of cast items. | Boolean | `true` |
| `ignore-cast-item-name-colors` | Whether to ignore the name colors of cast items. | Boolean | `false` |
| `ignore-cast-item-breakability` | Whether to ignore the breakability of cast items. | Boolean | `true` |
| `ignore-cast-item-color` | Whether to ignore the color of cast items. | Boolean | `true` |
| `ignore-cast-item-potion-types` | Whether to ignore the potion types of cast items. | Boolean | `true` |
| `ignore-cast-item-title` | Whether to ignore the book title of cast items. | Boolean | `true` |
| `ignore-cast-item-author` | Whether to ignore the book author of cast items. | Boolean | `true` |
| `ignore-cast-item-lore` | Whether to ignore the lore of cast items. | Boolean | `true` |
| `ignore-cast-item-custom-model-data` | Whether to ignore the custom model data of cast items. | Boolean | `true` |
| `ignore-cast-item-item-model` | Whether to ignore the `item_model` component of cast items. | Boolean | `true` |
| `ignore-cast-item-durability` | A list of [Materials](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) to ignore durability on when looking at cast items. | String List | |


### Entity Names:

The section below is a list of `entity-names`. They are used in strings to represent the names of entities by default.
```yml
entity-names:
    zombie: an ugly zombie
    skeleton: a scary skeleton
    spider: a spider
    cavespider: a nasty little spider
    creeper: a creepy creeper
    slime: a slimy blob
    wolf: a wolf
    snow_golem: a snow golem
    villager: an innocent villager
    enderman: Mr. Enderman
    silverfish: a slimy silverfish
    ghast: a ghast
    pigzombie: a pig zombie
    blaze: a blaze
    lavaslime: a magma slime
    giant: the giant
    enderdragon: the ender dragon
    cow: a cow
    sheep: a sheep
    pig: a smelly pig
    chicken: a duck
    mushroomcow: a deformed cow
    squid: a slimy squid
    irongolem: a friendly iron golem
```
