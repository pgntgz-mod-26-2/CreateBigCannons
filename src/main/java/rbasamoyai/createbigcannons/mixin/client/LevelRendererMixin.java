package rbasamoyai.createbigcannons.mixin.client;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import rbasamoyai.createbigcannons.remix.CustomBlockDamageDisplay;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin implements CustomBlockDamageDisplay {

	@Override
	public void createbigcannons$trackCustomProgress(BlockPos pos, int damage) {
		// TODO: 26.2 moved block destruction tracking to LevelRenderState.
	}

}
