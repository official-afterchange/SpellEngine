<p align="center"><img src="branding/spellengine.svg" alt="SpellEngine logo" width="128"></p>

# SpellEngine

[![Servers](https://img.shields.io/bstats/servers/35973?label=servers)](https://bstats.org/plugin/bukkit/SpellEngine/35973)
[![Players](https://img.shields.io/bstats/players/35973?label=players)](https://bstats.org/plugin/bukkit/SpellEngine/35973)

A [PaperMC](https://papermc.io/) plugin for creating spells, mechanics and effects
entirely through YAML configuration, without writing any Java.

Supports **Paper 26.2, 26.3 and 26.4**. Requires Java 25.

The documentation is at **[official-afterchange.github.io/SpellEngine](https://official-afterchange.github.io/SpellEngine/)**: start with
[Getting Started](https://official-afterchange.github.io/SpellEngine/getting-started/).

## Modules

| Module | Jar | Purpose |
|---|---|---|
| `core` | `SpellEngine-<version>.jar` | The main plugin (required). Includes the version-specific code (`nms/`). |
| `teams` | `SpellEngineTeams-<version>.jar` | Teams: friendly fire, allies, join and leave commands, team conditions. |
| `worldguard` | `SpellEngineWorldGuard-<version>.jar` | WorldGuard support: region flags (`spellengine-cast`, `spellengine-blocked-spells`, `spellengine-allowed-spells`), the `inregion` and `worldguard*` conditions, and `worldguard` no-magic zones. |
| `skript` | `SpellEngineSkript-<version>.jar` | Skript support: spell events, and syntax to cast and teach spells and to use cooldowns, buffs, mana, variables and magic items. |

## Statistics

Anonymous usage statistics from [bStats](https://bstats.org/plugin/bukkit/SpellEngine/35973). Server owners can turn them off in `plugins/bStats/config.yml`.

[![bStats](https://bstats.org/signatures/bukkit/SpellEngine.svg)](https://bstats.org/plugin/bukkit/SpellEngine/35973)

## For developers

Addons can depend on SpellEngine through [JitPack](https://jitpack.io/#official-afterchange/SpellEngine)
(`com.github.official-afterchange:SpellEngine:<version>`, compile-only). See the
[Dev API](https://official-afterchange.github.io/SpellEngine/dev-api/) page for the API and examples.

## Building

```sh
./gradlew build
```

`JAVA_HOME` must point to a JDK 25.
The main jar is written to `core/build/libs/`.

## Documentation

The documentation is in `docs/`, a [Starlight](https://starlight.astro.build) site: one Markdown page per file in
`docs/src/content/docs/`. Update it in the same pull request as the code it describes. To preview it (Node 26):

```sh
cd docs
npm ci
npm run dev
```

The CI builds it on each pull request, which fails on a broken link or on a spell option missing from its page
(`scripts/docs_options.py`), and publishes it to GitHub Pages from `main`.

## Test server

```sh
./gradlew runServer
```

Starts a local Paper 26.3 server with SpellEngine, its addons, WorldEdit, WorldGuard and Skript.
Server files are kept in `core/run/`. On the first start, accept the
[Minecraft EULA](https://aka.ms/MinecraftEULA) by setting `eula=true` in `core/run/eula.txt`, then run it again.

## Versions

SpellEngine follows [Semantic Versioning](https://semver.org) since `1.0.0`:

- `PATCH` (`1.0.1`): bug fixes only.
- `MINOR` (`1.1.0`): new spells, options or features; existing configurations keep working.
- `MAJOR` (`2.0.0`): a change that breaks existing configurations or the Java API.
- Test builds of an upcoming version are pre-releases: `1.1.0-rc.1`, `1.1.0-rc.2`... Builds of pull requests
  carry the commit as build metadata: `1.0.0+abc1234`.

Every version is listed in the [changelog](CHANGELOG.md). The `1.0-Beta-1` to `1.0-Beta-9.1` versions came before.

## Releases

Publishing a GitHub release builds every module with the release tag as version
(e.g. `1.1.0`, or `1.1.0-rc.1` for a pre-release) and attaches the jars to the release automatically.

## Origin and license

SpellEngine is an independent fork of **MagicSpells**, created by Nisovin and maintained by
TheComputerGeek2, Chronoken, tonythemacaroni, JasperLorelai and their contributors.

Distributed under the **GNU GPL v3** license (see `LICENSE`). Third-party library licenses
are listed in `NOTICE.md` and `3rd_party_licenses/`.
