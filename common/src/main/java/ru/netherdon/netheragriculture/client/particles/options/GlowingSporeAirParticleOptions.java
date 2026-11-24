package ru.netherdon.netheragriculture.client.particles.options;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.block.Block;
import ru.netherdon.netheragriculture.registries.NAParticleTypes;

public record GlowingSporeAirParticleOptions(Block block, BlockPos pos) implements ParticleOptions
{
    public static final Codec<GlowingSporeAirParticleOptions> CODEC = RecordCodecBuilder.create((instance) ->
        instance.group(
            BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").forGetter(GlowingSporeAirParticleOptions::block),
            BlockPos.CODEC.fieldOf("pos").forGetter(GlowingSporeAirParticleOptions::pos)
        ).apply(instance, GlowingSporeAirParticleOptions::new)
    );

    public static final ParticleOptions.Deserializer<GlowingSporeAirParticleOptions> DESERIALIZER = new ParticleOptions.Deserializer<>()
    {
        @Override
        public GlowingSporeAirParticleOptions fromCommand(ParticleType<GlowingSporeAirParticleOptions> type, StringReader reader) throws CommandSyntaxException
        {
            reader.expect(' ');
            Block source = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), reader, false).blockState().getBlock();
            reader.expect(' ');
            int x = reader.readInt();
            reader.expect(' ');
            int y = reader.readInt();
            reader.expect(' ');
            int z = reader.readInt();
            return new GlowingSporeAirParticleOptions(source, new BlockPos(x, y, z));
        }

        @Override
        public GlowingSporeAirParticleOptions fromNetwork(ParticleType<GlowingSporeAirParticleOptions> type, FriendlyByteBuf buffer)
        {
            return new GlowingSporeAirParticleOptions(buffer.readById(BuiltInRegistries.BLOCK), buffer.readBlockPos());
        }
    };

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer)
    {
        buffer.writeId(BuiltInRegistries.BLOCK, block);
        buffer.writeBlockPos(pos);
    }

    @Override
    public String writeToString()
    {
        return BuiltInRegistries.PARTICLE_TYPE.getKey(getType()) + " " + BuiltInRegistries.BLOCK.getKey(block)
            + " " + pos.getX() + " " + pos.getY() + " " + pos.getZ();
    }

    @Override
    public ParticleType<?> getType()
    {
        return NAParticleTypes.GLOWING_SPORE_AIR.value();
    }
}
