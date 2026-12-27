package dev.bigmobs.mixin;

import dev.bigmobs.BigMobs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Unique private static boolean bigmobs$splashing = false;
    @Unique private boolean bigmobs$big = false;

    @Inject(method = "getDimensions", at = @At("RETURN"), cancellable = true)
    private void bigmobs$grow(Pose pose, CallbackInfoReturnable<EntityDimensions> info) {
        if (BigMobs.enabled && (Object) this instanceof Mob) {
            info.setReturnValue(info.getReturnValue().scale(1.6F, 1.25F));
        }
    }

    // Resize mobs after they spawn or the setting changes
    @Inject(method = "tick", at = @At("TAIL"))
    private void bigmobs$refresh(CallbackInfo info) {
        if ((Object) this instanceof Mob mob && bigmobs$big != BigMobs.enabled) {
            bigmobs$big = BigMobs.enabled;
            mob.refreshDimensions();
        }
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void bigmobs$splash(DamageSource source, float amount, CallbackInfoReturnable<Boolean> info) {
        if (!BigMobs.enabled || bigmobs$splashing || !info.getReturnValue()) return;
        if (!((Object) this instanceof Mob target) || target.level().isClientSide()) return;
        if (!(source.getDirectEntity() instanceof ServerPlayer player)) return;
        float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        bigmobs$splashing = true;
        try {
            for (Mob other : target.level().getEntitiesOfClass(Mob.class,
                    target.getBoundingBox().inflate(3.5), e -> e != target && e.isAlive())) {
                other.hurt(player.damageSources().playerAttack(player), damage);
            }
        } finally {
            bigmobs$splashing = false;
        }
    }
}
