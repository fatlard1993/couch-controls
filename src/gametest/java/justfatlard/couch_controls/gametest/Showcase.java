package justfatlard.couch_controls.gametest;

import justfatlard.couch_controls.ui.ScreenKeyboard;
import justfatlard.pandorical.gametest.Pictures;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.core.BlockPos;

/**
 * The picture for the readme and the mod page: a sign being written from the pad, the on-screen
 * keyboard up over it with a key picked out, as a sign opens it when the pad is in hand.
 */
public final class Showcase implements FabricClientGameTest {
	private static final long SEED = 20261005L;

	@Override
	public void runTest(ClientGameTestContext context) {
		// Only a picture comes of this, so without -Ppictures its world is not built at all.
		if (!Pictures.wanted()) return;
		try (TestSingleplayerContext world = Pictures.world(context, SEED)) {
			TestServerContext server = world.getServer();
			TestServerConnection connection = world.getConnection();
			Pictures.stage(context, server, Pictures.MORNING);

			BlockPos at = server.computeOnServer(s -> {
				BlockPos spawn = connection.getServerPlayer().blockPosition();
				return Pictures.dryGround(s.overworld(), spawn.getX(), spawn.getZ(), 16);
			});
			if (at == null) throw new AssertionError("no dry ground near spawn");
			server.runCommand("setblock %d %d %d minecraft:oak_sign[rotation=0]".formatted(at.getX(), at.getY(), at.getZ()));
			Pictures.open(context, server, connection, at);

			context.runOnClient(client -> {
				if (!(client.gui.screen() instanceof AbstractSignEditScreen sign)) {
					throw new AssertionError("using the sign opened " + client.gui.screen() + ", not its editor");
				}
				ScreenKeyboard.screenOpened(sign);
				"Home".codePoints().forEach(c -> sign.charTyped(new CharacterEvent(c)));
			});
			FakePad pad = new FakePad(context);
			// Down to the next line, then across the keys to the letter it is about to type.
			pad.axis("leftY", 1f);
			pad.frames(1);
			pad.axis("leftY", 0f);
			pad.frames(3);
			pad.axis("leftX", 1f);
			pad.frames(1);
			pad.axis("leftX", 0f);
			pad.frames(3);
			Pictures.shoot(context, connection, "sign-keyboard");
		}
	}
}
