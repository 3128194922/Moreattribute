package com.uniye.moreattribute.mixin;

import com.uniye.moreattribute.attribute.DamageImmunityMath;
import com.uniye.moreattribute.attribute.ModAttributes;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityFireImmunityMixin {
    @Inject(method = "fireImmune", at = @At("RETURN"), cancellable = true)
    private void moreattribute$applyFireImmunityAttribute(CallbackInfoReturnable<Boolean> callback) {
        Entity entity = (Entity) (Object) this;
        if (!(entity instanceof LivingEntity livingEntity)) {
            return;
        }

        AttributeInstance attribute = livingEntity.getAttribute(ModAttributes.FIRE_IMMUNITY.get());
        if (attribute != null) {
            callback.setReturnValue(DamageImmunityMath.grantsImmunity(attribute.getValue()));
        }
    }

    @Inject(method = "isInvulnerableTo", at = @At("RETURN"), cancellable = true)
    private void moreattribute$allowFireVulnerability(DamageSource source,
                                                      CallbackInfoReturnable<Boolean> callback) {
        if (!callback.getReturnValue() || !source.is(DamageTypeTags.IS_FIRE)) {
            return;
        }

        Entity entity = (Entity) (Object) this;
        if (!(entity instanceof LivingEntity livingEntity) || entity.isRemoved()) {
            return;
        }
        if (entity.isInvulnerable()
                && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && !source.isCreativePlayer()) {
            return;
        }

        AttributeInstance immunity = livingEntity.getAttribute(ModAttributes.FIRE_IMMUNITY.get());
        AttributeInstance vulnerability = livingEntity.getAttribute(ModAttributes.FIRE_VULNERABILITY.get());
        if (immunity == null || vulnerability == null
                || !DamageImmunityMath.grantsImmunity(immunity.getValue())
                || DamageImmunityMath.clampVulnerability(vulnerability.getValue()) <= 0.0D) {
            return;
        }

        callback.setReturnValue(false);
    }
}
