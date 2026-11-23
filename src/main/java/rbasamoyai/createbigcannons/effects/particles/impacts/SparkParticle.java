package rbasamoyai.createbigcannons.effects.particles.impacts;

import org.joml.Vector3f;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class SparkParticle extends Particle {

	SparkParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, float r, float g, float b) {
		super(level, x, y, z);
		this.xd = dx;
		this.yd = dy;
		this.zd = dz;
		this.gravity = 0.5f;
		this.friction = 0.8f;
	}

	@Override public ParticleRenderType getGroup() { return ParticleRenderType.NO_RENDER; }

	@Override
	public int getLightCoords(float partialTick) {
		float progress = 1 - Mth.clamp((this.age + partialTick) / (float) this.lifetime, 0, 1);
		float brightness = Math.max(0.75f, progress * progress * progress * progress);

		int i = super.getLightCoords(partialTick);
		int j = i & 0xFF;
		int k = i >> 16 & 0xFF;
		j += (int)(brightness * 240f);
		if (j > 240)
			j = 240;
		return j | k << 16;
	}

	public static class Provider implements ParticleProvider<SparkParticleData> {
		@Override
		public Particle createParticle(SparkParticleData type, ClientLevel level, double x, double y, double z,
									   double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
			Vector3f color = type.color();
			SparkParticle particle = new SparkParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, color.x(), color.y(), color.z());
			int lifetime = 12 + level.getRandom().nextInt(12);
			particle.setLifetime(lifetime);
			return particle;
		}
	}

}
