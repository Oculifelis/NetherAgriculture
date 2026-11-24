package ru.netherdon.netheragriculture.client.particles;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleGroup;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import ru.netherdon.netheragriculture.client.particles.options.GlowingSporeAirParticleOptions;

import java.util.Optional;

@OnlyIn(Dist.CLIENT)
public class GlowingSporeParticle extends TextureSheetParticle
{
    private static final float SPEED = 0.03f;
    private static final int FADE_TIME = 10;

    private final BlockPos sourcePos;
    private final Block sourceBlock;

    public GlowingSporeParticle(ClientLevel level, BlockPos sourcePos, Block sourceBlock, SpriteSet spriteSet, double x, double y, double z, double dx, double dy, double dz)
    {
        super(level, x, y - 0.125, z, dx, dy, dz);
        this.setSize(0.01F, 0.01F);
        this.pickSprite(spriteSet);
        this.quadSize *= this.random.nextFloat() * 0.6F + 0.6F;
        this.hasPhysics = false;
        this.friction = 1F;
        this.gravity = 0F;
        this.sourcePos = sourcePos;
        this.sourceBlock = sourceBlock;
        this.setColor(1f, 1f, 1f);
        this.setAlpha(0f);
    }

    @Override
    public Optional<ParticleGroup> getParticleGroup()
    {
        return Optional.of(NAParticleGroups.GLOWING_SPORES);
    }

    @Override
    public void tick()
    {
        super.tick();
        if (this.isAlive() && !this.level.getBlockState(this.sourcePos).is(this.sourceBlock))
        {
            int newAge = this.lifetime - Math.min(this.age, FADE_TIME);
            if (this.age < newAge)
            {
                this.age = newAge;
            }
        }
    }

    @Override
    public void render(VertexConsumer vertexConsumer, Camera camera, float partialTick)
    {
        float elapsed = this.age + partialTick;
        this.setAlpha(Mth.clamp(Math.min(elapsed, this.lifetime - elapsed) / FADE_TIME, 0F, 1F));

        super.render(vertexConsumer, camera, partialTick);
    }

    @Override
    protected int getLightColor(float partialTick)
    {
        int oldLight = super.getLightColor(partialTick);
        int j = oldLight & 0xff;
        int k = oldLight >> 16 & 0xff;
        j += (int)(this.alpha * 15f * 16f);
        if (j > 240)
        {
            j = 240;
        }

        return j | k << 16;
    }

    @Override
    public ParticleRenderType getRenderType()
    {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @OnlyIn(Dist.CLIENT)
    public static class GlowingSporeAirProvider implements ParticleProvider<GlowingSporeAirParticleOptions>
    {
        private final SpriteSet sprites;

        public GlowingSporeAirProvider(SpriteSet sprites)
        {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(GlowingSporeAirParticleOptions options, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed)
        {
            int lifetime = Mth.randomBetweenInclusive(level.random, 60, 100);

            var particle = new GlowingSporeParticle(level, options.pos(), options.block(), this.sprites, x, y, z, xSpeed, ySpeed, zSpeed);
            particle.setLifetime(lifetime);
            particle.xd *= SPEED;
            particle.yd *= SPEED;
            particle.zd *= SPEED;
            return particle;
        }
    }
}
