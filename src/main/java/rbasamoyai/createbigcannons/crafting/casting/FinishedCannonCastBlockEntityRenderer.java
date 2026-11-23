package rbasamoyai.createbigcannons.crafting.casting;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import net.createmod.catnip.api.client.render.SuperByteBuffer;
import net.createmod.catnip.impl.client.render.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.index.CBCBlockPartials;
import rbasamoyai.createbigcannons.utils.CBCCachedBuffers;

public class FinishedCannonCastBlockEntityRenderer extends SafeBlockEntityRenderer<FinishedCannonCastBlockEntity> {

	public FinishedCannonCastBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
		super();
	}

	@Override
	protected void renderSafe(FinishedCannonCastBlockEntity te, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
		if (!te.isCentralBlock()) return;
		ms.pushPose();

		BlockState state = te.getBlockState();

		SuperByteBuffer castRender = CBCCachedBuffers.partial(CBCBlockPartials.cannonCastFor(te.getRenderedShape()), state);
		ms.translate(1, 0, 1);
		castRender
			.light(light)
			.renderInto(ms, buffer.getBuffer(RenderTypes.solidMovingBlock()));

		ms.popPose();
	}

}
