# Rumble, settings and two pads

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
