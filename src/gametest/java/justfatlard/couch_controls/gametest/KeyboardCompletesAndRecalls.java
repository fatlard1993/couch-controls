package justfatlard.couch_controls.gametest;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import justfatlard.couch_controls.input.Binds;
import justfatlard.couch_controls.ui.ScreenKeyboard;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.CharacterEvent;

/**
 * The on-screen keyboard's Tab completes a command in chat, and its Up and Down walk through what
 * was sent before, as the keyboard's own keys do.
 */
public final class KeyboardCompletesAndRecalls implements FabricClientGameTest {
	private static final String SENT = "hello from the couch";

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			FakePad pad = new FakePad(context);

			context.runOnClient(client -> client.gui.hud.getChat().addRecentChat(SENT));
			context.runOnClient(client -> client.gui.setScreen(new ChatScreen("", false)));
			context.waitForScreen(ChatScreen.class);
			context.waitTicks(2);
			context.runOnClient(client -> open(client.gui.screen()));

			press(pad, "↑");
			String recalled = value(context);
			if (!recalled.equals(SENT)) throw new AssertionError("the keyboard's up recalled '" + recalled + "', not the last line sent");
			press(pad, "↓");
			String back = value(context);
			if (!back.isEmpty()) throw new AssertionError("the keyboard's down after up left '" + back + "', not the empty line");

			context.runOnClient(client -> "/hel".codePoints()
				.forEach(c -> client.gui.screen().charTyped(new CharacterEvent(c))));
			String completed = "";
			for (int tries = 0; tries < 20 && !completed.startsWith("/help"); tries++) {
				context.waitTicks(2);
				press(pad, "Tab");
				completed = value(context);
			}
			if (!completed.startsWith("/help")) throw new AssertionError("the keyboard's Tab left '" + completed + "' uncompleted");

			context.runOnClient(client -> client.gui.setScreen(null));
		}
	}

	private static String value(ClientGameTestContext context) {
		return context.computeOnClient(client -> ((EditBox) ScreenKeyboard.focusedText(client.gui.screen())).getValue());
	}

	/** Moves the keyboard's selection onto the key labelled {@code label} and presses A on it. */
	private static void press(FakePad pad, String label) {
		try {
			Field page = ScreenKeyboard.class.getDeclaredField("page");
			Field row = ScreenKeyboard.class.getDeclaredField("row");
			Field column = ScreenKeyboard.class.getDeclaredField("column");
			page.setAccessible(true);
			row.setAccessible(true);
			column.setAccessible(true);
			List<?> rows = (List<?>) page.get(null);
			for (int r = 0; r < rows.size(); r++) {
				List<?> keys = (List<?>) rows.get(r);
				for (int c = 0; c < keys.size(); c++) {
					Method keyLabel = keys.get(c).getClass().getDeclaredMethod("label");
					keyLabel.setAccessible(true);
					if (!label.equals(keyLabel.invoke(keys.get(c)))) continue;
					row.setInt(null, r);
					column.setInt(null, c);
					pad.push(Binds.TYPE);
					return;
				}
			}
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
		throw new AssertionError("the on-screen keyboard has no " + label + " key");
	}

	private static void open(net.minecraft.client.gui.screens.Screen screen) {
		try {
			Method open = ScreenKeyboard.class.getDeclaredMethod("open", net.minecraft.client.gui.screens.Screen.class);
			open.setAccessible(true);
			open.invoke(null, screen);
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
	}
}
