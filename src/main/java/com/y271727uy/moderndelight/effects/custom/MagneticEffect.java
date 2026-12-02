package com.y271727uy.moderndelight.effects.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class MagneticEffect extends MobEffect {
    private static final double RANGE = 5.0;
    private static final double RANGE_SQUARED = RANGE * RANGE;
    private static final double PULL_STRENGTH = 0.08;

    public MagneticEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xC557FF);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 5 == 0;
    }

    @Override
    public boolean applyEffectTick(net.minecraft.server.level.ServerLevel serverLevel, LivingEntity entity, int amplifier) {
        if (!(entity instanceof Player player) || !(player.level() instanceof ServerLevel level)) {
            return true;
        }
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class,
                player.getBoundingBox().inflate(RANGE),
                item -> item.isAlive() && item.distanceToSqr(player) <= RANGE_SQUARED);
        Vec3 targetPos = player.position().add(0, 0.5, 0);
        for (ItemEntity item : items) {
            Vec3 direction = targetPos.subtract(item.position());
            if (direction.lengthSqr() < 0.01) {
                continue;
            }
            Vec3 velocity = direction.normalize().scale(PULL_STRENGTH);
            item.push(velocity.x, velocity.y, velocity.z);
        }
        return true;
    }
}
