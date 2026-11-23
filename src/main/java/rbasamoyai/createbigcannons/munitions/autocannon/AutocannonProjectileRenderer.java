package rbasamoyai.createbigcannons.munitions.autocannon;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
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
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.config.CBCConfigs;
import rbasamoyai.createbigcannons.utils.CBCUtils;

public class AutocannonProjectileRenderer<T extends AbstractAutocannonProjectile> extends EntityRenderer<T, AutocannonProjectileRenderer.AutocannonProjectileRenderState> {

	private static final Identifier SHRAPNEL_LOCATION = CreateBigCannons.resource("textures/entity/shrapnel.png");
	private static final Identifier COLOR_LOCATION = CreateBigCannons.resource("textures/entity/color.png");
	private static final Identifier COLOR_SPECULAR_LOCATION = CreateBigCannons.resource("textures/entity/color_s.png");
	private static final RenderType SHRAPNEL = RenderTypes.entityCutout(SHRAPNEL_LOCATION);
	private static final RenderType COLOR = RenderTypes.entityTranslucent(COLOR_LOCATION);
	private static final RenderType COLOR_SPECULAR = RenderTypes.eyes(COLOR_SPECULAR_LOCATION);

    public AutocannonProjectileRenderer(EntityRendererProvider.Context context) { super(context); }

	@Override
	public AutocannonProjectileRenderState createRenderState() {
		return new AutocannonProjectileRenderState();
	}

	@Override
	public void extractRenderState(T entity, AutocannonProjectileRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.isTracer = entity.isTracer();
		state.roundType = entity.getAutocannonRoundType();
		state.orientation = entity.getOrientation();
		if (state.isTracer) {
			Vec3 previous = new Vec3(entity.xOld, entity.yOld, entity.zOld);
			Vec3 diff = entity.position().subtract(previous);
			double dlSqr = diff.lengthSqr();
			boolean isFastButNotTeleported = 1e-4d <= dlSqr && dlSqr <= entity.getDeltaMovement().lengthSqr() * 4;
			double diffLength = isFastButNotTeleported ? diff.length() : 0;
			double displacement = entity.getTotalDisplacement() - diffLength * (1 - partialTicks);
			state.length = (float) Math.min(diffLength, displacement);
		} else {
			state.length = 0;
		}
	}

    @Override
    public void submit(AutocannonProjectileRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		if (state.isTracer) {
			float length = state.length;
			Vec3 vel = state.orientation;
			if (vel.lengthSqr() < 1e-4d)
				vel = new Vec3(0, -1, 0);
			poseStack.pushPose();
			if (vel.horizontalDistanceSqr() > 1e-4d && Math.abs(vel.y) > 1e-2d) {
				Vec3 horizontal = new Vec3(vel.x, 0, vel.z).normalize();
				poseStack.mulPose(CBCUtils.mat4x4fFacing(vel.normalize().reverse(), horizontal));
				poseStack.mulPose(CBCUtils.mat4x4fFacing(horizontal, new Vec3(0, 0, -1)));
			} else {
				poseStack.mulPose(CBCUtils.mat4x4fFacing(vel.normalize(), new Vec3(0, 0, -1)));
			}

			float thickness = state.roundType == AutocannonAmmoType.MACHINE_GUN ? 1 / 32f : 2 / 32f;
			// TODO: config tracer color per projectile?
			submitNodeCollector.submitCustomGeometry(poseStack, COLOR, (pose, vcons) -> {
				Matrix4f poseMat = pose.pose();
				Matrix3f normal = pose.normal();
				renderBox(vcons, poseMat, normal, 255, 216, 0, length, thickness);
				renderBoxInverted(vcons, poseMat, normal, 255, 80, 0, length, thickness * 1.5f);
			});

            if (CBCConfigs.client().enableEmissiveTracers.get()) {
				submitNodeCollector.submitCustomGeometry(poseStack, COLOR_SPECULAR, (pose, vcons) -> {
					Matrix4f poseMat = pose.pose();
					Matrix3f normal = pose.normal();
					renderBox(vcons, poseMat, normal, 255, 216, 0, length, thickness);
					renderBoxInverted(vcons, poseMat, normal, 255, 80, 0, length, thickness * 1.5f);
				});
            }

			poseStack.popPose();
		} else {
			poseStack.pushPose();
			poseStack.mulPose(camera.orientation);
			poseStack.mulPose(Axis.YP.rotationDegrees(180.0f));
			float scale = state.roundType == AutocannonAmmoType.MACHINE_GUN ? 0.5f : 1f;
			poseStack.scale(scale, scale, scale);

			int packedLight = state.lightCoords;
			submitNodeCollector.submitCustomGeometry(poseStack, SHRAPNEL, (pose, builder) -> {
				Matrix4f poseMat = pose.pose();
				vertexShrapnel(builder, poseMat, packedLight, -0.5f, -0.5f, 0, 1);
				vertexShrapnel(builder, poseMat, packedLight,  0.5f, -0.5f, 1, 1);
				vertexShrapnel(builder, poseMat, packedLight,  0.5f,  0.5f, 1, 0);
				vertexShrapnel(builder, poseMat, packedLight, -0.5f,  0.5f, 0, 0);
			});

			poseStack.popPose();
		}
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    @Override
    public boolean shouldRender(T entity, Frustum frustrum, double x, double y, double z) {
        return entity.isTracer() || super.shouldRender(entity, frustrum, x, y, z);
    }

	private static void renderBox(VertexConsumer builder, Matrix4f pose, Matrix3f normal, int r, int g, int b, float length, float thickness) {
		float x1 = -thickness;
		float y1 = -thickness;
		float z1 = -thickness - length;
		float x2 = thickness;
		float y2 = thickness;
		float z2 = thickness;

		// Front
		vertex(builder, pose, r, g, b, x1, y1, z1);
		vertex(builder, pose, r, g, b, x1, y2, z1);
		vertex(builder, pose, r, g, b, x2, y2, z1);
		vertex(builder, pose, r, g, b, x2, y1, z1);

		// Right
		vertex(builder, pose, r, g, b, x1, y1, z1);
		vertex(builder, pose, r, g, b, x1, y1, z2);
		vertex(builder, pose, r, g, b, x1, y2, z2);
		vertex(builder, pose, r, g, b, x1, y2, z1);

		// Back
		vertex(builder, pose, r, g, b, x1, y1, z2);
		vertex(builder, pose, r, g, b, x2, y1, z2);
		vertex(builder, pose, r, g, b, x2, y2, z2);
		vertex(builder, pose, r, g, b, x1, y2, z2);

		// Left
		vertex(builder, pose, r, g, b, x2, y1, z1);
		vertex(builder, pose, r, g, b, x2, y2, z1);
		vertex(builder, pose, r, g, b, x2, y2, z2);
		vertex(builder, pose, r, g, b, x2, y1, z2);

		// Down
		vertex(builder, pose, r, g, b, x2, y1, z2);
		vertex(builder, pose, r, g, b, x1, y1, z2);
		vertex(builder, pose, r, g, b, x1, y1, z1);
		vertex(builder, pose, r, g, b, x2, y1, z1);

		// Up
		vertex(builder, pose, r, g, b, x1, y2, z1);
		vertex(builder, pose, r, g, b, x1, y2, z2);
		vertex(builder, pose, r, g, b, x2, y2, z2);
		vertex(builder, pose, r, g, b, x2, y2, z1);
	}

	private static void renderBoxInverted(VertexConsumer builder, Matrix4f pose, Matrix3f normal, int r, int g, int b, float length, float thickness) {
		float x1 = -thickness;
		float y1 = -thickness;
		float z1 = -thickness - length;
		float x2 = thickness;
		float y2 = thickness;
		float z2 = thickness;

		// Front
		vertex(builder, pose, r, g, b, x1, y1, z1);
		vertex(builder, pose, r, g, b, x2, y1, z1);
		vertex(builder, pose, r, g, b, x2, y2, z1);
		vertex(builder, pose, r, g, b, x1, y2, z1);

		// Right
		vertex(builder, pose, r, g, b, x1, y1, z1);
		vertex(builder, pose, r, g, b, x1, y2, z1);
		vertex(builder, pose, r, g, b, x1, y2, z2);
		vertex(builder, pose, r, g, b, x1, y1, z2);

		// Back
		vertex(builder, pose, r, g, b, x1, y1, z2);
		vertex(builder, pose, r, g, b, x1, y2, z2);
		vertex(builder, pose, r, g, b, x2, y2, z2);
		vertex(builder, pose, r, g, b, x2, y1, z2);

		// Left
		vertex(builder, pose, r, g, b, x2, y1, z1);
		vertex(builder, pose, r, g, b, x2, y1, z2);
		vertex(builder, pose, r, g, b, x2, y2, z2);
		vertex(builder, pose, r, g, b, x2, y2, z1);

		// Down
		vertex(builder, pose, r, g, b, x2, y1, z2);
		vertex(builder, pose, r, g, b, x2, y1, z1);
		vertex(builder, pose, r, g, b, x1, y1, z1);
		vertex(builder, pose, r, g, b, x1, y1, z2);

		// Up
		vertex(builder, pose, r, g, b, x1, y2, z1);
		vertex(builder, pose, r, g, b, x2, y2, z1);
		vertex(builder, pose, r, g, b, x2, y2, z2);
		vertex(builder, pose, r, g, b, x1, y2, z2);
	}

    private static void vertex(VertexConsumer builder, Matrix4f pose, int r, int g, int b, float x, float y, float z) {
        builder.addVertex(pose, x, y, z)
			.setColor(r, g, b, 255)
			.setUv(0, 0)
			.setOverlay(OverlayTexture.NO_OVERLAY)
			.setLight(0x00F000F0)
			.setNormal(0, 1, 0);
    }

	private static void vertexShrapnel(VertexConsumer builder, Matrix4f pose, int packedLight, float x, float y, int u, int v) {
		builder.addVertex(pose, x, y, 0.0f)
			.setColor(255, 255, 255, 255)
			.setUv((float) u, (float) v)
			.setOverlay(OverlayTexture.NO_OVERLAY)
			.setLight(packedLight)
			.setNormal(0.0f, 1.0f, 0.0f);
	}

    @Override
    protected int getBlockLightLevel(T entity, BlockPos pos) {
        return entity.isTracer() ? 15 : super.getBlockLightLevel(entity, pos);
    }

	public static class AutocannonProjectileRenderState extends EntityRenderState {
		public boolean isTracer;
		public float length;
		public Vec3 orientation = Vec3.ZERO;
		public AutocannonAmmoType roundType = AutocannonAmmoType.AUTOCANNON;
	}
}
