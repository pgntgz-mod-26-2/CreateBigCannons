package rbasamoyai.createbigcannons.effects.particles.explosions;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.particle.ICustomParticleData;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import rbasamoyai.createbigcannons.index.CBCParticleTypes;

public class FluidCloudParticleData implements ParticleOptions, ICustomParticleData<FluidCloudParticleData> {

    private static final FluidCloudParticleData INSTANCE = new FluidCloudParticleData();

    private FluidCloudParticleData() {}

    public static FluidCloudParticleData instance() { return INSTANCE; }

	private static final MapCodec<FluidCloudParticleData> CODEC = MapCodec.unit(FluidCloudParticleData::instance);
    private static final StreamCodec<? super RegistryFriendlyByteBuf, FluidCloudParticleData> STREAM_CODEC = StreamCodec.unit(INSTANCE);

	@Override public MapCodec<FluidCloudParticleData> getCodec(ParticleType<FluidCloudParticleData> type) { return CODEC; }
	@Override public StreamCodec<? super RegistryFriendlyByteBuf, FluidCloudParticleData> getStreamCodec() { return STREAM_CODEC; }

@Override public ParticleType<?> getType() { return CBCParticleTypes.FLUID_CLOUD.get(); }

}
