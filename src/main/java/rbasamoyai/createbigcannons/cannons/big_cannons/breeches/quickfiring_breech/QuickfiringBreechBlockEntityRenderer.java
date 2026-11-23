package rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import dev.engine_room.create_flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.api.client.render.CachedBuffers;
import net.createmod.catnip.impl.client.render.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import rbasamoyai.createbigcannons.CBCClientCommon;
import rbasamoyai.createbigcannons.index.CBCBlockPartials;
import rbasamoyai.createbigcannons.utils.CBCCachedBuffers;

public class QuickfiringBreechBlockEntityRenderer extends SafeBlockEntityRenderer<QuickfiringBreechBlockEntity> {

	public QuickfiringBreechBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
	}

	public boolean shouldRenderOffScreen(QuickfiringBreechBlockEntity blockEntity) {
		return true;
	}

	@Override
	protected void renderSafe(QuickfiringBreechBlockEntity te, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
		BlockState blockState = te.getBlockState();

		if (VisualizationManager.supportsVisualization(te.getLevel())) return;

		Direction facing = blockState.getValue(BlockStateProperties.FACING);
		Direction.Axis axis = CBCClientCommon.getRotationAxis(blockState);
		Direction blockRotation = facing.getCounterClockWise(axis);
		if (blockRotation == Direction.DOWN) blockRotation = Direction.UP;

		Quaternionf qrot;

		boolean alongFirst = blockState.getValue(QuickfiringBreechBlock.AXIS);
		if (facing.getAxis().isHorizontal() && !alongFirst) {
			Direction rotDir = facing.getAxis() == Direction.Axis.X ? Direction.UP : Direction.EAST;
			qrot = Axis.of(rotDir.step()).rotationDegrees(90f);
		} else if (facing.getAxis() == Direction.Axis.X && alongFirst) {
			qrot = Axis.of(blockRotation.step()).rotationDegrees(90f);
		} else {
			qrot = Axis.of(blockRotation.step()).rotationDegrees(0);
		}

		VertexConsumer vcons = buffer.getBuffer(RenderTypes.solidMovingBlock());

		ms.pushPose();

		float progress = te.getOpenProgress(partialTicks);
		float renderedBreechblockOffset = progress / 16.0f * 13.0f;
		Vector3f normal = blockRotation.step();
		normal.mul(renderedBreechblockOffset);

		ms.translate(normal.x(), normal.y(), normal.z());
		ms.rotateAround(qrot, 0.5f, 0.5f, 0.5f);
		CBCCachedBuffers.partialFacing(CBCClientCommon.getBreechblockForState(blockState), blockState, blockRotation)
			.light(light)
			.renderInto(ms, vcons);

		ms.popPose();
		ms.pushPose();

		float angle = progress * 90;
		Direction dir = facing.getCounterClockWise(blockRotation.getAxis());
		Vector3f normal1 = dir.step();
		Axis axis1 = Axis.of(normal1);

		ms.rotateAround(axis1.rotationDegrees(angle), 0.5f, 0.5f, 0.5f);
		CachedBuffers.block(AllBlocks.SHAFT.getDefaultState().setValue(BlockStateProperties.AXIS, axis))
			.light(light)
			.renderInto(ms, vcons);

		ms.popPose();
		ms.pushPose();

		ms.rotateAround(axis1.rotationDegrees(angle), 0.5f, 0.5f, 0.5f);
		ms.translate(normal1.x(), normal1.y(), normal1.z());
		CBCCachedBuffers.partialFacing(CBCBlockPartials.QUICKFIRING_BREECH_LEVER, blockState, dir)
			.light(light)
			.renderInto(ms, vcons);

		ms.popPose();
	}

}
