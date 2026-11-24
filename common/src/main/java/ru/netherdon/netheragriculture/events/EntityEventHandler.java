package ru.netherdon.netheragriculture.events;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enderman;
import ru.netherdon.netheragriculture.registries.NATags;

public final class EntityEventHandler
{
    public static void spawn(Entity entity)
    {
        if (entity instanceof Mob mob && !entity.level().isClientSide()
                && mob.targetSelector.getAvailableGoals().stream().noneMatch(entry -> entry.getGoal() instanceof WarpTargetGoal))
        {
            mob.targetSelector.addGoal(3, new WarpTargetGoal(mob));
        }
    }

    static boolean hunts(Mob mob)
    {
        return mob.getType().builtInRegistryHolder().is(NATags.WARP_HUNTERS)
                || (mob instanceof Enderman && EntityTypes.ENDERMAN.builtInRegistryHolder().is(NATags.WARP_HUNTERS));
    }

    private static boolean provokes(LivingEntity target)
    {
        return target.getActiveEffects().stream().anyMatch(effect -> effect.getEffect().is(NATags.PROVOKING_EFFECTS));
    }

    public static final class WarpTargetGoal extends NearestAttackableTargetGoal<LivingEntity>
    {
        private WarpTargetGoal(Mob hunter)
        {
            super(hunter, LivingEntity.class, 10, true, false,
                    (target, level) -> target instanceof LivingEntity living && provokes(living));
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
