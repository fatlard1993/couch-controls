package justfatlard.couch_controls.gametest;

import java.util.List;
import justfatlard.couch_controls.input.Binds;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.level.GameType;

/**
 * Each of the creative inventory's tabs is a place of its own for the pad: right from one tab
 * lands on the next, and A there opens that tab. The strip used to be one target, and A on it
 * opened whichever tab sat in its middle.
 */
public final class TabsAreTargets implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerConnection connection = world.getConnection();
			connection.waitForChunksRender();
			world.getServer().runOnServer(s -> connection.getServerPlayer().setGameMode(GameType.CREATIVE));
			context.waitTicks(5);
			context.runOnClient(client -> client.gui.setScreen(
				new CreativeModeInventoryScreen(client.player, client.player.connection.enabledFeatures(), false)));
			context.waitForScreen(CreativeModeInventoryScreen.class);
			context.waitTicks(2);

			FakePad pad = new FakePad(context);
			int[] first = context.computeOnClient(client -> centre(topTabs(client.gui.screen()).get(0)));
			int[] second = context.computeOnClient(client -> centre(topTabs(client.gui.screen()).get(1)));
			pad.pointAt(first[0], first[1]);
			pad.push(Binds.NAV_RIGHT);
			double x = FakePad.cursor("cursorX");
			double y = FakePad.cursor("cursorY");
			if (x != second[0] || y != second[1]) {
				throw new AssertionError("right from the first creative tab went to " + x + "," + y
					+ ", not the second tab at " + second[0] + "," + second[1]);
			}

			pad.push(Binds.CLICK);
			boolean opened = context.computeOnClient(client -> {
				TabNavigationBar bar = topBar(client.gui.screen());
				return bar.currentTabButton() == bar.children().get(1);
			});
			if (!opened) throw new AssertionError("A on the second creative tab did not open it");

			context.runOnClient(client -> client.gui.setScreen(null));
		}
	}

	private static int[] centre(TabButton tab) {
		return new int[] {tab.getX() + tab.getWidth() / 2, tab.getY() + tab.getHeight() / 2};
	}

	private static TabNavigationBar topBar(net.minecraft.client.gui.screens.Screen screen) {
		TabNavigationBar top = null;
		for (var child : screen.children()) {
			if (child instanceof TabNavigationBar bar && (top == null || bar.getRectangle().top() < top.getRectangle().top())) top = bar;
		}
		if (top == null) throw new AssertionError("the creative inventory has no tab strip");
		return top;
	}

	@SuppressWarnings("unchecked")
	private static List<TabButton> topTabs(net.minecraft.client.gui.screens.Screen screen) {
		return (List<TabButton>) topBar(screen).children();
	}
}
