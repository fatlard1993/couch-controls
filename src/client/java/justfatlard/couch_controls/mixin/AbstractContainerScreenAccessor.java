package justfatlard.couch_controls.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
	@Accessor("leftPos")
	int couch_controls$getLeftPos();

	@Accessor("topPos")
	int couch_controls$getTopPos();

	@Invoker("getHoveredSlot")
	net.minecraft.client.gui.components.inventory.SlotWidget couch_controls$getHoveredSlot();
}
