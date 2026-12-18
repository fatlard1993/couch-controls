# Couch Controls

<a href="https://fatlard1993.github.io/ender-index/mod/github/fatlard1993/couch-controls"><img src="https://fatlard1993.github.io/ender-index/badge.svg" alt="Get it on ender index"></a>

Native gamepad support for Minecraft Java: analog movement, stick camera, rumble, an on-screen keyboard, and menu navigation that steps between real slots and buttons instead of pushing a pointer at them.

![A sign being written from the pad: the on-screen keyboard open under it with one key picked out, and the pad's buttons for typing, deleting and moving listed below the keys](screenshots/sign-keyboard.jpg)

## Layout

Buttons are named by position (South, East, West, North), so the layout is the same on an Xbox pad, a PlayStation pad and an 8BitDo. The letters in brackets are Xbox's.

### In the world

| Control | Action |
|---|---|
| Left stick | Move (analog) |
| Right stick | Look |
| Right trigger | Attack / break |
| Left trigger | Use / place |
| South (A) | Jump |
| West (X) | Drop item |
| North (Y) | Open inventory |
| Shoulders | Previous / next hotbar slot |
| Left stick all the way forward | Sprint (latches until the stick recentres; not in water, where pushing forward wades rather than dives) |
| Left stick flicked forward twice, in water | Swim fast: full forward, back toward centre, full forward again within 350 ms. Ends as a vanilla swim does |
| Left stick click | Sneak (a press toggles it when the Sneak option is set to Toggle, which the pad offers to set the first time it plays) |
| East (B) | Chat, with the pointer on the newest link: A clicks it, so a teleport or trade request is B then A |
| Right stick click | Swap hands |
| Start | Pause menu (press again to close) |
| Back | Player list |
| D-pad | With Pandorical: up opens the action menus, down and left are the first two keys the server's mods have given you, right is the notice tray. Without it, nothing |

**Reeling a fish** ([Minedew Fishing](https://github.com/fatlard1993/minedew-fishing)'s fight, played by repeated right-clicks): while a bobber is out, a tap of the left trigger is one click and a hold clicks on its own, two a second at the lightest squeeze up to eight fully pulled. Pull harder to rise, ease off to sink.

### In menus

| Control | Action |
|---|---|
| Left stick / D-pad | Step between slots, buttons and tabs (each creative inventory tab is its own stop) |
| Right stick | Move the pointer freely |
| South (A) | Click (on a slider, takes hold of it without moving it) |
| Left / right, on a slider | Move its value a notch at a time; hold to slide |
| West (X) | Right click |
| North (Y) | Shift-click (quick move); closes your own inventory |
| East (B) | Close (whatever Escape would close) |
| Start | Close |
| Shoulders | Scroll (bundle contents, long lists) |
| Right stick click | What the item under the pointer goes into, with [Smart Recipe Book](https://github.com/fatlard1993/smart-recipe-book) |

In an inventory or any other container, the left trigger held is a modifier for what a mouse and keyboard do beyond a click:

| Control | Action |
|---|---|
| Left trigger + South (A), held | Hold the left button: move across slots with the stick or d-pad to spread the carried stack evenly over them, let go of A to put it down |
| Left trigger + West (X), held | The same with the right button: one item in each slot crossed |
| Left trigger + North (Y) | Pick block (a middle click): a full stack of the item, in creative |
| Left trigger + East (B) | Drop one of the item under the pointer (Q) |
| Left trigger + right trigger + East (B) | Drop the whole stack (Ctrl+Q) |
| Left trigger + shoulders | Choose a hotbar slot, outlined in the screen's hotbar row, starting from the one in hand. Let go of the left trigger to swap it with the item under the pointer, as a number key does |

These press the keys and buttons bound to Pick Block, Drop and the hotbar slots, so they follow any change made to those.

The mouse works alongside the pad: whichever moved last has the pointer.

## Why not Steam Input

Since 26.4 vanilla can step between slots with the arrow keys, so a pad mapped to them with Steam Input gets that in vanilla's own screens; what such a mapping still cannot give is analog movement and look, rumble, typing without a keyboard, or the same stepping in other mods' screens, which this does.

## Changing the layout

The world layout above is the default. **Options > Controls > Key Binds** has a controller column beside the keyboard one, and every row in it can take a pad control: vanilla's actions, other mods' keys, and Pandorical's pooled slots alike. Binding one to *Toggle Perspective* or *Hotbar Slot 3* works like any key.

Click a row's controller button (with A, or the mouse) and press the control you want. **Start clears it**, the way Escape clears a key, and a click or a key press stops waiting without changing anything. Reset puts the row back to its defaults, pad and keyboard both, and Reset Keys does the same for every row. A control on two actions is marked the way a keyboard clash is, and both fire.

*Repeat Recipe/Trade* (R on the keyboard) works from the pad too, in a crafting, furnace or villager screen: give it a control in the controller column, and hold the Sneak control with it for the shift form, a full stack. It has no pad control until given one. Smart Recipe Book's *Show what an item is used in* is the same kind of key, on the right stick click by default; it shares that click with swapping hands, which only acts in the world, so the two are not marked as a clash.

Hotbar stepping appears as two rows of its own under Inventory, *Previous Hotbar Slot* and *Next Hotbar Slot*, unbound on the keyboard until given a key.

Some rows show `-`: screenshot, fullscreen, friends and the debug keys are read straight off the keyboard event, so no pad control can reach them.

Fixed, and not in the list: the stick controls (move, look, sprint), Start as pause, and the whole menu layout, so no binding can lock you out of this screen.

Changes are saved to `config/couch-controls/pad-binds.properties`, only where they differ from the defaults.

## Typing

Clicking into a text box with the pad (A on chat's input, an anvil's name, a book's page, a command block, the creative search) opens an on-screen keyboard; a sign opens it as soon as the sign is placed, and A anywhere on the sign that is not the Done button brings it back. It sits above the text when the text is low on the screen, as chat's is, and below it otherwise.

| Control | Action |
|---|---|
| Left stick / D-pad | Move between keys (across the edges, as a phone's does) |
| South (A) | Press the key |
| West (X) | Delete (hold to keep deleting) |
| North (Y) | Space |
| Left stick click | Shift, for one letter |
| Shoulders | Move the text cursor |
| Start | Enter (sends chat; next line on a sign) |
| East (B) | Close the keyboard, leaving the screen open |

A text box reached with the keyboard's arrow keys takes no typing until Enter is pressed on it, so the on-screen keyboard does not open over one, and closes if the arrows move focus to one; A on the box opens it as usual. `?123` swaps in numbers and symbols. The bottom row has Tab, which completes a command, and up and down arrows, which pick among a command's suggestions or, in chat with none showing, bring back what you sent before. The keys go to the screen exactly as a keyboard's do, so what the text box accepts is up to the text box. Touching the real keyboard or mouse closes it.

## Rumble

The pad shakes when you are hurt (harder the more it took, and a long one when it kills you), when a hit lands, when a block breaks, when something bites your line, and when an explosion goes off near you, fading with distance. Minedew Fishing's bites count.

Only while the pad is in use: after a key or mouse press it stays quiet until it is touched again.

Rumble can be switched off and its strength set in the settings below; changing either gives a sample shake.

## Settings

On Couch Controls' page in Pandorical's mod menu, and in `config/couch-controls/settings.properties`, which works with or without Pandorical. The menu writes the file, so the two never disagree; the page needs a Pandorical recent enough to have client settings.

| Setting | File key | Default | Range |
|---|---|---|---|
| Look speed | `look_speed` | 100% (220 degrees a second at full push) | 25-300% |
| Invert look | `invert_look` | off | |
| Pointer speed, in menus | `pointer_speed` | 100% (500 GUI pixels a second) | 25-300% |
| Left stick deadzone | `left_deadzone` | 18% of the stick's travel | 4-40% |
| Right stick deadzone | `right_deadzone` | 18% of the stick's travel | 4-40% |
| Rumble | `rumble` | on | |
| Rumble strength | `rumble_strength` | 100% | 10-100% |

The first time the pad plays in a world, it asks once whether to set the game's Sneak to Toggle, since a held stick click is hard to keep down for a long sneak or a climb up a lead line. The answer is the game's own option, changed back under Options > Controls; `asked_toggle_sneak` in the file records that it asked, and setting it to `false` asks again.

The deadzones are radial and the stick past them is rescaled, so full push is still full speed. Raise one for a worn stick that drifts; lower it on a new one for finer aim.

## Two pads

The first pad found takes control at startup and keeps it while it is in use. Once it has been idle for two seconds, any other pad takes over with a button, a trigger, or a stick pushed at least halfway. That press only takes control; it does not also jump or click. So a pad left plugged in to charge cannot steal the game, and handing a second pad to somebody else and having them press A is all it takes to switch.

## Known gaps

- **Text boxes that are not vanilla's.** The on-screen keyboard types into vanilla's text boxes and anything built on them, which includes Pandorical's server-declared screens from the release that gives their fields focus. A mod that draws its own text entry still needs a keyboard.

## Setting it up

### Pandorical

Optional. With [Pandorical](https://github.com/fatlard1993/pandorical) installed (any version this mod's manifest accepts), the pad also steps through Pandorical's screens, the d-pad reaches its action menus and keybind slots, a key pressed from an action menu with A stays down for as long as A is held (sneak, say), and the settings appear on Couch Controls' page in its mod menu.

On a Pandorical screen that is played rather than clicked, such as a lock pick's dial, the left stick and d-pad steer it and A pushes, in place of moving the pointer. On a canvas, the d-pad steps the pointer one cell at a time: A paints, held with the d-pad it paints a line, and X picks the colour under it.

### Installing

Client-side only: put it in your client's `mods` folder, beside [Fabric API](https://modrinth.com/mod/fabric-api). Servers do not need it and cannot tell it is there, so it works on any server, vanilla included, and in singleplayer.

### Works with other mods

Controlify and MidnightControls bring gamepad support too, so with either installed two mods would answer the same controller. Each is listed as a conflict in this mod's manifest, so the loader says so at startup.

### Development

Installing and building are in [DEVELOPMENT.md](DEVELOPMENT.md).

### License

MIT, see [LICENSE](LICENSE).
