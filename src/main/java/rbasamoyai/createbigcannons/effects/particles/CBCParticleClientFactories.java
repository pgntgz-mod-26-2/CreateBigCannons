package rbasamoyai.createbigcannons.effects.particles;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import rbasamoyai.createbigcannons.effects.particles.explosions.BlastWaveEffectParticle;
import rbasamoyai.createbigcannons.effects.particles.explosions.CannonBlastWaveEffectParticleData;
import rbasamoyai.createbigcannons.effects.particles.explosions.FlakCloudParticle;
import rbasamoyai.createbigcannons.effects.particles.explosions.FlakCloudParticleData;
import rbasamoyai.createbigcannons.effects.particles.explosions.FluidCloudParticle;
import rbasamoyai.createbigcannons.effects.particles.explosions.FluidCloudParticleData;
import rbasamoyai.createbigcannons.effects.particles.explosions.ShellBlastWaveEffectParticleData;
import rbasamoyai.createbigcannons.effects.particles.explosions.ShellExplosionCloudParticle;
import rbasamoyai.createbigcannons.effects.particles.explosions.ShellExplosionCloudParticleData;
import rbasamoyai.createbigcannons.effects.particles.explosions.ShrapnelCloudParticle;
import rbasamoyai.createbigcannons.effects.particles.explosions.ShrapnelCloudParticleData;
import rbasamoyai.createbigcannons.effects.particles.impacts.CBCBlockParticle;
import rbasamoyai.createbigcannons.effects.particles.impacts.CBCBlockParticleData;
import rbasamoyai.createbigcannons.effects.particles.impacts.DebrisMatterParticle;
import rbasamoyai.createbigcannons.effects.particles.impacts.DebrisMatterParticleData;
import rbasamoyai.createbigcannons.effects.particles.impacts.DebrisSmokeBurstParticle;
import rbasamoyai.createbigcannons.effects.particles.impacts.DebrisSmokeBurstParticleData;
import rbasamoyai.createbigcannons.effects.particles.impacts.GlassBurstParticle;
import rbasamoyai.createbigcannons.effects.particles.impacts.GlassBurstParticleData;
import rbasamoyai.createbigcannons.effects.particles.impacts.GlassShardParticle;
import rbasamoyai.createbigcannons.effects.particles.impacts.GlassShardParticleData;
import rbasamoyai.createbigcannons.effects.particles.impacts.LeafBurstParticle;
import rbasamoyai.createbigcannons.effects.particles.impacts.LeafBurstParticleData;
import rbasamoyai.createbigcannons.effects.particles.impacts.LeafParticle;
import rbasamoyai.createbigcannons.effects.particles.impacts.LeafParticleData;
import rbasamoyai.createbigcannons.effects.particles.impacts.SparkBurstParticle;
import rbasamoyai.createbigcannons.effects.particles.impacts.SparkBurstParticleData;
import rbasamoyai.createbigcannons.effects.particles.impacts.SparkParticle;
import rbasamoyai.createbigcannons.effects.particles.impacts.SparkParticleData;
import rbasamoyai.createbigcannons.effects.particles.impacts.SplinterBurstParticle;
import rbasamoyai.createbigcannons.effects.particles.impacts.SplinterBurstParticleData;
import rbasamoyai.createbigcannons.effects.particles.impacts.SplinterParticle;
import rbasamoyai.createbigcannons.effects.particles.impacts.SplinterParticleData;
import rbasamoyai.createbigcannons.effects.particles.plumes.AutocannonPlumeParticle;
import rbasamoyai.createbigcannons.effects.particles.plumes.AutocannonPlumeParticleData;
import rbasamoyai.createbigcannons.effects.particles.plumes.BigCannonPlumeParticle;
import rbasamoyai.createbigcannons.effects.particles.plumes.BigCannonPlumeParticleData;
import rbasamoyai.createbigcannons.effects.particles.plumes.DropMortarPlumeParticle;
import rbasamoyai.createbigcannons.effects.particles.plumes.DropMortarPlumeParticleData;
import rbasamoyai.createbigcannons.effects.particles.smoke.CannonSmokeParticle;
import rbasamoyai.createbigcannons.effects.particles.smoke.CannonSmokeParticleData;
import rbasamoyai.createbigcannons.effects.particles.smoke.DebrisSmokeParticle;
import rbasamoyai.createbigcannons.effects.particles.smoke.DebrisSmokeParticleData;
import rbasamoyai.createbigcannons.effects.particles.smoke.FallbackCannonSmokeParticle;
import rbasamoyai.createbigcannons.effects.particles.smoke.FallbackCannonSmokeParticleData;
import rbasamoyai.createbigcannons.effects.particles.smoke.FlakSmokeParticle;
import rbasamoyai.createbigcannons.effects.particles.smoke.FlakSmokeParticleData;
import rbasamoyai.createbigcannons.effects.particles.smoke.GasCloudParticle;
import rbasamoyai.createbigcannons.effects.particles.smoke.GasCloudParticleData;
import rbasamoyai.createbigcannons.effects.particles.smoke.QuickFiringBreechSmokeParticle;
import rbasamoyai.createbigcannons.effects.particles.smoke.QuickFiringBreechSmokeParticleData;
import rbasamoyai.createbigcannons.effects.particles.smoke.ShellExplosionSmokeParticle;
import rbasamoyai.createbigcannons.effects.particles.smoke.ShellExplosionSmokeParticleData;
import rbasamoyai.createbigcannons.effects.particles.smoke.ShrapnelSmokeParticle;
import rbasamoyai.createbigcannons.effects.particles.smoke.ShrapnelSmokeParticleData;
import rbasamoyai.createbigcannons.effects.particles.smoke.SmokeShellSmokeParticle;
import rbasamoyai.createbigcannons.effects.particles.smoke.SmokeShellSmokeParticleData;
import rbasamoyai.createbigcannons.effects.particles.smoke.TrailSmokeParticle;
import rbasamoyai.createbigcannons.effects.particles.smoke.TrailSmokeParticleData;
import rbasamoyai.createbigcannons.effects.particles.splashes.ProjectileSplashParticle;
import rbasamoyai.createbigcannons.effects.particles.splashes.ProjectileSplashParticleData;
import rbasamoyai.createbigcannons.effects.particles.splashes.SplashSprayParticle;
import rbasamoyai.createbigcannons.effects.particles.splashes.SplashSprayParticleData;
import rbasamoyai.createbigcannons.index.CBCParticleTypes;
import rbasamoyai.createbigcannons.munitions.big_cannon.fluid_shell.FluidBlobParticle;
import rbasamoyai.createbigcannons.munitions.big_cannon.fluid_shell.FluidBlobParticleData;

public final class CBCParticleClientFactories {

    private CBCParticleClientFactories() {}

    @SuppressWarnings("unchecked")
    private static <T extends ParticleOptions> ParticleType<T> typeOf(CBCParticleTypes entry) {
        return (ParticleType<T>) entry.get();
    }

    public static void register(RegisterParticleProvidersEvent event) {
        event.registerSpecial(typeOf(CBCParticleTypes.AUTOCANNON_PLUME), new AutocannonPlumeParticle.Provider());
        event.registerSpecial(typeOf(CBCParticleTypes.BIG_CANNON_PLUME), new BigCannonPlumeParticle.Provider());
        event.registerSpecial(typeOf(CBCParticleTypes.BLOCK), new CBCBlockParticle.Provider());
        event.registerSpecial(typeOf(CBCParticleTypes.CANNON_BLAST_WAVE), new BlastWaveEffectParticle.CannonBlastProvider());
        event.registerSpriteSet(typeOf(CBCParticleTypes.CANNON_SMOKE), CannonSmokeParticle.Provider::new);
        event.registerSpriteSet(typeOf(CBCParticleTypes.CANNON_SMOKE_FALLBACK), FallbackCannonSmokeParticle.Provider::new);
        event.registerSpecial(typeOf(CBCParticleTypes.DEBRIS_MATTER), new DebrisMatterParticle.Provider());
        event.registerSpriteSet(typeOf(CBCParticleTypes.DEBRIS_SMOKE), DebrisSmokeParticle.Provider::new);
        event.registerSpecial(typeOf(CBCParticleTypes.DEBRIS_SMOKE_BURST), new DebrisSmokeBurstParticle.Provider());
        event.registerSpecial(typeOf(CBCParticleTypes.DROP_MORTAR_PLUME), new DropMortarPlumeParticle.Provider());
        event.registerSpecial(typeOf(CBCParticleTypes.FLAK_CLOUD), new FlakCloudParticle.Provider());
        event.registerSpriteSet(typeOf(CBCParticleTypes.FLAK_SMOKE), FlakSmokeParticle.Provider::new);
        event.registerSpecial(typeOf(CBCParticleTypes.FLUID_BLOB), new FluidBlobParticle.Provider());
        event.registerSpecial(typeOf(CBCParticleTypes.FLUID_CLOUD), new FluidCloudParticle.Provider());
        event.registerSpriteSet(typeOf(CBCParticleTypes.GAS_CLOUD), GasCloudParticle.Provider::new);
        event.registerSpecial(typeOf(CBCParticleTypes.GLASS_BURST), new GlassBurstParticle.Provider());
        event.registerSpriteSet(typeOf(CBCParticleTypes.GLASS_SHARD), GlassShardParticle.Provider::new);
        event.registerSpriteSet(typeOf(CBCParticleTypes.LEAF), LeafParticle.Provider::new);
        event.registerSpecial(typeOf(CBCParticleTypes.LEAF_BURST), new LeafBurstParticle.Provider());
        event.registerSpecial(typeOf(CBCParticleTypes.PROJECTILE_SPLASH), new ProjectileSplashParticle.Provider());
        event.registerSpecial(typeOf(CBCParticleTypes.QUICK_FIRING_BREECH_SMOKE), new QuickFiringBreechSmokeParticle.Provider());
        event.registerSpecial(typeOf(CBCParticleTypes.SHELL_BLAST_WAVE), new BlastWaveEffectParticle.ShellBlastProvider());
        event.registerSpecial(typeOf(CBCParticleTypes.SHELL_EXPLOSION_CLOUD), new ShellExplosionCloudParticle.Provider());
        event.registerSpriteSet(typeOf(CBCParticleTypes.SHELL_EXPLOSION_SMOKE), ShellExplosionSmokeParticle.Provider::new);
        event.registerSpecial(typeOf(CBCParticleTypes.SHRAPNEL_CLOUD), new ShrapnelCloudParticle.Provider());
        event.registerSpriteSet(typeOf(CBCParticleTypes.SHRAPNEL_SMOKE), ShrapnelSmokeParticle.Provider::new);
        event.registerSpriteSet(typeOf(CBCParticleTypes.SMOKE_SHELL_SMOKE), SmokeShellSmokeParticle.Provider::new);
        event.registerSpecial(typeOf(CBCParticleTypes.SPARK), new SparkParticle.Provider());
        event.registerSpecial(typeOf(CBCParticleTypes.SPARK_BURST), new SparkBurstParticle.Provider());
        event.registerSpriteSet(typeOf(CBCParticleTypes.SPLASH_SPRAY), SplashSprayParticle.Provider::new);
        event.registerSpriteSet(typeOf(CBCParticleTypes.SPLINTER), SplinterParticle.Provider::new);
        event.registerSpecial(typeOf(CBCParticleTypes.SPLINTER_BURST), new SplinterBurstParticle.Provider());
        event.registerSpriteSet(typeOf(CBCParticleTypes.TRAIL_SMOKE), TrailSmokeParticle.Provider::new);
    }
}
