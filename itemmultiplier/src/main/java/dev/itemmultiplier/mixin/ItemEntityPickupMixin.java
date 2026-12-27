package dev.itemmultiplier.mixin;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityPickupMixin {
    @Inject(method = "playerTouch", at = @At("HEAD"))
    private void itemmultiplier$multiply(Player player, CallbackInfo info) {
        ItemEntity item = (ItemEntity) (Object) this;
        ItemStack stack = item.getItem();
        String tag = "itemmultiplier.multiplied";
        if (item.level().isClientSide() || item.hasPickUpDelay() || item.getTags().contains(tag)
                || stack.isEmpty() || stack.isDamageableItem()) return;
        Equipable equip = Equipable.get(stack);
        if (equip != null && equip.getEquipmentSlot().isArmor()) return;

        item.addTag(tag);
        int total = stack.getCount() * 10;
        int max = stack.getMaxStackSize();
        ItemStack first = stack.copyWithCount(Math.min(total, max));
        item.setItem(first);
        // Extra full stacks go into their own drops, so none are over the limit
        for (int left = total - first.getCount(); left > 0; left -= max) {
            ItemEntity extra = new ItemEntity(item.level(), item.getX(), item.getY(), item.getZ(),
                stack.copyWithCount(Math.min(left, max)));
            extra.addTag(tag);
            extra.setNoPickUpDelay();
            item.level().addFreshEntity(extra);
        }
    }
}
