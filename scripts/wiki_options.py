"""
Checks that the wiki documents every option the spells read, so the two do not drift apart.

Every spell-class the wiki writes (".targeted.DamageSpell") must be a spell class, and the spell-class at the top
of a page must be the class its "Source Code" link points to.

Each concrete spell class must have a wiki page, the one whose "Source Code" link points to its file, and every
option it reads (getConfig...("option"), renamedOption("option", ...)) must be written as `option` on that page,
or on a page listed for it in scripts/wiki_options_exceptions.txt. That file also lists the options left out on
purpose, with the reason.

Usage, from the repository root:
    git clone https://github.com/official-afterchange/SpellEngine.wiki.git ../SpellEngine.wiki
    python scripts/wiki_options.py ../SpellEngine.wiki
"""
import glob
import os
import re
import sys

SPELLS_DIR = "core/src/main/java/me/afterchange/spellengine/spells"
EXCEPTIONS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "wiki_options_exceptions.txt")

SOURCE_LINK = re.compile(r"/core/src/main/java/me/afterchange/spellengine/spells/([\w/]+)\.java")
# getConfigDataInt("radius", ...), getConfigBoolean(renamedOption("new", "old"), ...),
# ConfigDataUtil.getX(config.getMainConfig(), internalKey + "type", ...)
SPELL_CLASS = re.compile(r'spell-class:\s*["\']?(\.[A-Za-z][\w.]*Spell)\b')
OPTION = re.compile(r'(?:getConfig\w*\(\s*(?:renamedOption\(\s*)?|internalKey\s*\+\s*)"([a-z0-9-]+)"')


def spell_classes(spells_dir):
    """Concrete spell classes, by path relative to the spells folder ("targeted/DamageSpell")."""
    classes = {}
    for path in glob.glob(os.path.join(spells_dir, "**", "*.java"), recursive=True):
        rel = os.path.relpath(path, spells_dir).replace(os.sep, "/")[:-5]
        if rel.startswith("passive/"):
            continue
        source = open(path, encoding="utf-8").read()
        match = re.search(r"^public (abstract |final )?class (\w+)", source, re.M)
        if not match or match.group(1) == "abstract ":
            continue
        if not re.search(r"\(MagicConfig config, String spellName\)", source):
            continue
        classes[rel] = source
    return classes


def wiki_pages(wiki):
    """{page name: text} of every page, and {spell class: [page names]} by their "Source Code" links."""
    texts, pages = {}, {}
    for path in sorted(glob.glob(os.path.join(wiki, "*.md"))):
        name = os.path.basename(path)[:-3]
        texts[name] = open(path, encoding="utf-8").read()
        for match in SOURCE_LINK.finditer(texts[name][:1000]):
            pages.setdefault(match.group(1), []).append(name)
    return texts, pages


def check_spell_classes(classes, texts):
    """Problems with the spell-class values the wiki writes."""
    problems = []
    for name, text in texts.items():
        for value in sorted(set(SPELL_CLASS.findall(text))):
            if value[1:].replace(".", "/") not in classes:
                problems.append(f"{name}.md: spell-class \"{value}\" is no spell class")
        header = SPELL_CLASS.search(text[:1000])
        link = SOURCE_LINK.search(text[:1000])
        if header and link and len(SOURCE_LINK.findall(text[:1000])) == 1 \
                and header.group(1)[1:].replace(".", "/") != link.group(1):
            problems.append(f"{name}.md: its spell-class \"{header.group(1)}\" is not the class of its source link")
    return problems


def read_exceptions():
    """{class: set of options} left out on purpose, and {class: [extra pages]}."""
    skipped, extra_pages = {}, {}
    for line in open(EXCEPTIONS, encoding="utf-8"):
        line = line.split("#", 1)[0].strip()
        if not line:
            continue
        spell, _, rest = line.partition(":")
        spell, rest = spell.strip(), rest.strip()
        if rest.startswith("page "):
            extra_pages.setdefault(spell, []).append(rest[5:].strip())
        else:
            skipped.setdefault(spell, set()).update(rest.split())
    return skipped, extra_pages


def main(wiki):
    classes = spell_classes(SPELLS_DIR)
    texts, pages = wiki_pages(wiki)
    skipped, extra_pages = read_exceptions()

    problems = check_spell_classes(classes, texts)
    for spell in sorted(classes):
        if spell not in pages:
            problems.append(f"{spell}: no wiki page links to its source file")
            continue
        names = pages[spell] + extra_pages.get(spell, [])
        text = "".join(texts[name] for name in names)
        options = sorted(set(OPTION.findall(classes[spell])))
        missing = [o for o in options if f"`{o}`" not in text and o not in skipped.get(spell, set())]
        if missing:
            problems.append(f"{spell} ({', '.join(n + '.md' for n in names)}): {', '.join(missing)}")

    for spell in sorted(set(skipped) | set(extra_pages)):
        if spell not in classes:
            problems.append(f"{spell}: listed in {os.path.basename(EXCEPTIONS)}, but no such spell class")

    if problems:
        print("The wiki does not match the spells:")
        for problem in problems:
            print("  " + problem)
        print(f"Document them, or list them in {os.path.basename(EXCEPTIONS)} with the reason.")
        return 1
    print(f"The wiki documents the options of the {len(classes)} spell classes.")
    return 0


if __name__ == "__main__":
    if len(sys.argv) != 2:
        print(__doc__)
        sys.exit(2)
    sys.exit(main(sys.argv[1]))
