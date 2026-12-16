package justfatlard.couch_controls.play;

import justfatlard.couch_controls.CouchControls;
import justfatlard.pandorical.client.actions.ActionMenus;
import justfatlard.pandorical.client.keybind.KeybindManager;
import net.minecraft.client.KeyMapping;
import org.lwjgl.sdl.SDLGamepad;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Pandorical's action menus and pooled keybind slots default to the d-pad, which has nothing else to do in the world. */
public final class PandoricalKeybinds {
	private PandoricalKeybinds() {}

	/**
	 * Down and left go to the slots this server has claimed, lowest first, down getting the first
	 * as the easiest to hit without looking. A server claims whichever slots are free on it, so a
	 * fixed pair of slots could be two that nothing on this server answers to.
	 */
	private static final int[] BUTTONS_FOR_CLAIMS = {
		SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_DOWN, SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_LEFT
	};

	/**
	 * The pool slot Pandorical's notice tray holds by contract, pre-bound to N so it stops moving,
	 * which is what lets it keep d-pad right whatever else is claimed. It is the one d-pad button
	 * that names a fixed feature rather than a slot a server might claim.
	 */
	private static final int NOTICES_SLOT = 2;

	/** Before a server claims anything, and with a Pandorical too old to say: slots 1 and 2, as before. */
	private static final List<Integer> UNCLAIMED = List.of(0, 1);

	private static final boolean CLAIMS_LINKED = claimsLinked();

	private static boolean claimsLinked() {
		try {
			KeybindManager.claimedSlots();
			return true;
		} catch (LinkageError older) {
			CouchControls.LOGGER.warn("Pandorical predates claimedSlots; the d-pad stays on keybind slots 1 and 2 whatever a server claims");
			return false;
		}
	}

	/** The notice tray's key, or null if the slot has no mapping. */
	public static KeyMapping notices() {
		return KeybindManager.poolMapping(NOTICES_SLOT);
	}

	/**
	 * The slots down and left go to, in that order: what the server claims, without the tray. It
	 * changes on every join and leave, so the defaults are rebuilt when it does (see
	 * {@code PadBinds.refreshDefaults}).
	 */
	public static List<Integer> claimed() {
		if (!CLAIMS_LINKED) return UNCLAIMED;
		List<Integer> claimed = new ArrayList<>(KeybindManager.claimedSlots());
		claimed.remove(Integer.valueOf(NOTICES_SLOT));
		return claimed.isEmpty() ? UNCLAIMED : claimed;
	}

	public static void defaults(Map<String, Integer> into) {
		// Up goes to the action menus rather than to another pooled slot. One button that opens
		// every menu a server offers is worth more than one more key nobody has bound, and it is
		// the only way a pad reaches them at all: a menu's own key is matched against the keyboard,
		// which a controller never touches.
		KeyMapping menus = ActionMenus.menusKey();
		if (menus != null) into.put(menus.getName(), SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_UP);

		KeyMapping tray = notices();
		if (tray != null) into.put(tray.getName(), SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_RIGHT);

		List<Integer> claimed = claimed();
		for (int i = 0; i < BUTTONS_FOR_CLAIMS.length && i < claimed.size(); i++) {
			KeyMapping mapping = KeybindManager.poolMapping(claimed.get(i));
			if (mapping != null) into.put(mapping.getName(), BUTTONS_FOR_CLAIMS[i]);
		}
	}
}
