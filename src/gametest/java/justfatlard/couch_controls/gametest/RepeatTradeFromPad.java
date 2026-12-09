package justfatlard.couch_controls.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import justfatlard.couch_controls.ui.Navigator;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.GameType;

/**
 * Repeat Recipe/Trade bound to the pad repeats the trade in an open villager screen: the payment
 * goes back into the trade slots, as the keyboard's R puts it. Once with R bound on the keyboard,
 * the pad sending what R would, and once with the keyboard key unbound.
 */
public final class RepeatTradeFromPad implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			TestServerConnection connection = world.getConnection();
			connection.waitForChunksRender();

			server.runOnServer(s -> {
				ServerPlayer player = connection.getServerPlayer();
				player.setGameMode(GameType.SURVIVAL);
				player.getInventory().clearContent();
				player.getInventory().setItem(0, new ItemStack(Items.EMERALD, 32));
				ServerLevel level = player.level();
				Villager villager = EntityTypes.VILLAGER.create(level, EntitySpawnReason.COMMAND);
				villager.setPos(player.getX() + 1, player.getY(), player.getZ());
				villager.setNoAi(true);
				MerchantOffers offers = new MerchantOffers();
				offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, 1), new ItemStack(Items.BREAD), 99, 1, 0.05f));
				villager.setOffers(offers);
				level.addFreshEntity(villager);
				villager.mobInteract(player, InteractionHand.MAIN_HAND);
			});
			context.waitForScreen(MerchantScreen.class);

			// Choose the trade once, as a click on it would: that is what Repeat repeats. The buttons
			// are built when the offers arrive, a packet after the screen, inside a scroll area
			Button trade = null;
			for (int tick = 0; tick < 40 && trade == null; tick++) {
				trade = context.computeOnClient(c -> tradeButton(c.gui.screen().children()));
				if (trade == null) context.waitTick();
			}
			if (trade == null) throw new AssertionError("the villager screen has no trade button");
			Button chosen = trade;
			context.runOnClient(c -> chosen.onPress(new KeyEvent(InputConstants.KEY_RETURN, 0, 0, false)));
			waitForPayment(context, server, connection, true, "choosing the trade");

			repeatsFromPad(context, server, connection, "with R on the keyboard");

			KeyMapping repeat = context.computeOnClient(c -> c.options.keyRepeatRecipeOrTrade);
			try {
				context.runOnClient(c -> {
					repeat.setKey(InputConstants.UNKNOWN);
					KeyMapping.resetMapping();
				});
				repeatsFromPad(context, server, connection, "with the keyboard key unbound");
			} finally {
				context.runOnClient(c -> {
					repeat.setKey(repeat.getDefaultKey());
					KeyMapping.resetMapping();
				});
			}

			context.setScreen(() -> null);
		}
		context.waitTicks(10);
	}

	private static Button tradeButton(List<? extends GuiEventListener> children) {
		for (GuiEventListener child : children) {
			if (child instanceof Button button && child.getClass().getSimpleName().contains("TradeOffer")) return button;
			if (child instanceof ContainerEventHandler container) {
				Button inside = tradeButton(container.children());
				if (inside != null) return inside;
			}
		}
		return null;
	}

	/** Empty the payment slot, then press Repeat as the pad does: the payment must come back. */
	private static void repeatsFromPad(ClientGameTestContext context, TestServerContext server,
			TestServerConnection connection, String how) {
		context.runOnClient(c -> c.gameMode.handleContainerInput(
			c.player.containerMenu.containerId, 0, 0, ContainerInput.QUICK_MOVE, c.player));
		waitForPayment(context, server, connection, false, "taking the payment back " + how);

		context.runOnClient(c -> Navigator.repeatRecipeOrTrade(c, c.gui.screen(), false));
		waitForPayment(context, server, connection, true, "the pad's Repeat Recipe/Trade " + how);
	}

	private static void waitForPayment(ClientGameTestContext context, TestServerContext server, TestServerConnection connection,
			boolean present, String after) {
		boolean reached = false;
		for (int tick = 0; tick < 40 && !reached; tick++) {
			reached = server.computeOnServer(s -> {
				ServerPlayer player = connection.getServerPlayer();
				if (!(player.containerMenu instanceof MerchantMenu menu)) {
					throw new AssertionError("the villager screen closed");
				}
				return menu.getSlot(0).getItem().is(Items.EMERALD) == present;
			});
			if (!reached) context.waitTick();
		}
		if (!reached) {
			throw new AssertionError("after " + after + ", the payment slot is "
				+ (present ? "still empty" : "still full"));
		}
	}
}
