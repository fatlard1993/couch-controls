# Changing the layout

The [world layout](layout.md#in-the-world) is the default. **Options > Controls > Key Binds** has a controller column beside the keyboard one, and every row in it can take a pad control: vanilla's actions, other mods' keys, and Pandorical's pooled slots alike. Binding one to *Toggle Perspective* or *Hotbar Slot 3* works like any key.

Click a row's controller button (with A, or the mouse) and press the control you want. **Start clears it**, the way Escape clears a key, and a click or a key press stops waiting without changing anything. Reset puts the row back to its defaults, pad and keyboard both, and Reset Keys does the same for every row. A control on two actions is marked the way a keyboard clash is, and both fire.

*Repeat Recipe/Trade* (R on the keyboard) works from the pad too, in a crafting, furnace or villager screen: give it a control in the controller column, and hold the Sneak control with it for the shift form, a full stack. It has no pad control until given one. Smart Recipe Book's *Show what an item is used in* is the same kind of key, on the right stick click by default; it shares that click with swapping hands, which only acts in the world, so the two are not marked as a clash.

Hotbar stepping appears as two rows of its own under Inventory, *Previous Hotbar Slot* and *Next Hotbar Slot*, unbound on the keyboard until given a key.

Some rows show `-`: screenshot, fullscreen, friends and the debug keys are read straight off the keyboard event, so no pad control can reach them.

Fixed, and not in the list: the stick controls (move, look, sprint), Start as pause, and the whole menu layout, so no binding can lock you out of this screen.

Changes are saved to `config/couch-controls/pad-binds.properties`, only where they differ from the defaults.
