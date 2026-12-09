package justfatlard.couch_controls.mixin;

import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Vanilla's repeat, for a pad bound to Repeat Recipe/Trade while the keyboard key is unbound. */
@Mixin(MerchantScreen.class)
public interface MerchantScreenInvoker {
	@Invoker("tryRepeatTrade")
	boolean couch_controls$tryRepeatTrade();
}
