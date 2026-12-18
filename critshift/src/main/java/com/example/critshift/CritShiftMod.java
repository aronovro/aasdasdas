package com.example.critshift;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;

public class CritShiftMod implements ClientModInitializer {
    private static boolean releasePending = false;

    @Override
    public void onInitializeClient() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!world.isClient()) return ActionResult.PASS;
            if (entity instanceof LivingEntity && isCrit(player)) {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (!mc.options.sneakKey.isPressed()) {
                    mc.options.sneakKey.setPressed(true);
                    releasePending = true;
                }
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (releasePending) {
                mc.options.sneakKey.setPressed(false);
                releasePending = false;
            }
        });
    }

    private static boolean isCrit(PlayerEntity p) {
        return p.fallDistance > 0.0F
                && !p.isOnGround()
                && !p.isClimbing()
                && !p.isTouchingWater()
                && !p.hasStatusEffect(StatusEffects.BLINDNESS)
                && !p.hasVehicle()
                && !p.isSprinting();
    }
}
