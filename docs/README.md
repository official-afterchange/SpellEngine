# SpellEngine documentation

The site published at https://official-afterchange.github.io/SpellEngine/, built with
[Starlight](https://starlight.astro.build). Each page is a Markdown file of `src/content/docs/`, whose name is its
address (`spell-configuration.md` is `/SpellEngine/spell-configuration/`). The sidebar is in `astro.config.mjs`.

- Link to another page with its address, base included: `[Modifiers](/SpellEngine/modifiers/#conditions)`.
- Notes: `:::note`, `:::tip`, `:::caution` or `:::danger`, closed by `:::`.
- `npm run dev` previews the site, `npm run build` builds it and fails on a link to a page or heading that does not
  exist.
