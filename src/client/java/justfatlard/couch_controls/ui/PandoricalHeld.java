package justfatlard.couch_controls.ui;

import java.util.EnumSet;
import java.util.Set;
import justfatlard.couch_controls.CouchControls;
import justfatlard.pandorical.client.screen.HeldInput;

/**
 * A Pandorical screen that is played rather than clicked (a lock pick's dial, a screen steered
 * with the movement keys) reads what is held through HeldInput; the pad's stick and confirm button
 * are fed to it there, and while it reads, they steer the screen instead of the pointer.
 */
final class PandoricalHeld {
	private PandoricalHeld() {}

	private static final String SOURCE = "couch-controls";

	/** Whether the installed Pandorical has HeldInput; an older one throws out of the frame. */
	static boolean linked() {
		try {
			HeldInput.wanted();
			return true;
		} catch (LinkageError older) {
			CouchControls.LOGGER.warn("Pandorical predates HeldInput; a lock pick or steered screen takes the pointer from the pad instead");
			return false;
		}
	}

	static boolean wanted() {
		return HeldInput.wanted();
	}

	static void feed(boolean up, boolean down, boolean left, boolean right, boolean use) {
		Set<HeldInput.Hold> held = EnumSet.noneOf(HeldInput.Hold.class);
		if (up) held.add(HeldInput.Hold.UP);
		if (down) held.add(HeldInput.Hold.DOWN);
		if (left) held.add(HeldInput.Hold.LEFT);
		if (right) held.add(HeldInput.Hold.RIGHT);
		if (use) held.add(HeldInput.Hold.USE);
		HeldInput.feed(SOURCE, held);
	}

	static void letGo() {
		HeldInput.feed(SOURCE, EnumSet.noneOf(HeldInput.Hold.class));
	}
}
