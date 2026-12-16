package justfatlard.couch_controls.gametest;

import justfatlard.couch_controls.input.Binds;
import justfatlard.couch_controls.input.Gamepad;
import justfatlard.couch_controls.mixin.AbstractContainerScreenAccessor;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

/**
 * The left trigger as a modifier in an inventory: LT + A held drags a stack across slots and
 * spreads it, LT + B drops one and LT + RT + B the stack, LT + shoulders choose a hotbar slot that
 * letting go of LT swaps with the item under the pointer, and LT + Y picks a full stack in creative.
 */
public final class InventoryGesturesFromPad implements FabricClientGameTest {
	private static final int LT = Gamepad.VIRTUAL_LEFT_TRIGGER;
	private static final int RT = Gamepad.VIRTUAL_RIGHT_TRIGGER;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerConnection connection = world.getConnection();
			connection.waitForChunksRender();
			world.getServer().runOnServer(s -> {
				ServerPlayer player = connection.getServerPlayer();
				player.setGameMode(GameType.SURVIVAL);
				player.getInventory().clearContent();
				player.getInventory().setItem(9, new ItemStack(Items.COBBLESTONE, 8));
				player.getInventory().setSelectedSlot(0);
			});
			context.waitTicks(5);
			context.runOnClient(client -> client.gui.setScreen(new InventoryScreen(client.player)));
			context.waitForScreen(InventoryScreen.class);
			context.waitTicks(2);
			FakePad pad = new FakePad(context);
			pad.frames(6);

			// Pick the stack up with a plain A, then drag it over three slots with LT + A held.
			pad.moveTo(centre(context, 9)[0], centre(context, 9)[1]);
			pad.push(Binds.CLICK);
			if (carried(context) != 8) throw new AssertionError("A did not pick the stack up: carrying " + carried(context));
			pad.moveTo(centre(context, 10)[0], centre(context, 10)[1]);
			pad.hold(LT);
			pad.hold(Binds.CLICK);
			pad.moveTo(centre(context, 11)[0], centre(context, 11)[1]);
			pad.moveTo(centre(context, 12)[0], centre(context, 12)[1]);
			pad.release(Binds.CLICK);
			pad.release(LT);
			context.waitTicks(3);
			for (int slot = 10; slot <= 12; slot++) {
				int count = count(context, slot);
				if (count != 2) throw new AssertionError("LT + A dragged over three slots left " + count + " in slot " + slot + ", not 2 of 8 each");
			}
			pad.moveTo(centre(context, 9)[0], centre(context, 9)[1]);
			pad.push(Binds.CLICK);

			// Drop one, then the stack.
			pad.moveTo(centre(context, 10)[0], centre(context, 10)[1]);
			pad.hold(LT);
			pad.push(Binds.CLOSE);
			pad.release(LT);
			context.waitTicks(3);
			if (count(context, 10) != 1) throw new AssertionError("LT + B left " + count(context, 10) + " of 2, not 1");
			pad.moveTo(centre(context, 11)[0], centre(context, 11)[1]);
			pad.hold(LT);
			pad.hold(RT);
			pad.push(Binds.CLOSE);
			pad.release(RT);
			pad.release(LT);
			context.waitTicks(3);
			if (count(context, 11) != 0) throw new AssertionError("LT + RT + B left " + count(context, 11) + " of 2, not none");
			if (!(context.computeOnClient(client -> client.gui.screen()) instanceof InventoryScreen)) {
				throw new AssertionError("B with LT held closed the inventory");
			}

			// Hotbar swap: the first shoulder shows slot 1, the one in hand; the next moves to 2.
			pad.moveTo(centre(context, 12)[0], centre(context, 12)[1]);
			pad.hold(LT);
			pad.push(Binds.SCROLL_UP);
			pad.push(Binds.SCROLL_UP);
			pad.release(LT);
			context.waitTicks(3);
			if (count(context, 12) != 0 || hotbar(context, 1) != 2) {
				throw new AssertionError("LT + shoulders to hotbar slot 2 then letting go left " + count(context, 12)
					+ " under the pointer and " + hotbar(context, 1) + " in hotbar slot 2");
			}

			// Creative pick, in creative's own inventory: a full stack of what is under the pointer.
			context.runOnClient(client -> client.gui.setScreen(null));
			world.getServer().runOnServer(s -> connection.getServerPlayer().setGameMode(GameType.CREATIVE));
			context.waitTicks(5);
			context.runOnClient(client -> client.gui.setScreen(
				new CreativeModeInventoryScreen(client.player, client.player.connection.enabledFeatures(), false)));
			context.waitForScreen(CreativeModeInventoryScreen.class);
			context.waitTicks(2);
			pad.frames(6);
			pad.moveTo(centre(context, 1)[0], centre(context, 1)[1]);
			pad.hold(LT);
			pad.push(Binds.QUICK_MOVE);
			pad.release(LT);
			context.waitTicks(2);
			if (carried(context) != 64) throw new AssertionError("LT + Y in creative is carrying " + carried(context) + ", not a full stack");
			if (!(context.computeOnClient(client -> client.gui.screen()) instanceof CreativeModeInventoryScreen)) {
				throw new AssertionError("Y with LT held closed the inventory");
			}

			context.runOnClient(client -> client.gui.setScreen(null));
		}
	}

	/** Slot {@code inventoryIndex} of the player's own inventory, where the inventory screen draws it. */
	private static int[] centre(ClientGameTestContext context, int inventoryIndex) {
		return context.computeOnClient(client -> {
			AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) client.gui.screen();
			AbstractContainerScreenAccessor at = (AbstractContainerScreenAccessor) screen;
			for (Slot slot : screen.getMenu().slots) {
				if (slot.container == client.player.getInventory() && slot.getContainerSlot() == inventoryIndex && slot.isActive()) {
					return new int[] {at.couch_controls$getLeftPos() + slot.x + 8, at.couch_controls$getTopPos() + slot.y + 8};
				}
			}
			throw new AssertionError("no slot for inventory index " + inventoryIndex);
		});
	}

	private static int count(ClientGameTestContext context, int inventoryIndex) {
		return context.computeOnClient(client -> client.player.getInventory().getItem(inventoryIndex).getCount());
	}

	private static int hotbar(ClientGameTestContext context, int index) {
		return count(context, index);
	}

	private static int carried(ClientGameTestContext context) {
		return context.computeOnClient(client -> client.player.containerMenu.getCarried().getCount());
	}
}
