---
title: "SpellBarSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/command/SpellBarSpell.java)

```yml
spell-class: ".command.SpellBarSpell"
```



## Description:

A spell bar: a mode that shows the spells a player assigned in place of their hotbar.

* **Assigning spells:** casting the spell opens a menu. Click one of your spells, then one of the 8 bar slots on the last row to place it there. Right click a bar slot to empty it. Only spells you know and that can be cast with an item are listed. The first slot of the last row gives you the toggle item if you have none.
* **Entering the bar:** right click while holding the toggle item. It is a normal item: it can be anywhere in your inventory. With `toggle-with-swap-hands`, the swap hands key (`F` by default) toggles the bar too, for players who know the spell.
* **On the bar:** the first hotbar slot shows the toggle item and the 8 others your spells. Select a spell to hold it, then cast it like a [cast item](/SpellEngine/spell-configuration/): a left click, or an arm swing with `cast-on-animate`. The `global-cooldown` and `can-cast-with-item` rules apply.
* **Leaving the bar:** click (left or right) with the toggle item, which is on the first slot. You get your hotbar back, and the slot you were holding before.

You can also toggle the bar with [the cast command](/SpellEngine/commands/#se-cast-self) or [subspell `args`](/SpellEngine/cast-arguments/#args) by passing `toggle`.

Your inventory is never changed: the bar only shows fake items to your client. While it is shown, the hidden items cannot be used, dropped, moved from or to the hotbar, or used to break, place or attack. The bar is sent again whenever the server may have sent your real items back (inventory closed, item picked up, respawn, world change...), and every `refresh-interval` ticks to be safe.

Assignments are saved per player and per spell bar spell in `plugins/SpellEngine/spellbar/<player uuid>.yml`.

Bar icons use the spell's `spell-icon` (see [Spell Configuration](/SpellEngine/spell-configuration/)), named after the spell unless the icon has its own name.



## Configuration:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `toggle-item` | Item that enters and leaves the bar. Shown on the first hotbar slot while on the bar. | [Magic Item String](/SpellEngine/magic-item-string/) or section | `"nether_star"` |
| `show-held-item` | Whether the first hotbar slot of the open bar shows the item held when the bar was opened (it stays in its slot, hidden by the bar), instead of the toggle item. A click on it still leaves the bar. Since `1.0-Beta-8.1`. | Boolean | `false` |
| `menu-toggle-item` | Whether the menu shows and gives the toggle item. With `false`, its slot shows the separator item. Since `1.0-Beta-8.1`. | Boolean | `true` |
| `toggle-with-swap-hands` | Whether the swap hands key also toggles the bar. Players who know the spell then can no longer swap their hands with it. | Boolean | `false` |
| `default-spell-icon` | Icon of the spells that have no `spell-icon`. | [Magic Item String](/SpellEngine/magic-item-string/) or section | `"redstone"` |
| `empty-slot-item` | Item shown on the bar slots with no spell. Empty by default. | [Magic Item String](/SpellEngine/magic-item-string/) or section | |
| `refresh-interval` | Ticks between two sends of the bar, in case something sent the real items back. `0` disables it. | Integer | `20` |
| `menu-title` | Title of the assignment menu. | [Rich Text](/SpellEngine/expression/#rich-text) | `"Spell bar"` |
| `menu-separator-item` | Item filling the row between the spells and the bar in the menu. | [Magic Item String](/SpellEngine/magic-item-string/) or section | `"gray_stained_glass_pane"` |
| `str-menu-select` | Lore of the spells in the menu. | [Rich Text](/SpellEngine/expression/#rich-text) | `"<gray>Click to select this spell."` |
| `str-menu-selected` | Lore of the selected spell. | [Rich Text](/SpellEngine/expression/#rich-text) | `"<green>Selected: click a bar slot below."` |
| `str-menu-assign` | Lore of the bar slots. | [Rich Text](/SpellEngine/expression/#rich-text) | `"<gray>Left click: place the selected spell here."` |
| `str-menu-clear` | Lore of the bar slots that have a spell. | [Rich Text](/SpellEngine/expression/#rich-text) | `"<gray>Right click: empty this slot."` |
| `str-menu-empty-slot` | Name of the empty bar slots. | [Rich Text](/SpellEngine/expression/#rich-text) | `"<dark_gray>Empty slot"` |
| `str-menu-get-toggle-item` | Lore of the toggle item in the menu. | [Rich Text](/SpellEngine/expression/#rich-text) | `"<gray>Click to get the toggle item."` |
| `str-menu-previous-page` | Name of the previous page button. | [Rich Text](/SpellEngine/expression/#rich-text) | `"<yellow>Previous page"` |
| `str-menu-next-page` | Name of the next page button. | [Rich Text](/SpellEngine/expression/#rich-text) | `"<yellow>Next page"` |



## Controlling the bar from another plugin:

Since `1.0-Beta-8.1`, another plugin can decide who opens a spell bar (e.g. only the owner of some item):

* `SpellBarToggleEvent` (cancellable) is called before a player opens or closes a bar. `isOpening()` tells which, and `getCause()` how: `ITEM` (the toggle item, or a click on the first slot of the open bar), `SWAP_HANDS`, `CAST` (the `toggle` argument) or `API`. Cancelling it keeps the bar as it is. It is not called when the bar is closed by force (the player no longer knows the spell, the spells are reloaded).
* `SpellBarSpell#toggle(Player)`, `#open(Player)` and `#close(Player)` open and close the bar, and return whether it changed. `toggle` ignores a second toggle within a few ticks, like a click. `#isOpenFor(Player)` and the static `SpellBarSpell.isActive(Player)` tell whether a bar is open.

```java
@EventHandler
public void onToggle(SpellBarToggleEvent event) {
    // Only this plugin opens the bar, through SpellBarSpell#toggle; closing it stays free.
    if (event.isOpening() && event.getCause() != SpellBarToggleEvent.Cause.API) event.setCancelled(true);
}

// On a right click with the right item:
if (SpellEngine.getSpellByInternalName("spellbar") instanceof SpellBarSpell bar) bar.toggle(player);
```

Since `1.0-Beta-8.2`, `SpellBarIconEvent` is called when the open bar shows the icon of a spell on one of its slots (1 to 8): on opening, after anything that may send the real items back, and every `refresh-interval` ticks. It gives the slot, the spell (`getSlotSpell()`), the icon and the item held when the bar was opened (`getHeldItem()`). `setIcon` changes the item shown. For example, with a resource pack whose icon model shows another model when held (`display_context`), a plugin can copy the held item's `custom_model_data` onto the icon, so the spell looks like the player's own item in hand. `SpellBarSpell#getDefaultSpellIcon()` gives the `default-spell-icon`.

```java
@EventHandler
public void onIcon(SpellBarIconEvent event) {
    ItemStack held = event.getHeldItem();
    if (held == null || !held.hasData(DataComponentTypes.CUSTOM_MODEL_DATA)) return;

    ItemStack icon = event.getIcon();
    icon.setData(DataComponentTypes.CUSTOM_MODEL_DATA, held.getData(DataComponentTypes.CUSTOM_MODEL_DATA));
    event.setIcon(icon);
}
```

See [Dev API](/SpellEngine/dev-api/) to add SpellEngine as a dependency.



## Example:

```yml
spellbar:
    spell-class: ".command.SpellBarSpell"
    toggle-item: 'nether_star{name:"<gold>Spell bar"}'
    toggle-with-swap-hands: true
    menu-title: "<dark_purple>Spell bar"
```
