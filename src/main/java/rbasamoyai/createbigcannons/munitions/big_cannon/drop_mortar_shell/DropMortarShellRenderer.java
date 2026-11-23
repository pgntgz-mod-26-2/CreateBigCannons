package rbasamoyai.createbigcannons.munitions.big_cannon.drop_mortar_shell;

import net.minecraft.core.BlockPos;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.createmod.catnip.api.client.render.CachedBuffers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.index.CBCBlockPartials;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.utils.CBCUtils;

public class DropMortarShellRenderer extends EntityRenderer<DropMortarShellProjectile, DropMortarShellRenderer.DropMortarShellRenderState> {

	public DropMortarShellRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public DropMortarShellRenderState createRenderState() {
		return new DropMortarShellRenderState();
	}

	@Override
	public void extractRenderState(DropMortarShellProjectile entity, DropMortarShellRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.isTracer = entity.hasTracer();
		state.orientation = entity.getOrientation();
		state.frame = (int) ((entity.getId() + entity.level().getGameTime()) % 4L);
	}

	@Override
	public void submit(DropMortarShellRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		boolean isTracer = state.isTracer;
		Vec3 vel = state.orientation;
		if (vel.lengthSqr() < 1e-4d)
			vel = new Vec3(0, -1, 0);

		poseStack.pushPose();
		if (vel.horizontalDistanceSqr() > 1e-4d && Math.abs(vel.y) > 1e-2d) {
			Vec3 horizontal = new Vec3(vel.x, 0, vel.z).normalize();
			poseStack.mulPose(CBCUtils.mat4x4fFacing(vel.normalize().reverse(), horizontal));
			poseStack.mulPose(CBCUtils.mat4x4fFacing(horizontal));
		} else {
			poseStack.mulPose(CBCUtils.mat4x4fFacing(vel.normalize()));
		}

		int shellLight = isTracer ? 0x00F000F0 : state.lightCoords;
		submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.cutoutMovingBlock(), (pose, builder) -> {
			PoseStack ps = new PoseStack();
			ps.last().pose().set(pose.pose());
			ps.last().normal().set(pose.normal());
			rbasamoyai.createbigcannons.utils.CBCCachedBuffers.partial(CBCBlockPartials.DROP_MORTAR_SHELL_FLYING, CBCBlocks.DROP_MORTAR_SHELL.getDefaultState().setValue(BlockStateProperties.FACING, Direction.NORTH))
				.light(shellLight)
				.renderInto(ps, builder);
		});
		poseStack.popPose();

		if (isTracer) {
			int frame = state.frame;
			Identifier textureLoc = CreateBigCannons.resource(String.format("textures/entity/tracer_glow%d.png", frame));
			RenderType renderType = RenderTypes.entityCutout(textureLoc);

			poseStack.pushPose();
			poseStack.mulPose(camera.orientation);
			poseStack.scale(1.5f, 1.5f, 1.5f);

			submitNodeCollector.submitCustomGeometry(poseStack, renderType, (pose, builder) -> {
				Matrix4f poseMat = pose.pose();
				vertex(builder, poseMat, 0x00F000F0, -0.5f, -0.5f, 0, 1);
				vertex(builder, poseMat, 0x00F000F0, -0.5f, 0.5f, 0, 0);
				vertex(builder, poseMat, 0x00F000F0, 0.5f, 0.5f, 1, 0);
				vertex(builder, poseMat, 0x00F000F0, 0.5f, -0.5f, 1, 1);
			});

			poseStack.popPose();
		}
		super.submit(state, poseStack, submitNodeCollector, camera);
	}

    @Override
    protected int getBlockLightLevel(DropMortarShellProjectile entity, BlockPos pos) {
        return entity.hasTracer() ? 15 : super.getBlockLightLevel(entity, pos);
    }

    private static void vertex(VertexConsumer builder, Matrix4f pose, int packedLight, float x, float y, int u, int v) {
        builder.addVertex(pose, x, y, 0.0f)
            .setColor(255, 255, 255, 255)
            .setUv((float) u, (float) v)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(packedLight)
            .setNormal(0.0f, 1.0f, 0.0f);
    }

	public static class DropMortarShellRenderState extends EntityRenderState {
		public boolean isTracer;
		public Vec3 orientation = Vec3.ZERO;
		public int frame;
	}

}
