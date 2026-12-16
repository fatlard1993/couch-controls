package justfatlard.couch_controls.gametest;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.BooleanSupplier;
import justfatlard.couch_controls.Driver;
import justfatlard.couch_controls.input.Binds;
import justfatlard.pandorical.client.actions.ActionMenus;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/**
 * The pad's A is one of the inputs Pandorical's action menus hold a key down for: a key button
 * pressed with A stays down while A does. Pandorical's own test holds a key from a source; this
 * one checks that the source couch-controls names answers to the pad's A, and to nothing else.
 * Read in the same client call that sets A, since the driver polls the real pad every frame.
 */
public final class PadHoldsMenuKeys implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;
		context.runOnClient(client -> {
			BooleanSupplier source = source();
			if (source == null) throw new AssertionError("couch-controls named no hold source to the action menus");
			boolean[] down = down();
			boolean was = down[Binds.CLICK];
			try {
				down[Binds.CLICK] = true;
				if (!source.getAsBoolean()) throw new AssertionError("the hold source says A is up while it is down");
				down[Binds.CLICK] = false;
				if (source.getAsBoolean()) throw new AssertionError("the hold source says A is down while it is up");
			} finally {
				down[Binds.CLICK] = was;
			}
		});
	}

	@SuppressWarnings("unchecked")
	private static BooleanSupplier source() {
		try {
			Field sources = ActionMenus.class.getDeclaredField("holdSources");
			sources.setAccessible(true);
			return ((Map<String, BooleanSupplier>) sources.get(null)).get("couch-controls");
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
	}

	private static boolean[] down() {
		try {
			Field field = Driver.gamepad().getClass().getDeclaredField("down");
			field.setAccessible(true);
			return (boolean[]) field.get(Driver.gamepad());
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
	}
}
