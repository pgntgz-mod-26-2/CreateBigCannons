package rbasamoyai.createbigcannons.munitions.big_cannon.propellant;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.TntMinecartRenderer;
import net.minecraft.client.renderer.entity.TntRenderer;
import net.minecraft.client.renderer.entity.state.TntRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;

/**
 * Copy of {@link net.minecraft.client.renderer.entity.TntRenderer}. Use only for single-block propellant.
 */
public class PrimedPropellantRenderer extends EntityRenderer<PrimedPropellant, TntRenderState> {
	private final BlockModelResolver blockModelResolver;

	public PrimedPropellantRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 0.5f;
		this.blockModelResolver = context.getBlockModelResolver();
	}

	@Override
	public TntRenderState createRenderState() {
		return new TntRenderState();
	}

	@Override
	public void extractRenderState(PrimedPropellant entity, TntRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.fuseRemainingInTicks = entity.getFuse() - partialTicks + 1.0f;
		this.blockModelResolver.update(state.blockState, entity.getAppearance(), TntRenderer.BLOCK_DISPLAY_CONTEXT);
	}

	@Override
	public void submit(TntRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.translate(0f, 0.5f, 0f);
		float fuse = state.fuseRemainingInTicks;
		if (fuse < 10f) {
			float g = 1f + TntRenderer.getSwellAmount(fuse);
			poseStack.scale(g, g, g);
		}

		poseStack.mulPose(Axis.YP.rotationDegrees(-90f));
		poseStack.translate(-0.5f, -0.5f, 0.5f);
		poseStack.mulPose(Axis.YP.rotationDegrees(90f));
		if (!state.blockState.isEmpty()) {
			TntMinecartRenderer.submitWhiteSolidBlock(state.blockState, poseStack, submitNodeCollector, state.lightCoords, TntRenderer.isLit(fuse), state.outlineColor);
		}
		poseStack.popPose();
		super.submit(state, poseStack, submitNodeCollector, camera);
	}

    @Override protected int getBlockLightLevel(PrimedPropellant entity, BlockPos pos) { return 15; }

}
