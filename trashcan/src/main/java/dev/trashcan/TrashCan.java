package dev.trashcan;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class TrashCan implements ModInitializer {
    public static final ResourceLocation DELETE_SLOT = new ResourceLocation("trashcan", "delete_slot");
    public static final ResourceLocation DELETE_CARRIED = new ResourceLocation("trashcan", "delete_carried");

    @Override
    public void onInitialize() {
        ServerPlayNetworking.registerGlobalReceiver(DELETE_SLOT, (server, player, handler, buf, sender) -> {
            int index = buf.readVarInt();
            server.execute(() -> {
                var menu = player.containerMenu;
                if (!player.isAlive() || index < 0 || index >= menu.slots.size()) return;
                Slot slot = menu.slots.get(index);
                if (slot.container != player.getInventory() || !slot.hasItem()) return;
                slot.set(ItemStack.EMPTY);
                menu.broadcastChanges();
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(DELETE_CARRIED, (server, player, handler, buf, sender) ->
            server.execute(() -> {
                if (!player.isAlive()) return;
                player.containerMenu.setCarried(ItemStack.EMPTY);
                player.containerMenu.broadcastChanges();
            }));
    }
}
