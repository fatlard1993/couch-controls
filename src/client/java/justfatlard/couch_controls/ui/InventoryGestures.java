package justfatlard.couch_controls.ui;

import com.mojang.blaze3d.platform.InputConstants;
import justfatlard.couch_controls.input.Binds;
import justfatlard.couch_controls.input.Gamepad;
import justfatlard.couch_controls.mixin.AbstractContainerScreenAccessor;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * What a mouse and keyboard do in an inventory beyond a click, behind the left trigger held as a
 * modifier, which a menu otherwise leaves unused:
 *
 * <ul>
 * <li>LT + A held: the left button held, so moving across slots spreads the carried stack evenly
 *     over them, as a mouse drag does, until A lets go. LT + X held does the same with the right
 *     button, one item per slot.</li>
 * <li>LT + Y: the pick block button, a middle click: a full stack of the item, in creative.</li>
 * <li>LT + B: the drop key on the item under the pointer, one at a time; with RT squeezed too,
 *     the drop key with Ctrl, the whole stack.</li>
 * <li>LT + shoulders: choose a hotbar slot, outlined in the screen's hotbar row, starting from the
 *     one in hand. Letting go of LT then presses that slot's number key, swapping it with the item
 *     under the pointer.</li>
 * </ul>
 *
 * <p>Everything goes to the screen as the mouse or key event it stands for, by the keys the
 * player bound, so the screen does what it would for a keyboard and mouse.
 */
public final class InventoryGestures {
	private InventoryGestures() {}

	static final int MODIFIER = Gamepad.VIRTUAL_LEFT_TRIGGER;
	/** Ctrl, with the modifier: the right trigger, the left's partner. */
	static final int CONTROL = Gamepad.VIRTUAL_RIGHT_TRIGGER;

	/** SDL's left-ctrl bit, which {@code hasControlDown} tests. */
	private static final int CONTROL_MODIFIER = 0x40;

	private static final int HOTBAR_SIZE = 9;
	private static final int CHOICE_OUTLINE = 0xFFFFFF55;

	/** The pad button holding a mouse button down, and the mouse button; NONE when none is held. */
	private static int dragSlot = -1;
	private static int dragButton;
	private static Screen dragOn;

	/** The hotbar slot chosen with the shoulders, swapped on letting go of LT; -1 for none. */
	private static int choice = -1;
	private static Screen choiceOn;

	private static final Set<Screen> drawnOn = Collections.newSetFromMap(new WeakHashMap<>());

	public static void register() {
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof AbstractContainerScreen<?> && drawnOn.add(screen)) {
				ScreenEvents.afterExtract(screen).register(InventoryGestures::draw);
			}
		});
	}

	static void reset() {
		dragSlot = -1;
		dragOn = null;
		choice = -1;
		choiceOn = null;
	}

	/**
	 * True when the frame's buttons belong to the modifier layer, so the navigator's own presses
	 * stand aside. Stepping and the free pointer still run, so a drag can cross slots.
	 */
	static boolean onFrame(Gamepad pad, Minecraft client, Screen screen) {
		if (!(screen instanceof AbstractContainerScreen<?>)) {
			reset();
			return false;
		}
		if (dragOn != null && dragOn != screen) dragSlot = -1;
		if (choiceOn != screen) choice = -1;

		boolean layered = pad.isDown(MODIFIER) || dragSlot >= 0;

		if (dragSlot >= 0) {
			if (pad.isDown(dragSlot)) {
				// The screen spreads over every slot the pointer crosses; it ignores one it already has.
				screen.mouseDragged(Navigator.mouse(dragButton, 0), 0.0, 0.0);
			} else {
				screen.mouseReleased(Navigator.mouse(dragButton, 0));
				dragSlot = -1;
				dragOn = null;
			}
		}

		if (!pad.isDown(MODIFIER)) {
			if (choice >= 0) {
				Navigator.sendKey(client, screen, client.options.keyHotbarSlots[choice], 0);
				choice = -1;
				choiceOn = null;
				return true;
			}
			return layered;
		}

		if (dragSlot < 0) {
			if (pad.justPressed(Binds.CLICK)) hold(screen, Binds.CLICK, InputConstants.MOUSE_BUTTON_LEFT);
			else if (pad.justPressed(Binds.RIGHT_CLICK)) hold(screen, Binds.RIGHT_CLICK, InputConstants.MOUSE_BUTTON_RIGHT);
		}
		if (pad.justPressed(Binds.QUICK_MOVE)) Navigator.sendKey(client, screen, client.options.keyPickItem, 0);
		if (pad.justPressed(Binds.CLOSE)) {
			Navigator.sendKey(client, screen, client.options.keyDrop, pad.isDown(CONTROL) ? CONTROL_MODIFIER : 0);
		}
		if (pad.justPressed(Binds.SCROLL_DOWN)) choose(client, screen, -1);
		if (pad.justPressed(Binds.SCROLL_UP)) choose(client, screen, 1);
		return true;
	}

	private static void hold(Screen screen, int padSlot, int button) {
		screen.mouseClicked(Navigator.mouse(button, 0), false);
		dragSlot = padSlot;
		dragButton = button;
		dragOn = screen;
	}

	/** The first press shows the slot in hand; the next ones move from there, round the ends. */
	private static void choose(Minecraft client, Screen screen, int direction) {
		if (client.player == null) return;
		if (choice < 0) choice = client.player.getInventory().getSelectedSlot();
		else choice = Math.floorMod(choice + direction, HOTBAR_SIZE);
		choiceOn = screen;
	}

	private static void draw(Screen screen, GuiGraphicsExtractor graphics) {
		if (screen != choiceOn || choice < 0 || !(screen instanceof AbstractContainerScreen<?> container)) return;
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) return;
		int left = ((AbstractContainerScreenAccessor) container).couch_controls$getLeftPos();
		int top = ((AbstractContainerScreenAccessor) container).couch_controls$getTopPos();
		for (Slot slot : container.getMenu().slots) {
			if (slot.container != client.player.getInventory() || slot.getContainerSlot() != choice || !slot.isActive()) continue;
			graphics.nextStratum();
			graphics.outline(left + slot.x - 1, top + slot.y - 1, 18, 18, CHOICE_OUTLINE);
			return;
		}
	}
}
