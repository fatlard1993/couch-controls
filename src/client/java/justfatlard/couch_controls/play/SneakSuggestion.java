package justfatlard.couch_controls.play;

import justfatlard.couch_controls.CouchSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.network.chat.Component;

/**
 * Sneak is the left stick click, which a thumb can hold only so long, and a good deal of the game
 * wants it held: edging along a drop, climbing a lead line. The game's own Toggle Sneak makes it
 * a click on and a click off, so the first time the pad plays, it is offered once, and the answer
 * is kept so it is never asked again.
 *
 * <p>A one-time screen rather than a toast: a toast cannot be answered from the pad, and the
 * question is asked only once, so it has to be one the player can answer there and then.
 */
public final class SneakSuggestion {
	private SneakSuggestion() {}

	/** The pad was used this frame: in the world, and not yet asked, ask. */
	public static void offer(Minecraft client) {
		if (CouchSettings.get(CouchSettings.Toggle.SNEAK_ASKED)) return;
		if (client.player == null || client.gui.screen() != null) return;
		OptionInstance<Boolean> toggle = client.options.toggleCrouch();
		CouchSettings.set(CouchSettings.Toggle.SNEAK_ASKED, true);
		// Already a toggle: nothing to offer.
		if (toggle.get()) return;

		client.gui.setScreen(new ConfirmScreen(yes -> {
			if (yes) {
				toggle.set(true);
				client.options.save();
			}
			client.gui.setScreen(null);
		},
			Component.translatable("couch-controls.sneak_toggle.title"),
			Component.translatable("couch-controls.sneak_toggle.message"),
			Component.translatable("couch-controls.sneak_toggle.yes"),
			Component.translatable("couch-controls.sneak_toggle.no")));
	}
}
