package rbasamoyai.createbigcannons.cannons.autocannon.recoil_spring;

import java.util.Map;

import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import dev.engine_room.create_flywheel.api.visualization.VisualizationManager;
import dev.engine_room.create_flywheel.lib.model.baked.PartialModel;
import com.mojang.math.Axis;
import net.createmod.catnip.api.client.render.CachedBuffers;
import net.createmod.catnip.api.client.render.SuperByteBuffer;
import net.minecraft.client.Minecraft;
import net.createmod.catnip.impl.client.render.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBlock;
import rbasamoyai.createbigcannons.index.CBCBlockPartials;
import rbasamoyai.createbigcannons.utils.CBCCachedBuffers;

public class AutocannonRecoilSpringRenderer extends SmartBlockEntityRenderer<AutocannonRecoilSpringBlockEntity> {

	public AutocannonRecoilSpringRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected void renderSafe(AutocannonRecoilSpringBlockEntity spring, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
		super.renderSafe(spring, partialTicks, ms, buffer, light, overlay);
		if (VisualizationManager.supportsVisualization(spring.getLevel())) return;

		BlockState state = spring.getBlockState();
		Direction facing = state.getValue(BlockStateProperties.FACING);
		SuperByteBuffer ejectorBuf = CBCCachedBuffers.partialFacing(getPartialModelForState(state), state, facing);

		Direction.Axis axis = facing.getAxis();

		float scale = spring.getAnimateOffset(partialTicks);
		float f1 = scale * 0.5f + 0.5f;

		float fx = axis == Direction.Axis.X ? f1 : 1;
		float fy = axis == Direction.Axis.Y ? f1 : 1;
		float fz = axis == Direction.Axis.Z ? f1 : 1;

		ms.pushPose();

		ms.pushPose();
		if (facing.getAxisDirection() == Direction.AxisDirection.NEGATIVE) {
			ms.rotateAround(Axis.of((axis.isVertical() ? Direction.EAST : Direction.UP).step()).rotation(Mth.PI), 0.5f, 0.5f, 0.5f);
		}
		ms.scale(fx, fy, fz);
		ejectorBuf.light(light)
			.renderInto(ms, buffer.getBuffer(RenderTypes.cutoutMovingBlock()));
		ms.popPose();

		Vector3f normal = facing.step();
		normal.mul((1 - scale) * -0.5f);
		for (Map.Entry<BlockPos, BlockState> entry : spring.toAnimate.entrySet()) {
			if (entry.getValue() == null) continue;
			ms.pushPose();
			BlockPos pos = entry.getKey();
			ms.translate(pos.getX() + normal.x(), pos.getY() + normal.y(), pos.getZ() + normal.z());
			CachedBuffers.block(entry.getValue()).light(light).renderInto(ms, buffer.getBuffer(RenderTypes.cutoutMovingBlock()));
			ms.popPose();
		}

		ms.popPose();
	}

	private static PartialModel getPartialModelForState(BlockState state) {
		return state.getBlock() instanceof AutocannonBlock cBlock
			? CBCBlockPartials.autocannonSpringFor(cBlock.getAutocannonMaterial())
			: CBCBlockPartials.CAST_IRON_AUTOCANNON_SPRING;
	}

}
