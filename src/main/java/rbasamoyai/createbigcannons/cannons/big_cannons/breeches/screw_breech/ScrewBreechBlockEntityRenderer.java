package rbasamoyai.createbigcannons.cannons.big_cannons.breeches.screw_breech;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import dev.engine_room.create_flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.api.client.animation.AnimationTickHolder;
import net.createmod.catnip.api.client.render.SuperByteBuffer;
import net.createmod.catnip.impl.client.render.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import rbasamoyai.createbigcannons.CBCClientCommon;
import rbasamoyai.createbigcannons.utils.CBCCachedBuffers;

public class ScrewBreechBlockEntityRenderer extends KineticBlockEntityRenderer<ScrewBreechBlockEntity> {

	public ScrewBreechBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected void renderSafe(ScrewBreechBlockEntity te, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
		super.renderSafe(te, partialTicks, ms, buffer, light, overlay);
		if (VisualizationManager.supportsVisualization(te.getLevel())) return;

		BlockState blockState = te.getBlockState();
		Direction facing = blockState.getValue(BlockStateProperties.FACING);

		float renderedScrewLockOffset = te.getRenderedBlockOffset(AnimationTickHolder.getPartialTicks());
		float heightOffset = renderedScrewLockOffset * 0.25f;
		float rotationOffset = renderedScrewLockOffset * 360.0f;
		Vector3f normal = facing.step();
		Vector3f height = new Vector3f(normal);
		height.mul(heightOffset);

		Quaternionf q = Axis.of(normal).rotationDegrees(rotationOffset);

		ms.pushPose();

		SuperByteBuffer screwLockRender = CBCCachedBuffers.partialFacing(CBCClientCommon.getScrewBreechForState(blockState), blockState, facing);
		ms.translate(height.x(), height.y(), height.z());
		ms.rotateAround(q, 0.5f, 0.5f, 0.5f);
		screwLockRender
			.light(light)
			.renderInto(ms, buffer.getBuffer(RenderTypes.solidMovingBlock()));

		ms.popPose();
	}

	@Override
	protected java.util.List<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart> getRotatingModelParts(ScrewBreechBlockEntity te, BlockState state) {
		return java.util.List.of(AllPartialModels.SHAFT_HALF.get());
	}

}
