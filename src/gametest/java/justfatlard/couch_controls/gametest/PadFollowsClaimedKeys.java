package justfatlard.couch_controls.gametest;

import java.util.List;
import justfatlard.couch_controls.input.PadBinds;
import justfatlard.pandorical.client.keybind.KeybindManager;
import justfatlard.pandorical.gametest.Smoke;
import justfatlard.pandorical.protocol.KeybindDeclarationsS2C;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import org.lwjgl.sdl.SDLGamepad;

/**
 * The d-pad's keybind buttons follow the slots the server claims: down the first, left the
 * second, while right stays on the notice tray's slot. A server's claims arrive on every join, so
 * they are played in here as a server would send them.
 */
public final class PadFollowsClaimedKeys implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			List<Integer> before = context.computeOnClient(client -> KeybindManager.claimedSlots());
			try {
				context.runOnClient(client -> KeybindManager.handleDeclarations(new KeybindDeclarationsS2C(List.of(2, 5, 7))));
				context.waitTicks(3);
				expect(context, 5, SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_DOWN, "the first claimed slot");
				expect(context, 7, SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_LEFT, "the second claimed slot");
				expect(context, 2, SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_RIGHT, "the notice tray's slot");
				expect(context, 0, PadBinds.NONE, "slot 1, which this server has not claimed");
			} finally {
				context.runOnClient(client -> KeybindManager.handleDeclarations(new KeybindDeclarationsS2C(before)));
			}
		}
	}

	private static void expect(ClientGameTestContext context, int slot, int button, String what) {
		int bound = context.computeOnClient(client -> PadBinds.slotOf(KeybindManager.poolMapping(slot)));
		if (bound != button) throw new AssertionError(what + " (pool " + slot + ") is on pad control " + bound + ", not " + button);
	}
}
