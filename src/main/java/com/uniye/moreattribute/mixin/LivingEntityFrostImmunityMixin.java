package com.uniye.moreattribute.mixin;

import com.uniye.moreattribute.attribute.FrostTickAccumulator;
import com.uniye.moreattribute.attribute.ModAttributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityFrostImmunityMixin {
    @Unique
    private FrostTickAccumulator moreattribute$frostTickAccumulator = new FrostTickAccumulator();

    @ModifyArg(
            method = "aiStep",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;setTicksFrozen(I)V",
                    ordinal = 0
            ),
            index = 0
    )
    private int moreattribute$scaleFrozenTickGain(int requestedTicks) {
        LivingEntity entity = (LivingEntity) (Object) this;
        int currentTicks = entity.getTicksFrozen();
        int requestedGain = Math.max(0, requestedTicks - currentTicks);
        if (requestedGain == 0) {
            return requestedTicks;
        }

        AttributeInstance attribute = entity.getAttribute(ModAttributes.FROST_IMMUNITY.get());
        double immunity = attribute == null ? 0.0D : attribute.getValue();
        int gainedTicks = moreattribute$frostTickAccumulator.scaleGain(requestedGain, immunity);
        if (gainedTicks <= 0) {
            return currentTicks;
        }
        return Math.min(entity.getTicksRequiredToFreeze(), currentTicks + gainedTicks);
    }

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void moreattribute$resetFrozenTickProgress(CallbackInfo callback) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity.level().isClientSide
                || entity.isDeadOrDying()
                || !entity.isInPowderSnow
                || !entity.canFreeze()) {
            moreattribute$frostTickAccumulator.reset();
        }
    }
}
