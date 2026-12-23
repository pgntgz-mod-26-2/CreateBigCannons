package rbasamoyai.createbigcannons.munitions.big_cannon;

import java.util.function.Consumer;

import dev.engine_room.create_flywheel.api.instance.Instance;
import dev.engine_room.create_flywheel.api.instance.Instancer;
import dev.engine_room.create_flywheel.api.visual.DynamicVisual;
import dev.engine_room.create_flywheel.api.visualization.VisualizationContext;
import dev.engine_room.create_flywheel.lib.instance.InstanceTypes;
import dev.engine_room.create_flywheel.lib.instance.OrientedInstance;
import dev.engine_room.create_flywheel.lib.model.Models;
import dev.engine_room.create_flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.create_flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import rbasamoyai.createbigcannons.index.CBCBlockPartials;

public class FuzedBlockVisual extends AbstractBlockEntityVisual<FuzedBlockEntity> implements SimpleDynamicVisual {

	private final OrientedInstance fuze;
	private boolean oldBaseFuze;
	private boolean oldHasFuze;

	public FuzedBlockVisual(VisualizationContext ctx, FuzedBlockEntity blockEntity, float partialTick) {
		super(ctx, blockEntity, partialTick);
        Direction facing = this.blockState.getValue(BlockStateProperties.FACING);
        this.oldBaseFuze = this.isBaseFuze();
        this.oldHasFuze = this.blockEntity.hasFuze();
        if (this.oldBaseFuze)
            facing = facing.getOpposite();
        this.fuze = this.fuzeProvider(facing).createInstance();
        this.fuze.position(this.getVisualPosition());
        this.fuze.setVisible(this.oldHasFuze);
        this.fuze.setChanged();
	}

    protected void refreshFuze() {
        Direction facing = this.blockState.getValue(BlockStateProperties.FACING);
        this.oldBaseFuze = this.isBaseFuze();
        if (this.oldBaseFuze)
            facing = facing.getOpposite();
        this.fuzeProvider(facing).stealInstance(this.fuze);
        this.fuze.setChanged();
    }

    protected Instancer<OrientedInstance> fuzeProvider(Direction facing) {
        return instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(CBCBlockPartials.FUZE, facing));
    }

	@Override
	public void beginFrame(DynamicVisual.Context ctx) {
        boolean hasFuze = this.blockEntity.hasFuze();
        if (this.oldHasFuze != hasFuze) {
            this.oldHasFuze = hasFuze;
            this.fuze.setVisible(hasFuze);
            this.fuze.setChanged();
        }
        if (this.oldBaseFuze != this.isBaseFuze())
            this.refreshFuze();
	}

	@Override
	public void _delete() {
		this.fuze.delete();
	}

	@Override
	public void updateLight(float partialTick) {
        this.relight(this.fuze);
	}

	private boolean isBaseFuze() {
		return this.blockState.getBlock() instanceof FuzedProjectileBlock<?, ?> fuzed && fuzed.isBaseFuze();
	}

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        consumer.accept(this.fuze);
    }

}
