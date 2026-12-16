package justfatlard.couch_controls.ui;

import justfatlard.couch_controls.CouchControls;
import justfatlard.couch_controls.Driver;
import justfatlard.couch_controls.input.Binds;
import justfatlard.pandorical.client.actions.ActionMenus;

/**
 * A key button in one of Pandorical's action menus keeps its key down while the button that
 * pressed it is held, but Pandorical sees only the mouse and keyboard. The pad's A is named to it
 * here, so sneak pressed from a menu with A is held for as long as A is.
 */
public final class PandoricalMenuHold {
	private PandoricalMenuHold() {}

	public static void register() {
		try {
			ActionMenus.holdWhile(CouchControls.MOD_ID, () -> Driver.gamepad().isDown(Binds.CLICK));
		} catch (LinkageError older) {
			CouchControls.LOGGER.warn("Pandorical predates held menu keys; a key pressed from an action menu with A is let go at once");
		}
	}
}
