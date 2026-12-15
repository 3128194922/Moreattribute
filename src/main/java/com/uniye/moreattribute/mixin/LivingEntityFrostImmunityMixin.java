package com.uniye.moreattribute.mixin;

import com.uniye.moreattribute.attribute.DamageImmunityMath;
import com.uniye.moreattribute.attribute.ModAttributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityFrostImmunityMixin {
    @Inject(method = "canFreeze", at = @At("HEAD"), cancellable = true)
    private void moreattribute$applyFrostImmunityAttribute(CallbackInfoReturnable<Boolean> callback) {
        LivingEntity entity = (LivingEntity) (Object) this;
        AttributeInstance attribute = entity.getAttribute(ModAttributes.FROST_IMMUNITY.get());
        if (attribute != null && DamageImmunityMath.grantsImmunity(attribute.getValue())) {
            callback.setReturnValue(false);
        }
    }
}
