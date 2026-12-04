package ru.netherdon.netheragriculture.events;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.EnderMan;
import ru.netherdon.netheragriculture.registries.NATags;

public final class EntityEventHandler
{
    public static void spawn(Entity entity)
    {
        if (entity instanceof Mob mob && !entity.level().isClientSide
                && mob.targetSelector.getAvailableGoals().stream().noneMatch(entry -> entry.getGoal() instanceof WarpTargetGoal))
        {
            mob.targetSelector.addGoal(3, new WarpTargetGoal(mob));
        }
    }

    private static boolean hunts(Mob mob)
    {
        return mob.getType().is(NATags.WARP_HUNTERS)
                || (mob instanceof EnderMan && EntityType.ENDERMAN.is(NATags.WARP_HUNTERS));
    }

    private static boolean provokes(LivingEntity target)
    {
        return target.getActiveEffects().stream().anyMatch(effect ->
                BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect.getEffect()).is(NATags.PROVOKING_EFFECTS));
    }

    public static final class WarpTargetGoal extends NearestAttackableTargetGoal<LivingEntity>
    {
        private WarpTargetGoal(Mob hunter)
        {
            super(hunter, LivingEntity.class, 10, true, false, EntityEventHandler::provokes);
        }

        @Override
        public boolean canUse()
        {
            return hunts(this.mob) && super.canUse();
        }

        @Override
        public boolean canContinueToUse()
        {
            return hunts(this.mob) && super.canContinueToUse();
        }
    }
}
