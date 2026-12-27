package dev.trashcan.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenAccessor {
    @Accessor("leftPos") int trashcan$getLeftPos();
    @Accessor("topPos") int trashcan$getTopPos();
    @Accessor("imageHeight") int trashcan$getImageHeight();
}
