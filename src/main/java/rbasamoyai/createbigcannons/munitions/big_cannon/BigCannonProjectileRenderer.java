package rbasamoyai.createbigcannons.munitions.big_cannon;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.config.CBCConfigs;
import rbasamoyai.createbigcannons.utils.CBCUtils;

public class BigCannonProjectileRenderer<T extends AbstractBigCannonProjectile> extends EntityRenderer<T, BigCannonProjectileRenderer.BigCannonProjectileRenderState> {

	private static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();
	private final BlockModelResolver blockModelResolver;

	public BigCannonProjectileRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 0.5f;
		this.blockModelResolver = context.getBlockModelResolver();
	}

	@Override
	public BigCannonProjectileRenderState createRenderState() {
		return new BigCannonProjectileRenderState();
	}

	@Override
	public void extractRenderState(T entity, BigCannonProjectileRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.isTracer = entity.hasTracer();
		state.orientation = entity.getOrientation();
		state.frame = (int)((entity.getId() + entity.level().getGameTime()) % 4L);
		BlockState blockState = entity.getRenderedBlockState();
		if (blockState.getRenderShape() == RenderShape.MODEL) {
			this.blockModelResolver.update(state.blockState, blockState, BLOCK_DISPLAY_CONTEXT);
		} else {
			state.blockState.clear();
		}
	}

	@Override
	public void submit(BigCannonProjectileRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		boolean isTracer = state.isTracer;
		if (!state.blockState.isEmpty()) {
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
			poseStack.translate(-0.5, -0.5, -0.5);

			state.blockState.submit(poseStack, submitNodeCollector,
				isTracer ? 0x00F000F0 : state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);

			poseStack.popPose();
		}
		if (isTracer) {
			int frame = state.frame;
			Identifier textureLoc = CreateBigCannons.resource(String.format("textures/entity/tracer_glow%d.png", frame));
			RenderType renderType = RenderTypes.entityTranslucent(textureLoc);

			poseStack.pushPose();
			poseStack.mulPose(camera.orientation);
			poseStack.scale(1.5f, 1.5f, 1.5f);

			submitNodeCollector.submitCustomGeometry(poseStack, renderType, (pose, builder) -> {
				Matrix4f poseMat = pose.pose();
				vertex(builder, poseMat, 0x00F000F0, -0.5f, -0.5f, 0, 1);
				vertex(builder, poseMat, 0x00F000F0,  0.5f, -0.5f, 1, 1);
				vertex(builder, poseMat, 0x00F000F0,  0.5f,  0.5f, 1, 0);
				vertex(builder, poseMat, 0x00F000F0, -0.5f,  0.5f, 0, 0);
			});

            if (CBCConfigs.client().enableEmissiveTracers.get()) {
                Identifier textureSpecularLoc = CreateBigCannons.resource(String.format("textures/entity/tracer_glow%d_s.png", frame));
				submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.eyes(textureSpecularLoc), (pose, builder) -> {
					Matrix4f poseMat = pose.pose();
					vertex(builder, poseMat, 0x00F000F0, -0.5f, -0.5f, 0, 1);
					vertex(builder, poseMat, 0x00F000F0,  0.5f, -0.5f, 1, 1);
					vertex(builder, poseMat, 0x00F000F0,  0.5f,  0.5f, 1, 0);
					vertex(builder, poseMat, 0x00F000F0, -0.5f,  0.5f, 0, 0);
				});
            }

			poseStack.popPose();
		}
		super.submit(state, poseStack, submitNodeCollector, camera);
	}

	@Override
	public boolean shouldRender(T entity, Frustum camera, double camX, double camY, double camZ) {
		return entity.hasTracer() || super.shouldRender(entity, camera, camX, camY, camZ);
	}

    @Override
    protected int getBlockLightLevel(T entity, BlockPos pos) {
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

	public static class BigCannonProjectileRenderState extends EntityRenderState {
		public boolean isTracer;
		public Vec3 orientation = Vec3.ZERO;
		public int frame;
		public final BlockModelRenderState blockState = new BlockModelRenderState();
	}

}
