package dev.trashcan.client;

import dev.trashcan.TrashCan;
import dev.trashcan.mixin.ContainerScreenAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class TrashCanClient implements ClientModInitializer {
    private boolean deleteMode = false;

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof InventoryScreen inventory)) return;
            deleteMode = false;

            ScreenMouseEvents.allowMouseClick(screen).register((s, x, y, button) -> {
                if (button != 0) return true;
                if (over(inventory, x, y)) {
                    if (!deleteCarried(inventory)) deleteMode = !deleteMode;
                    return false;
                }
                if (!deleteMode) return true;
                Slot slot = slotAt(inventory, x, y);
                deleteMode = false;
                var player = Minecraft.getInstance().player;
                if (slot == null || !slot.hasItem() || slot.container != player.getInventory()) return true;
                var buf = PacketByteBufs.create();
                buf.writeVarInt(slot.index);
                ClientPlayNetworking.send(TrashCan.DELETE_SLOT, buf);
                return false;
            });

            ScreenMouseEvents.allowMouseRelease(screen).register((s, x, y, button) -> {
                if (!over(inventory, x, y)) return true;
                deleteCarried(inventory);
                return false;
            });

            ScreenEvents.afterRender(screen).register((s, graphics, mouseX, mouseY, delta) -> {
                int x = left(inventory), y = top(inventory);
                graphics.fill(x, y, x + 24, y + 24, deleteMode ? 0xFFFFC864 : 0xFF555555);
                graphics.fill(x + 1, y + 1, x + 23, y + 23, 0xFF303030);
                graphics.fill(x + 5, y + 5, x + 19, y + 7, 0xFFD9D9D9);
                graphics.fill(x + 10, y + 3, x + 14, y + 5, 0xFFD9D9D9);
                graphics.fill(x + 7, y + 8, x + 17, y + 20, 0xFF9A9A9A);
                if (over(inventory, mouseX, mouseY)) {
                    graphics.renderTooltip(Minecraft.getInstance().font,
                        Component.literal("Trash can"), mouseX, mouseY);
                }
            });
        });
    }

    private static boolean deleteCarried(InventoryScreen screen) {
        if (screen.getMenu().getCarried().isEmpty()) return false;
        ClientPlayNetworking.send(TrashCan.DELETE_CARRIED, PacketByteBufs.create());
        screen.getMenu().setCarried(ItemStack.EMPTY);
        return true;
    }

    private static int left(InventoryScreen screen) {
        return Math.max(((ContainerScreenAccessor) screen).trashcan$getLeftPos() - 28, 4);
    }

    private static int top(InventoryScreen screen) {
        ContainerScreenAccessor a = (ContainerScreenAccessor) screen;
        return a.trashcan$getTopPos() + a.trashcan$getImageHeight() - 24;
    }

    private static boolean over(InventoryScreen screen, double x, double y) {
        return x >= left(screen) && x < left(screen) + 24 && y >= top(screen) && y < top(screen) + 24;
    }

    private static Slot slotAt(InventoryScreen screen, double x, double y) {
        ContainerScreenAccessor a = (ContainerScreenAccessor) screen;
        for (Slot slot : screen.getMenu().slots) {
            int sx = a.trashcan$getLeftPos() + slot.x, sy = a.trashcan$getTopPos() + slot.y;
            if (x >= sx && x < sx + 16 && y >= sy && y < sy + 16) return slot;
        }
        return null;
    }
}
