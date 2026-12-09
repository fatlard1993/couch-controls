package justfatlard.couch_controls.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Vanilla's repeat, for a pad bound to Repeat Recipe/Trade while the keyboard key is unbound. */
@Mixin(AbstractRecipeBookScreen.class)
public interface RecipeBookScreenInvoker {
	@Invoker("tryRepeatLastRecipe")
	boolean couch_controls$tryRepeatLastRecipe(boolean useMaxItems);
}
