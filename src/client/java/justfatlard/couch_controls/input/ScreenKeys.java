package justfatlard.couch_controls.input;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;

/**
 * Keys that act only inside a screen, read off the screen's own key event, so the pad has to hand
 * them to the screen rather than hold them down.
 *
 * <p>Two: vanilla's Repeat Recipe, and Smart Recipe Book's Uses, named by its mapping because this
 * mod does not depend on that one. Sharing a pad control with a key that acts only in the world is
 * not a clash: the two never fire in the same place, which is what lets Uses default to the right
 * stick click that swaps hands in the world and does nothing in a menu.
 */
public final class ScreenKeys {
	private ScreenKeys() {}

	private static final Set<String> NAMED = Set.of("key.smart-recipe-book.uses");

	public static boolean is(Options options, KeyMapping mapping) {
		return mapping == options.keyRepeatRecipeOrTrade || NAMED.contains(mapping.getName());
	}

	/** The screen keys this game has, Repeat Recipe first. */
	public static List<KeyMapping> all(Options options) {
		List<KeyMapping> keys = new ArrayList<>();
		keys.add(options.keyRepeatRecipeOrTrade);
		for (KeyMapping mapping : options.keyMappings) {
			if (NAMED.contains(mapping.getName())) keys.add(mapping);
		}
		return keys;
	}
}
