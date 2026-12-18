# Couch Controls

<a href="https://fatlard1993.github.io/ender-index/mod/github/fatlard1993/couch-controls"><img src="https://fatlard1993.github.io/ender-index/badge.svg" alt="Get it on ender index"></a>

Native gamepad support for Minecraft Java: analog movement, stick camera, rumble, an on-screen keyboard, and menu navigation that steps between real slots and buttons instead of pushing a pointer at them.

![A sign being written from the pad: the on-screen keyboard open under it with one key picked out, and the pad's buttons for typing, deleting and moving listed below the keys](screenshots/sign-keyboard.jpg)

## What to know first

- **Buttons are named by position** (South, East, West, North), so the layout is the same on an Xbox pad, a PlayStation pad and an 8BitDo.
- **In the world**: the left stick moves (analog), the right stick looks, the right trigger attacks and the left trigger uses. South (A) jumps, North (Y) opens the inventory, and the shoulders step through the hotbar.
- **In menus**: the left stick or d-pad steps between slots, buttons and tabs, and the right stick moves the pointer freely. South (A) clicks and East (B) closes. The mouse works alongside the pad: whichever moved last has the pointer.
- **Every key bind row can take a pad control**, in a controller column beside the keyboard one under **Options > Controls > Key Binds**.
- **Clicking into a text box with the pad** opens an on-screen keyboard.
- **The pad shakes** when you are hurt, when a hit lands, when a block breaks, when something bites your line, and when an explosion goes off near you.

## Why not Steam Input

Since 26.4 vanilla can step between slots with the arrow keys, so a pad mapped to them with Steam Input gets that in vanilla's own screens; what such a mapping still cannot give is analog movement and look, rumble, typing without a keyboard, or the same stepping in other mods' screens, which this does.

## Learn more

- [Layout](docs/layout.md): every control in the world, in menus and in a container, and reeling a fish.
- [Changing the layout](docs/changing-the-layout.md): binding pad controls in the Key Binds screen, and what stays fixed.
- [Typing](docs/typing.md): the on-screen keyboard's controls and keys, and the text boxes it cannot type into.
- [Rumble, settings and two pads](docs/settings.md): what shakes the pad, every setting and its file key, the deadzones, and handing control to a second pad.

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
