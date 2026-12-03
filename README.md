# SpellEngine

Plugin [PaperMC](https://papermc.io/) qui permet de créer des sorts, mécaniques et effets
entièrement en configuration YAML, sans écrire de Java.

Compatible **Paper 26.1.2, 26.2 et 26.3** — Java 25 requis.

## Modules

| Module | Jar | Rôle |
|---|---|---|
| `core` | `SpellEngine-<version>.jar` | Le plugin principal (obligatoire). Inclut le code spécifique à chaque version (`nms/`). |
| `teams` | `SpellEngineTeams.jar` | Équipes : friendly-fire et ciblage entre équipes. |
| `worldguard` | `SpellEngineWorldGuard.jar` | Flags WorldGuard : `magicspells-cast`, `magicspells-blocked-spells`, `magicspells-allowed-spells`. |

## Compilation

```sh
./gradlew build
```

`JAVA_HOME` doit pointer vers un JDK 25.
Le jar principal est produit dans `core/build/libs/`.

## Origine et licence

SpellEngine est un fork indépendant de **MagicSpells**, créé par Nisovin et maintenu par
TheComputerGeek2, Chronoken, tonythemacaroni, JasperLorelai et leurs contributeurs.

Distribué sous licence **GNU GPL v3** (voir `LICENSE`). Les licences des bibliothèques
tierces sont détaillées dans `NOTICE.md` et `3rd_party_licenses/`.
