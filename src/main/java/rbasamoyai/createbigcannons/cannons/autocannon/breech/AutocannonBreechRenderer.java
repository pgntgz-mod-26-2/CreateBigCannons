package rbasamoyai.createbigcannons.cannons.autocannon.breech;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import dev.engine_room.create_flywheel.api.visualization.VisualizationManager;
import dev.engine_room.create_flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.api.client.render.CachedBuffers;
import net.createmod.catnip.impl.client.render.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBlock;
import rbasamoyai.createbigcannons.index.CBCBlockPartials;
import rbasamoyai.createbigcannons.munitions.autocannon.ammo_container.AutocannonAmmoContainerBlock;
import rbasamoyai.createbigcannons.munitions.autocannon.ammo_container.AutocannonAmmoContainerItem;

public class AutocannonBreechRenderer extends SmartBlockEntityRenderer<AbstractAutocannonBreechBlockEntity> {

	public AutocannonBreechRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected void renderSafe(AbstractAutocannonBreechBlockEntity breech, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
		super.renderSafe(breech, partialTicks, ms, buffer, light, overlay);
		if (VisualizationManager.supportsVisualization(breech.getLevel())) return;

		BlockState state = breech.getBlockState();
		Direction facing = state.getValue(AutocannonBreechBlock.FACING);

		ms.pushPose();

		if (state.getValue(AutocannonBreechBlock.HANDLE)) {
			if (breech.getSeatColor() != null) {
				ms.pushPose();
				ms.rotateAround(Axis.YP.rotationDegrees(facing.getAxis().isVertical() ? 180 : 0), 0.5f, 0.5f, 0.5f);
				rbasamoyai.createbigcannons.utils.CBCCachedBuffers.partialFacing(CBCBlockPartials.autocannonSeatFor(breech.getSeatColor()), state, facing)
					.light(light)
					.renderInto(ms, buffer.getBuffer(net.minecraft.client.renderer.rendertype.RenderTypes.cutoutMovingBlock()));
				ms.popPose();
			}
		} else {
			Vector3f normal = facing.step();
			normal.mul(breech.getAnimateOffset(partialTicks) * -0.5f);
			ms.pushPose();
			ms.translate(normal.x(), normal.y(), normal.z());
			ms.rotateAround(Axis.YP.rotationDegrees(facing.getAxis().isVertical() ? 180 : 0), 0.5f, 0.5f, 0.5f);
			rbasamoyai.createbigcannons.utils.CBCCachedBuffers.partialFacing(getPartialModelForState(breech), state, facing)
				.light(light)
				.renderInto(ms, buffer.getBuffer(net.minecraft.client.renderer.rendertype.RenderTypes.cutoutMovingBlock()));
			ms.popPose();
		}

		ItemStack container = breech.getMagazine();
		if (container.getItem() instanceof AutocannonAmmoContainerItem) {
			boolean flag = facing.getAxis().isVertical();
			Quaternionf q1;
			if (flag) {
				float f = facing == Direction.UP ? 90 : -90;
				q1 = Axis.ZP.rotationDegrees(f);
				q1.mul(Axis.XP.rotationDegrees(f));
			} else {
				q1 = Axis.YP.rotationDegrees(-90 - facing.toYRot());
			}
			Direction offset = flag
				? facing.getCounterClockWise(Direction.Axis.Z)
				: facing.getClockWise(Direction.Axis.Y);
			Vector3f normal = facing == Direction.UP ? offset.getOpposite().step() : offset.step();
			normal.mul(10 / 16f);

			ms.pushPose();
			ms.translate(normal.x(), normal.y(), normal.z());
			ms.rotateAround(q1, 0.5f, 0.5f, 0.5f);
			CachedBuffers.block(getAmmoContainerModel(container))
				.light(light)
				.renderInto(ms, buffer.getBuffer(net.minecraft.client.renderer.rendertype.RenderTypes.cutoutMovingBlock()));
			ms.popPose();
		}

		ms.popPose();
	}

	private static PartialModel getPartialModelForState(AbstractAutocannonBreechBlockEntity breech) {
		return breech.getBlockState().getBlock() instanceof AutocannonBlock cBlock
			? CBCBlockPartials.autocannonEjectorFor(cBlock.getAutocannonMaterial())
			: CBCBlockPartials.CAST_IRON_AUTOCANNON_EJECTOR;
	}

	private static BlockState getAmmoContainerModel(ItemStack stack) {
		BlockState state = ((BlockItem) stack.getItem()).getBlock().defaultBlockState();
		if (state.hasProperty(AutocannonAmmoContainerBlock.CONTAINER_STATE)) {
			state = state.setValue(AutocannonAmmoContainerBlock.CONTAINER_STATE,
				AutocannonAmmoContainerBlock.State.getFromFilled(AutocannonAmmoContainerItem.getTotalAmmoCount(stack) > 0));
		}
		return state;
	}

}
