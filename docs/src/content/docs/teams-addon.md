---
title: "Teams Addon"
---

## Description:

**SpellEngineTeams** (`SpellEngineTeams-<version>.jar`) adds teams to SpellEngine spells. Harmful spells spare teammates and allied teams, beneficial spells skip enemies, and spells can check teams with [conditions](#conditions).

It requires SpellEngine. Its configuration is in `plugins/SpellEngineTeams/config.yml`, and the team of each player in `plugins/SpellEngineTeams/members.yml`.

:::caution
Since 3.0.0 the addon was rewritten. Players are no longer put in a team by a permission: they join one with [`/seteams join`](#commands), or an admin puts them in one with `/seteams add`. The options `use-cache`, `clear-cache-on-death`, `permission`, `can-target` and `cant-target` are gone, and [`allies`](#team-options) replaces the last two. An old config has to be written again.
:::

The rules only apply to SpellEngine spells. The rest of the PvP (melee, arrows...) is not changed.



## How targeting works:

The rules are checked each time a spell picks a target:

| Caster and target | Harmful spell | [Beneficial](/SpellEngine/spell-configuration/) spell (`beneficial: true`) |
|:------------------|:-------------:|:-------------------------------------------:|
| Same team, `friendly-fire: false` | Blocked | Allowed |
| Same team, `friendly-fire: true` | Allowed | Allowed |
| Allied teams | Blocked | Allowed |
| Teams that are not allied (enemies) | Allowed | Blocked |
| One of them is not in a team | Allowed | Allowed |

- Only players are in teams: a mob is never blocked, and is never spared.
- A spell a player casts on themselves (for example with `target-self: true`) is never blocked.
- Two teams are allied when either of them lists the other in its `allies`.
- A player is in one team at most. Operators are in no team until they join one.



## Configuration:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `teams` | Config section of teams, keyed by team name. | Config Section | |
| `change-cooldown` | In seconds, how long a player waits after joining or leaving a team before they can `/seteams join` one again, so they cannot switch to the enemy team in the middle of a fight. `0` turns it off. Admins (`spellengineteams.manage`) and `/seteams add` are not held by it. It starts over when the server restarts. | Integer | `60` |
| `messages` | The messages of the addon, in [MiniMessage](https://docs.advntr.dev/minimessage/format.html) format. An empty message is not sent. The defaults are in the `config.yml` of the jar. | Config Section | |

A team name uses only `a-z`, `0-9`, `_` and `-`, at most 32 characters, and ignores case. A team with another name, or with the name of a team above it (`Red` after `red`), is skipped, with a warning in the console.

The [commands](#commands) that change teams save `config.yml` at once. After editing the file by hand, run `/seteams reload`.


### Team Options:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `display-name` | The name shown to players, in [MiniMessage](https://docs.advntr.dev/minimessage/format.html) format. | String | The team name |
| `friendly-fire` | Whether harmful spells can target members of the same team. | Boolean | `false` |
| `open` | Whether players can join the team themselves, with `/seteams join`. Players with `spellengineteams.join.<team>` can join it anyway. | Boolean | `false` |
| `allies` | The teams this team is allied with. An alliance counts both ways. An unknown team is skipped, with a warning. | String List | |


### Members:

The team of each player is saved by UUID in `members.yml`, at each change, and is kept after a restart:

```yml
members:
    0f8fad5b-d9cb-469f-a165-70867728950e: red
```

If a team is missing from `config.yml` (removed by hand, or a typo), its members are in no team, but they stay in `members.yml`: they are back in the team once it is in the config again. `/seteams delete` takes the members out for good.


### Example:

```yml
teams:
    red:
        display-name: "<red>Red"
        open: true
        allies: [orange]
    orange:
        display-name: "<gold>Orange"
        open: true
    blue:
        display-name: "<blue>Blue"
        friendly-fire: true

change-cooldown: 60
```

Here red and orange are allies: their harmful spells spare each other, and they can heal each other. Blue players can hit each other, and nobody outside blue can heal them. Players can join red and orange themselves. Only players with `spellengineteams.join.blue` (or an admin, with `/seteams add`) can put someone in blue.


### Messages:

```yml
messages:
    joined: "<green>Welcome to <team><reset><green>!"
    not-in-team: ""
```

Only the messages that are written replace the default ones. Most messages take `<team>` (the display name) and `<name>` (the team name). The full list, with their placeholders, is in the `config.yml` written on the first start.



## Commands:

`/seteams` is an alias of `/spellengineteams`. The commands tab complete.

| Command | Description | Permission (Default) |
|:--------|:------------|:--------------------:|
| `/seteams list` | Lists the teams, with their number of members. | `spellengineteams.use` (everyone) |
| `/seteams info <team>` | Shows the settings, the allies and the members of a team. | `spellengineteams.use` (everyone) |
| `/seteams join <team>` | Joins an `open` team, or a team you have `spellengineteams.join.<team>` for. It leaves your current team. After a change of team, you wait [`change-cooldown`](#configuration) before you can join one again. | `spellengineteams.use` (everyone) |
| `/seteams leave` | Leaves your team. | `spellengineteams.use` (everyone) |
| `/seteams create <team> [display name]` | Creates a team. | `spellengineteams.manage` (OP) |
| `/seteams delete <team>` | Deletes a team, takes its members out and ends its alliances. | `spellengineteams.manage` (OP) |
| `/seteams add <player> <team>` | Puts a player in a team, even a team that is not open. The player must have played on the server. | `spellengineteams.manage` (OP) |
| `/seteams remove <player>` | Takes a player out of their team. | `spellengineteams.manage` (OP) |
| `/seteams set <team> <friendly-fire\|open\|display-name> <value>` | Changes an option of a team. `friendly-fire` and `open` take `true` or `false`. | `spellengineteams.manage` (OP) |
| `/seteams ally <team> <team>` | Allies two teams. | `spellengineteams.manage` (OP) |
| `/seteams unally <team> <team>` | Ends the alliance of two teams, whichever of them listed it. | `spellengineteams.manage` (OP) |
| `/seteams reload` | Reads `config.yml` and `members.yml` again. | `spellengineteams.manage` (OP) |



## Permissions:

| Permission | Description | Default |
|:-----------|:------------|:-------:|
| `spellengineteams.use` | List the teams, see their info, and join or leave them. | Everyone |
| `spellengineteams.manage` | Create, delete and change teams, put players in them, and reload. Includes `spellengineteams.use`, and lets you join any team. | OP |
| `spellengineteams.join.<team>` | Join that team with `/seteams join`, even if it is not `open`. | |



## Conditions:

The addon adds three [modifier](/SpellEngine/modifiers/) conditions, loaded on each SpellEngine load:

| Condition | Passes if |
|:----------|:----------|
| [`inteam <team>`](/SpellEngine/condition-in-team/) | the caster (or the target) is in that team. `inteam *` checks for any team. |
| [`sameteam`](/SpellEngine/condition-same-team/) | the caster and the target are in the same team. |
| [`allyteam`](/SpellEngine/condition-ally-team/) | the caster and the target are in the same team or in allied teams. |

```yml
modifiers:
    - inteam red required
target-modifiers:
    - allyteam power 2
```

They are the teams of this addon. For the scoreboard teams of Minecraft (`/team`), use [`onteam`](/SpellEngine/condition-on-team/) and [`onsameteam`](/SpellEngine/condition-on-same-team/).



## For developers:

Other plugins can read the teams and react to changes of team: see [Teams addon](/SpellEngine/dev-api/#teams-addon) in the Dev API.
