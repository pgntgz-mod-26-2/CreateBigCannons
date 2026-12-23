package rbasamoyai.createbigcannons.effects.particles.impacts;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.config.CBCConfigs;
import rbasamoyai.createbigcannons.multiloader.IndexPlatform;

public class SplinterParticle extends CBCBlockParticle {
	protected TextureAtlasSprite sprite1;
	protected float yaw;
	protected float pitch;

	SplinterParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, BlockState state) {
		super(level, x, y, z, xSpeed, ySpeed, zSpeed, state);
		this.roll = this.random.nextFloat() * Mth.PI;
		this.yaw = this.random.nextFloat() * - 0.5f * Mth.HALF_PI;
		this.pitch = 0;//level.getRandom().nextFloat() * - 0.5f * Mth.HALF_PI;
		this.gravity = 1f;
		this.friction = 0.99f;
		this.quadSize = 0.3f + this.random.nextFloat() * 0.1f;
		this.setSize(0.1f, 0.1f);
		this.setLifetime(30 + this.random.nextInt(8));
		var tintSource = Minecraft.getInstance().getBlockColors().getTintSource(state, 0);
		int i = tintSource != null ? tintSource.colorInWorld(state, level, BlockPos.containing(x, y, z)) : 0xFFFFFF;
		this.rCol = (float)(i >> 16 & 0xFF) / 255.0F;
		this.gCol = (float)(i >> 8 & 0xFF) / 255.0F;
		this.bCol = (float)(i & 0xFF) / 255.0F;
	}

	protected void setSecondarySprite(TextureAtlasSprite sprite) {
		this.sprite1 = sprite;
	}

    @Override
	public void tick() {
		if (this.age >= this.lifetime - 10) {
			this.alpha -= 0.1f;
		}
		super.tick();
	}

	public static class Provider implements ParticleProvider<SplinterParticleData> {
		private final SpriteSet sprites;

		public Provider(SpriteSet sprites) { this.sprites = sprites; }

		@Override
		public Particle createParticle(SplinterParticleData type, ClientLevel level, double x, double y, double z,
									   double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
			BlockState blockstate = type.state();
			if (blockstate.isAir() || blockstate.is(Blocks.MOVING_PISTON))
				return null;
			if (CBCConfigs.client().useShaderCompatibleGraphics.get()) {
				level.addParticle(new CBCBlockParticleData(blockstate), x, y, z, xSpeed, ySpeed, zSpeed);
				return null;
			}
			SplinterParticle particle = new SplinterParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, blockstate);
			IndexPlatform.updateSprite(particle, blockstate, BlockPos.containing(x, y, z));
			particle.setSecondarySprite(this.sprites.get(level.getRandom()));
			return particle;
		}
	}

}
