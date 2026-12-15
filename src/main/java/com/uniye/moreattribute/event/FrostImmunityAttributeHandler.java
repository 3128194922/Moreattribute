package com.uniye.moreattribute.event;

import com.uniye.moreattribute.MoreattributeMod;
import com.uniye.moreattribute.attribute.DamageImmunityMath;
import com.uniye.moreattribute.attribute.ModAttributes;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MoreattributeMod.MODID)
public final class FrostImmunityAttributeHandler {
    private FrostImmunityAttributeHandler() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!event.getSource().is(DamageTypeTags.IS_FREEZING)
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }

        LivingEntity entity = event.getEntity();
        AttributeInstance attribute = entity.getAttribute(ModAttributes.FROST_IMMUNITY.get());
        if (attribute == null) {
            return;
        }

        double immunity = DamageImmunityMath.clampImmunity(attribute.getValue());
        if (immunity > 0.0D) {
            event.setAmount(DamageImmunityMath.scaleDamage(event.getAmount(), immunity));
        }
    }
}
