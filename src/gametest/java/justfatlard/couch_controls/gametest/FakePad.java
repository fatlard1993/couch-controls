package justfatlard.couch_controls.gametest;

import java.lang.reflect.Field;
import justfatlard.couch_controls.input.Gamepad;
import justfatlard.couch_controls.ui.Navigator;
import justfatlard.couch_controls.ui.ScreenKeyboard;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/**
 * A pad with nothing plugged in: its buttons and sticks set by hand, and each frame handed to the
 * navigator the way the driver would.
 */
final class FakePad {
	final Gamepad pad = new Gamepad();
	private final ClientGameTestContext context;

	FakePad(ClientGameTestContext context) {
		this.context = context;
	}

	/** Down for one frame and up again, with frames after for the step's repeat to reset. */
	void push(int slot) {
		down(slot, true);
		frames(1);
		down(slot, false);
		frames(2);
	}

	void frames(int count) {
		for (int i = 0; i < count; i++) {
			// As the driver does: the keyboard, when it is open, takes the frame first.
			context.runOnClient(client -> {
				if (!ScreenKeyboard.onFrame(pad, client, 0.05f)) Navigator.onFrame(pad, client, 0.05f);
			});
			context.waitTicks(1);
		}
	}

	/** Sets a button for the next frame, with the frame before it as the one it changed from. */
	void down(int slot, boolean down) {
		try {
			Field now = Gamepad.class.getDeclaredField("down");
			Field was = Gamepad.class.getDeclaredField("wasDown");
			now.setAccessible(true);
			was.setAccessible(true);
			boolean[] nowDown = (boolean[]) now.get(pad);
			System.arraycopy(nowDown, 0, (boolean[]) was.get(pad), 0, nowDown.length);
			nowDown[slot] = down;
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
	}

	/** Every button as it is now, also as it was: what a poll with nothing changed leaves. */
	void settle() {
		try {
			Field now = Gamepad.class.getDeclaredField("down");
			Field was = Gamepad.class.getDeclaredField("wasDown");
			now.setAccessible(true);
			was.setAccessible(true);
			boolean[] nowDown = (boolean[]) now.get(pad);
			System.arraycopy(nowDown, 0, (boolean[]) was.get(pad), 0, nowDown.length);
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
	}

	void axis(String name, float value) {
		try {
			Field field = Gamepad.class.getDeclaredField(name);
			field.setAccessible(true);
			field.setFloat(pad, value);
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
	}

	static double cursor(String name) {
		try {
			Field field = Navigator.class.getDeclaredField(name);
			field.setAccessible(true);
			return field.getDouble(null);
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
	}

	/**
	 * Puts the navigator's pointer at {@code x, y} on the open screen, as though the pad had stepped
	 * there: the screen counted as seated, and the mouse counted as not moved since.
	 */
	void pointAt(double x, double y) {
		frames(1);
		context.runOnClient(client -> {
			try {
				var window = client.getWindow();
				double mouseX = client.mouseHandler.getScaledXPos(window) * window.getScreenWidth() / window.getGuiScaledWidth();
				double mouseY = client.mouseHandler.getScaledYPos(window) * window.getScreenHeight() / window.getGuiScaledHeight();
				setStatic("cursorX", x);
				setStatic("cursorY", y);
				setStatic("warpedX", mouseX);
				setStatic("warpedY", mouseY);
				setStatic("seatedOn", client.gui.screen());
			} catch (ReflectiveOperationException e) {
				throw new AssertionError(e);
			}
		});
	}

	private static void setStatic(String name, Object value) throws ReflectiveOperationException {
		Field field = Navigator.class.getDeclaredField(name);
		field.setAccessible(true);
		field.set(null, value);
	}

	/** A button down and kept down: one frame where it is new, then held with nothing new. */
	void hold(int slot) {
		down(slot, true);
		frames(1);
		settle();
	}

	/** A held button let go of: one frame where it is up, then nothing new. */
	void release(int slot) {
		down(slot, false);
		frames(1);
		settle();
	}

	/** Moves the pointer to {@code x, y} as a pad step does, the real mouse with it, and waits for it to land. */
	void moveTo(double x, double y) {
		pointAt(x, y);
		context.runOnClient(client -> {
			try {
				setStatic("moved", true);
			} catch (ReflectiveOperationException e) {
				throw new AssertionError(e);
			}
		});
		frames(1);
		// The test harness keeps the OS pointer from the game, so the warp's landing is played in by hand.
		double[] window = context.computeOnClient(client -> new double[] {
			x * client.getWindow().getScreenWidth() / client.getWindow().getGuiScaledWidth(),
			y * client.getWindow().getScreenHeight() / client.getWindow().getGuiScaledHeight()});
		context.getInput().setCursorPos(window[0], window[1]);
		frames(3);
	}
}
