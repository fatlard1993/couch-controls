package justfatlard.couch_controls.gametest;

import justfatlard.couch_controls.CouchSettings;
import justfatlard.couch_controls.input.Binds;
import justfatlard.couch_controls.play.SneakSuggestion;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConfirmScreen;

/**
 * The first time the pad plays, it offers to make Sneak a toggle, once: A on the offer's yes sets
 * the game's Sneak to Toggle, and it is not asked again.
 */
public final class OffersToggleSneak implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;
		boolean askedBefore = context.computeOnClient(client -> CouchSettings.get(CouchSettings.Toggle.SNEAK_ASKED));
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			context.runOnClient(client -> {
				CouchSettings.set(CouchSettings.Toggle.SNEAK_ASKED, false);
				client.options.toggleCrouch().set(false);
				SneakSuggestion.offer(client);
			});
			if (!context.computeOnClient(client -> client.gui.screen() instanceof ConfirmScreen)) {
				throw new AssertionError("the pad's first play did not offer Toggle Sneak");
			}

			FakePad pad = new FakePad(context);
			pad.frames(6);
			int[] yes = context.computeOnClient(client -> {
				for (var child : client.gui.screen().children()) {
					if (child instanceof Button button && button.getMessage().getString().equals("Toggle")) {
						return new int[] {button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2};
					}
				}
				throw new AssertionError("the offer has no Toggle button");
			});
			pad.pointAt(yes[0], yes[1]);
			pad.push(Binds.CLICK);
			if (!context.computeOnClient(client -> client.options.toggleCrouch().get())) {
				throw new AssertionError("A on Toggle left Sneak held rather than toggled");
			}
			if (context.computeOnClient(client -> client.gui.screen()) != null) throw new AssertionError("the offer stayed open after it was answered");

			context.runOnClient(client -> {
				client.options.toggleCrouch().set(false);
				SneakSuggestion.offer(client);
			});
			if (context.computeOnClient(client -> client.gui.screen()) != null) throw new AssertionError("Toggle Sneak was offered a second time");
		} finally {
			context.runOnClient(client -> {
				client.options.toggleCrouch().set(false);
				CouchSettings.set(CouchSettings.Toggle.SNEAK_ASKED, askedBefore);
			});
		}
	}
}
