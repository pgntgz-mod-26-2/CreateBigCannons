package rbasamoyai.createbigcannons.utils;

import java.util.function.Supplier;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.engine_room.create_flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.api.client.render.CachedBuffers;
import net.createmod.catnip.api.client.render.SuperBufferFactory;
import net.createmod.catnip.api.client.render.SuperByteBuffer;
import net.createmod.catnip.api.client.render.SuperByteBufferCache;
import net.createmod.catnip.api.data.Pair;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class CBCCachedBuffers {

	public static final SuperByteBufferCache.Compartment<Pair<PartialModel, BlockState>> PARTIAL = new SuperByteBufferCache.Compartment<>();
	public static final SuperByteBufferCache.Compartment<Pair<Direction, Pair<PartialModel, BlockState>>> DIRECTIONAL_PARTIAL = new SuperByteBufferCache.Compartment<>();

	static {
		SuperByteBufferCache.getInstance().registerCompartment(PARTIAL);
		SuperByteBufferCache.getInstance().registerCompartment(DIRECTIONAL_PARTIAL);
	}

	public static SuperByteBuffer partial(PartialModel partial, BlockState referenceState) {
		return SuperByteBufferCache.getInstance().get(PARTIAL, Pair.of(partial, referenceState),
			() -> SuperBufferFactory.getInstance().createForBlock(new SingleVariant(partial.get()), referenceState));
	}

	public static SuperByteBuffer partialFacing(PartialModel partial, BlockState referenceState, Direction facing) {
		return partialDirectional(partial, referenceState, facing, () -> CachedBuffers.rotateToFace(facing).get());
	}

	public static SuperByteBuffer partialFacingVertical(PartialModel partial, BlockState referenceState, Direction facing) {
		return partialDirectional(partial, referenceState, facing, () -> CachedBuffers.rotateToFaceVertical(facing).get());
	}

	private static SuperByteBuffer partialDirectional(PartialModel partial, BlockState referenceState, Direction dir, Supplier<PoseStack> modelTransform) {
		return SuperByteBufferCache.getInstance().get(DIRECTIONAL_PARTIAL, Pair.of(dir, Pair.of(partial, referenceState)),
			() -> SuperBufferFactory.getInstance().createForBlock(new SingleVariant(partial.get()), referenceState, modelTransform.get()));
	}

}
