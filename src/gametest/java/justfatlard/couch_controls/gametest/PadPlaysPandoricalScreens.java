package justfatlard.couch_controls.gametest;

import java.lang.reflect.Field;
import justfatlard.couch_controls.input.Binds;
import justfatlard.couch_controls.input.Gamepad;
import justfatlard.couch_controls.ui.Navigator;
import justfatlard.pandorical.api.ComponentBuilder;
import justfatlard.pandorical.api.ComponentType;
import justfatlard.pandorical.api.PandoricalApi;
import justfatlard.pandorical.api.PixelCanvas;
import justfatlard.pandorical.api.ScreenBuilder;
import justfatlard.pandorical.client.screen.HeldInput;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * The pad on screens Pandorical draws: on one played with held keys, the stick is fed to it as a
 * held direction rather than moving the pointer, and is let go of when the screen closes; on a
 * canvas, the d-pad steps the pointer one cell at a time. The pad is set by hand and handed to the
 * navigator frame by frame, since no pad is plugged in here.
 */
public final class PadPlaysPandoricalScreens implements FabricClientGameTest {
	private static final String KEYS = "couch-controls-gametest:keys";
	private static final String CANVAS = "couch-controls-gametest:canvas";

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;
		Gamepad pad = new Gamepad();
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerConnection connection = world.getConnection();
			connection.waitForChunksRender();

			world.getServer().runOnServer(s -> PandoricalApi.screens().open(connection.getServerPlayer(), new ScreenBuilder(KEYS)
				.size(40, 20).component(new ComponentBuilder("keys", ComponentType.KEYS)).build()));
			context.waitTicks(10);
			set(pad, "leftX", -1f);
			frames(context, pad, 3);
			if (!context.computeOnClient(client -> HeldInput.isHeld(HeldInput.Hold.LEFT))) throw new AssertionError("the stick held left on a keys screen did not hold left");
			context.runOnClient(client -> client.gui.setScreen(null));
			frames(context, pad, 2);
			set(pad, "leftX", 0f);
			if (context.computeOnClient(client -> HeldInput.isHeld(HeldInput.Hold.LEFT))) throw new AssertionError("left stayed held after the keys screen closed");

			world.getServer().runOnServer(s -> PandoricalApi.screens().open(connection.getServerPlayer(), new ScreenBuilder(CANVAS)
				.size(40, 40)
				.component(new ComponentBuilder("canvas", ComponentType.PIXEL_CANVAS).bounds(0, 0, 40, 40)
					.prop(ComponentType.PROP_CANVAS_COLUMNS, "8")
					.prop(ComponentType.PROP_CANVAS_ROWS, "8")
					.prop(ComponentType.PROP_CANVAS_PALETTE, "#FF000000,#FFFFFFFF")
					.prop(ComponentType.PROP_CANVAS_PIXELS, PixelCanvas.encode(new byte[64]))
					.prop(ComponentType.PROP_CANVAS_INK, "1")
					.prop(ComponentType.PROP_CANVAS_BRUSH, "1")
					.prop(ComponentType.PROP_CANVAS_ACK, "0"))
				.build()));
			context.waitTicks(10);
			// The first push seats the pointer on the canvas; the next steps across it.
			push(context, pad, Binds.NAV_RIGHT);
			double before = cursor("cursorX");
			push(context, pad, Binds.NAV_RIGHT);
			double moved = cursor("cursorX") - before;
			if (moved != 5) throw new AssertionError("the d-pad on a canvas of 5 pixel cells moved the pointer " + moved + " pixels, not one cell");
		}
		context.waitTicks(10);
	}

	private static void push(ClientGameTestContext context, Gamepad pad, int slot) {
		down(pad, slot, true);
		frames(context, pad, 1);
		down(pad, slot, false);
		frames(context, pad, 2);
	}

	private static void frames(ClientGameTestContext context, Gamepad pad, int count) {
		for (int i = 0; i < count; i++) {
			context.runOnClient(client -> Navigator.onFrame(pad, client, 0.05f));
			context.waitTicks(1);
		}
	}

	private static void down(Gamepad pad, int slot, boolean down) {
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

	private static void set(Gamepad pad, String axis, float value) {
		try {
			Field field = Gamepad.class.getDeclaredField(axis);
			field.setAccessible(true);
			field.setFloat(pad, value);
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
	}

	private static double cursor(String name) {
		try {
			Field field = Navigator.class.getDeclaredField(name);
			field.setAccessible(true);
			return field.getDouble(null);
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
	}
}
