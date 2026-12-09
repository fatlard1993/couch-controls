package justfatlard.couch_controls.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import justfatlard.couch_controls.ui.ScreenKeyboard;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/**
 * The on-screen keyboard types only into a text box that takes typing. Since 26.4 a box the arrow
 * keys reached is focused but not editing until Enter, and a keyboard opened over it typed nothing.
 */
public final class KeyboardWaitsForEditMode implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;

		context.setScreen(BoxScreen::new);
		context.waitForScreen(BoxScreen.class);

		context.runOnClient(c -> {
			BoxScreen screen = (BoxScreen) c.gui.screen();
			ComponentPath path = screen.box.nextFocusPath(new FocusNavigationEvent.ArrowNavigation(ScreenDirection.DOWN));
			if (path == null) throw new AssertionError("the box would not take arrow focus");
			screen.clearFocus();
			ComponentPath.path(screen, path).applyFocus(true);
			if (!screen.box.isFocused()) throw new AssertionError("the box did not take focus");
			if (ScreenKeyboard.focusedText(screen) != null) {
				throw new AssertionError("the pad keyboard would type into a box the arrows reached, which takes no typing until Enter");
			}

			screen.box.keyPressed(new KeyEvent(InputConstants.KEY_RETURN, 0, 0, false));
			if (ScreenKeyboard.focusedText(screen) != screen.box) {
				throw new AssertionError("after Enter the box is editing, and the pad keyboard should type into it");
			}
		});

		context.setScreen(() -> null);
		context.waitTicks(5);
	}

	private static final class BoxScreen extends Screen {
		EditBox box;

		BoxScreen() {
			super(Component.literal("box"));
		}

		@Override
		protected void init() {
			box = addRenderableWidget(new EditBox(font, width / 2 - 50, height / 2 - 10, 100, 20, Component.literal("box")));
		}
	}
}
