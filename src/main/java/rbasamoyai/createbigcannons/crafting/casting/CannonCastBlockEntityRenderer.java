package rbasamoyai.createbigcannons.crafting.casting;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.createmod.catnip.platform.CatnipServices;
import net.createmod.catnip.impl.client.render.MultiBufferSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

public class CannonCastBlockEntityRenderer extends AbstractCannonCastBlockEntityRenderer {

	public CannonCastBlockEntityRenderer(BlockEntityRendererProvider.Context context) { super(context); }

	@Override
    protected void renderFluidBox(AbstractCannonCastBlockEntity cast, float width, float height, MultiBufferSource buffers, PoseStack stack, int light) {
        if (!(cast instanceof CannonCastBlockEntity castc))
            return;
        FluidStack fstack = castc.fluid.getFluid();
        if (!fstack.isEmpty())
            net.createmod.catnip.api.client.render.FluidRenderHelper.renderFluidBox(fstack.getFluid().defaultFluidState(), 0f, 0f, 0f, width, height, width,
                buffers, stack, light, false, true);
    }

	@Override
	protected void renderPreview(PoseStack ms, float alpha, VertexConsumer vCons, BlockState state, int light, BlockPos pos) {
		RandomSource rand = RandomSource.create(42L);
		BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
		List<BlockStateModelPart> parts = new ArrayList<>();
		model.collectParts(rand, parts);

		for (BlockStateModelPart part : parts) {
			for (Direction dir : Direction.values()) {
				renderQuadList(ms.last(), vCons, 1f, 1f, 1f, alpha, part.getQuads(dir), light);
			}
			renderQuadList(ms.last(), vCons, 1f, 1f, 1f, alpha, part.getQuads(null), light);
		}
	}

	// Taken from GhostBlockRenderer.TransparentGhostBlockRenderer
	private static void renderQuadList(PoseStack.Pose pose, VertexConsumer consumer, float red, float green, float blue, float alpha, List<BakedQuad> quads, int packedLight) {
		for (BakedQuad quad : quads) {
			float f;
			float f1;
			float f2;
			if (quad.materialInfo().tintIndex() != -1) {
				f = Mth.clamp(red, 0.0F, 1.0F);
				f1 = Mth.clamp(green, 0.0F, 1.0F);
				f2 = Mth.clamp(blue, 0.0F, 1.0F);
			} else {
				f = 1.0F;
				f1 = 1.0F;
				f2 = 1.0F;
			}

			com.mojang.blaze3d.vertex.QuadInstance instance = new com.mojang.blaze3d.vertex.QuadInstance();
			instance.setColor(net.minecraft.util.ARGB.colorFromFloat(alpha, f, f1, f2));
			instance.setLightCoords(packedLight);
			instance.setOverlayCoords(OverlayTexture.NO_OVERLAY);
			consumer.putBakedQuad(pose, quad, instance);
		}
	}

}
