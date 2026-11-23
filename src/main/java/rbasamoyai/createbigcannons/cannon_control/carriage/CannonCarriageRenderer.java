package rbasamoyai.createbigcannons.cannon_control.carriage;

import org.joml.Vector4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.createmod.catnip.api.client.render.CachedBuffers;
import net.createmod.catnip.api.client.render.SuperByteBuffer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.index.CBCBlockPartials;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.utils.CBCCachedBuffers;

public class CannonCarriageRenderer extends EntityRenderer<CannonCarriageEntity, CannonCarriageRenderer.CarriageRenderState> {

	public CannonCarriageRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public CarriageRenderState createRenderState() {
		return new CarriageRenderState();
	}

	@Override
	public void extractRenderState(CannonCarriageEntity carriage, CarriageRenderState state, float partialTicks) {
		super.extractRenderState(carriage, state, partialTicks);
		state.yRot = carriage.getYRot(partialTicks);
		state.xRot = carriage.getXRot(partialTicks);
		state.isCannonRider = carriage.isCannonRider();
		Vector4f oldWheel = carriage.previousWheelState;
		Vector4f newWheel = carriage.getWheelState();
		state.wheelX = Mth.lerp(partialTicks, oldWheel.x(), newWheel.x());
		state.wheelY = Mth.lerp(partialTicks, oldWheel.y(), newWheel.y());
		state.wheelZ = Mth.lerp(partialTicks, oldWheel.z(), newWheel.z());
		state.wheelW = Mth.lerp(partialTicks, oldWheel.w(), newWheel.w());
	}

	@Override
	public void submit(CarriageRenderState state, PoseStack stack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		boolean cannonRider = state.isCannonRider;
		BlockState blockState = CBCBlocks.CANNON_CARRIAGE.getDefaultState().setValue(CannonCarriageBlock.SADDLED, cannonRider);

		SuperByteBuffer carriageBuf = CBCCachedBuffers.partial(cannonRider ? CBCBlockPartials.CANNON_CARRIAGE_SADDLE : CBCBlockPartials.CANNON_CARRIAGE, blockState);
		SuperByteBuffer axleBuf = CBCCachedBuffers.partial(CBCBlockPartials.CANNON_CARRIAGE_AXLE, blockState);
		SuperByteBuffer wheelBuf = CBCCachedBuffers.partial(CBCBlockPartials.CANNON_CARRIAGE_WHEEL, blockState);

		stack.pushPose();
		stack.mulPose(Axis.YP.rotationDegrees(180 - state.yRot));

		submitNodeCollector.submitCustomGeometry(stack, RenderTypes.cutoutMovingBlock(), (pose, vcons) -> {
			PoseStack ps = new PoseStack();
			ps.last().pose().set(pose.pose());
			ps.last().normal().set(pose.normal());

			ps.pushPose();
			ps.translate(-0.5, 0, -0.5);
			carriageBuf.light(state.lightCoords).renderInto(ps, vcons);
			ps.popPose();

			ps.pushPose();
			ps.translate(-0.5, 27 / 32f, -0.5);
			ps.rotateAround(Axis.XP.rotation(state.xRot * Mth.DEG_TO_RAD), 0.5f, 0.5f, 0.5f);
			axleBuf.light(state.lightCoords).renderInto(ps, vcons);
			ps.popPose();

			renderWheel(ps, vcons, wheelBuf, state.lightCoords, -11 / 16f, 0.25, -5 / 32f, 90, state.wheelX);
			renderWheel(ps, vcons, wheelBuf, state.lightCoords, -11 / 16f, 0.25, 37 / 32f, 90, state.wheelY);
			renderWheel(ps, vcons, wheelBuf, state.lightCoords, 11 / 16f, 0.25, -5 / 32f, -90, state.wheelZ);
			renderWheel(ps, vcons, wheelBuf, state.lightCoords, 11 / 16f, 0.25, 37 / 32f, -90, state.wheelW);
		});

		stack.popPose();

		super.submit(state, stack, submitNodeCollector, camera);
	}

	private static void renderWheel(PoseStack ps, com.mojang.blaze3d.vertex.VertexConsumer vcons, SuperByteBuffer wheelBuf, int light,
									double x, double y, double z, float zDeg, float yDeg) {
		ps.pushPose();
		ps.translate(x, y, z);
		ps.mulPose(Axis.XP.rotationDegrees(90));
		ps.mulPose(Axis.ZP.rotationDegrees(zDeg));
		ps.mulPose(Axis.YP.rotationDegrees(yDeg));
		wheelBuf.light(light).renderInto(ps, vcons);
		ps.popPose();
	}

	public static class CarriageRenderState extends EntityRenderState {
		public float yRot;
		public float xRot;
		public boolean isCannonRider;
		public float wheelX;
		public float wheelY;
		public float wheelZ;
		public float wheelW;
	}

}
