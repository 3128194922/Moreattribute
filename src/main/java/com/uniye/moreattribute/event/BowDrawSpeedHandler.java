package com.uniye.moreattribute.event;

import com.uniye.moreattribute.MoreattributeMod;
import com.uniye.moreattribute.attribute.ModAttributes;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.UseAnim;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * {@code moreattribute:draw_speed} 的实际生效逻辑。
 *
 * <p>属性是速度倍率：1.0 保持原版，2.0 让有效使用 tick 每 tick 推进 2 点，
 * 0.5 则每两 tick 才推进 1 点。通过修改 {@code useItemRemaining} 实现，
 * 因此弓的释放力度、HUD 与满弓提示音都会读取到同一个加速后的有效 tick。</p>
 */
@Mod.EventBusSubscriber(modid = MoreattributeMod.MODID)
public final class BowDrawSpeedHandler {

    /** 客户端与服务端各自保留不足 1 tick 的小数进位。 */
    private static final Map<UUID, Double> CLIENT_CARRY = new ConcurrentHashMap<>();
    private static final Map<UUID, Double> SERVER_CARRY = new ConcurrentHashMap<>();

    private BowDrawSpeedHandler() {
    }

    @SubscribeEvent
    public static void onStart(LivingEntityUseItemEvent.Start event) {
        if (event.getEntity() instanceof Player player && isRangedWeapon(event.getItem())) {
            carryMap(player).put(player.getUUID(), 0.0D);
        }
    }

    @SubscribeEvent
    public static void onTick(LivingEntityUseItemEvent.Tick event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        UUID playerId = player.getUUID();
        Map<UUID, Double> carry = carryMap(player);
        if (!isRangedWeapon(event.getItem())) {
            carry.remove(playerId);
            return;
        }

        AttributeInstance instance = player.getAttribute(ModAttributes.DRAW_SPEED.get());
        if (instance == null) {
            carry.remove(playerId);
            return;
        }

        double speed = Math.max(ModAttributes.MIN_DRAW_SPEED,
                Math.min(ModAttributes.MAX_DRAW_SPEED, instance.getValue()));
        double extra = speed - 1.0D;
        if (Math.abs(extra) < 1.0E-6D) {
            carry.remove(playerId);
            return;
        }

        double accumulated = carry.getOrDefault(playerId, 0.0D) + extra;
        int adjust = (int) accumulated;
        if (adjust != 0) {
            event.setDuration(event.getDuration() + adjust);
            accumulated -= adjust;
        }
        carry.put(playerId, accumulated);
    }

    @SubscribeEvent
    public static void onStop(LivingEntityUseItemEvent.Stop event) {
        if (event.getEntity() instanceof Player player) {
            CLIENT_CARRY.remove(player.getUUID());
            SERVER_CARRY.remove(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onFinish(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof Player player) {
            CLIENT_CARRY.remove(player.getUUID());
            SERVER_CARRY.remove(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        CLIENT_CARRY.remove(event.getEntity().getUUID());
        SERVER_CARRY.remove(event.getEntity().getUUID());
    }

    private static Map<UUID, Double> carryMap(Player player) {
        return player.level().isClientSide() ? CLIENT_CARRY : SERVER_CARRY;
    }

    private static boolean isRangedWeapon(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof ProjectileWeaponItem) {
            return true;
        }
        UseAnim animation = stack.getUseAnimation();
        return animation == UseAnim.BOW || animation == UseAnim.CROSSBOW;
    }
}
