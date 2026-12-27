package dev.fasthealing.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodData.class)
public abstract class FoodDataTickMixin {
    @Shadow private int tickTimer;
    @Shadow private int foodLevel;

    @Inject(method = "tick", at = @At("HEAD"))
    private void fasthealing$speedUp(Player player, CallbackInfo info) {
        if (player.level().getGameRules().getBoolean(GameRules.RULE_NATURAL_REGENERATION)
                && player.isHurt() && foodLevel >= 18) {
            tickTimer += 4;
        }
    }
}
