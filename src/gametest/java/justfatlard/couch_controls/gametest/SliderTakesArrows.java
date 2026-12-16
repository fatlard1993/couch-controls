package justfatlard.couch_controls.gametest;

import justfatlard.couch_controls.input.Binds;
import justfatlard.couch_controls.ui.Navigator;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * A on a slider takes hold of it without moving it, where a click on its middle jumped the value
 * there, and the d-pad sideways then moves it a notch at a time as the arrow keys do.
 */
public final class SliderTakesArrows implements FabricClientGameTest {
	private static final double START = 0.2;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;

		context.setScreen(SliderScreen::new);
		context.waitForScreen(SliderScreen.class);
		FakePad pad = new FakePad(context);
		context.runOnClient(client -> Navigator.reset());
		pad.frames(6);

		// The first push seats the pointer on the slider, the only thing on the screen.
		pad.push(Binds.NAV_DOWN);
		pad.push(Binds.CLICK);
		double afterClick = value(context);
		if (afterClick != START) throw new AssertionError("A on a slider moved it from " + START + " to " + afterClick);

		pad.push(Binds.NAV_RIGHT);
		double afterRight = value(context);
		if (!(afterRight > START)) throw new AssertionError("right on a slider left it at " + afterRight);

		pad.push(Binds.NAV_LEFT);
		pad.push(Binds.NAV_LEFT);
		double afterLeft = value(context);
		if (!(afterLeft < START)) throw new AssertionError("left twice on a slider left it at " + afterLeft + ", from " + afterRight);

		context.setScreen(() -> null);
		context.waitTicks(5);
	}

	private static double value(ClientGameTestContext context) {
		return context.computeOnClient(client -> ((SliderScreen) client.gui.screen()).slider.value());
	}

	private static final class SliderScreen extends Screen {
		Slider slider;

		SliderScreen() {
			super(Component.literal("slider"));
		}

		@Override
		protected void init() {
			// 108 wide: a notch is 1/100 of the travel.
			slider = addRenderableWidget(new Slider(width / 2 - 54, height / 2 - 10));
		}
	}

	private static final class Slider extends AbstractSliderButton {
		Slider(int x, int y) {
			super(x, y, 108, 20, Component.literal("slider"), START);
		}

		double value() {
			return value;
		}

		@Override
		protected void updateMessage() {}

		@Override
		protected void applyValue() {}
	}
}
