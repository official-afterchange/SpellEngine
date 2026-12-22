"""
Builds core/src/test/resources/spell-examples.yml, used by SpellSmokeTest, from the wiki.

Every spell example of the wiki is kept, grouped by spell class; spell classes without an example get a
minimal configuration. Each passive trigger gets the first usable example of its wiki page, or its bare name.

Usage (needs PyYAML), from the repository root:
    git clone https://github.com/official-afterchange/SpellEngine.wiki.git ../SpellEngine.wiki
    python scripts/spell_examples.py ../SpellEngine.wiki
"""
import glob
import os
import re
import sys

import yaml

YAML_BLOCK = re.compile(r"```ya?ml\s*\n(.*?)```", re.S)
SPELL_CLASS = re.compile(r"(\.\w+)+")


def yaml_blocks(path):
    """The YAML code blocks of a wiki page that parse."""
    for block in YAML_BLOCK.findall(open(path, encoding="utf-8").read()):
        try:
            yield yaml.safe_load(block)
        except yaml.YAMLError:
            continue


def wiki_spells(wiki):
    """Every spell example of the wiki, by spell class."""
    by_class = {}
    for path in sorted(glob.glob(os.path.join(wiki, "*.md"))):
        for data in yaml_blocks(path):
            if not isinstance(data, dict):
                continue
            for value in data.values():
                if isinstance(value, dict) and SPELL_CLASS.fullmatch(str(value.get("spell-class", ""))):
                    by_class.setdefault(value["spell-class"], []).append(value)
    return by_class


def spell_classes(spells_dir):
    """Concrete spell classes, written as in spell-class (".targeted.DamageSpell")."""
    classes = []
    for path in glob.glob(os.path.join(spells_dir, "**", "*.java"), recursive=True):
        rel = os.path.relpath(path, spells_dir).replace(os.sep, "/")
        if rel.startswith("passive/"):
            continue
        source = open(path, encoding="utf-8").read()
        match = re.search(r"^public (abstract |final )?class (\w+)", source, re.M)
        if not match or match.group(1) == "abstract ":
            continue
        if not re.search(r"\(MagicConfig config, String spellName\)", source):
            continue
        classes.append("." + rel[:-5].replace("/", "."))
    return sorted(classes)


def passive_triggers(spells_dir, wiki):
    """Each trigger name, with a usable example from the wiki when there is one."""
    triggers = {}
    for path in sorted(glob.glob(os.path.join(spells_dir, "passive", "*.java"))):
        match = re.search(r'@Name\("([^"]+)"\)', open(path, encoding="utf-8").read())
        if match:
            triggers[match.group(1)] = match.group(1)

    for path in glob.glob(os.path.join(wiki, "Passive-Listener-*.md")):
        for data in yaml_blocks(path):
            if not isinstance(data, dict):
                continue
            for config in [data] + [v for v in data.values() if isinstance(v, dict)]:
                for trigger in config.get("triggers", []) or []:
                    if isinstance(trigger, str):
                        # "blockbreak (materials)" is documentation syntax, not an example.
                        if any(c in trigger for c in "()<>"):
                            continue
                        name = trigger.split(" ")[0]
                    elif isinstance(trigger, dict) and isinstance(trigger.get("trigger"), str):
                        name = trigger["trigger"]
                    else:
                        continue
                    # MockBukkit has no registry tags: examples using them stay out.
                    if "#" in str(trigger):
                        continue
                    if triggers.get(name) == name:
                        triggers[name] = trigger
    return dict(sorted(triggers.items()))


def main():
    wiki = sys.argv[1]
    root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    spells_dir = os.path.join(root, "core/src/main/java/me/afterchange/spellengine/spells")
    out = os.path.join(root, "core/src/test/resources/spell-examples.yml")

    classes = spell_classes(spells_dir)
    examples = wiki_spells(wiki)

    spells = {}
    for spell_class in classes:
        for i, config in enumerate(examples.get(spell_class) or [{"spell-class": spell_class}]):
            spells[f"{spell_class}#{i}"] = config

    passives = passive_triggers(spells_dir, wiki)

    with open(out, "w", encoding="utf-8", newline="\n") as file:
        yaml.safe_dump({"spells": spells, "passives": passives}, file, sort_keys=False, allow_unicode=True, width=200)

    print(f"{len(classes)} spell classes ({sum(1 for c in classes if c not in examples)} without an example), "
          f"{len(spells)} configurations, {len(passives)} triggers")


if __name__ == "__main__":
    main()
