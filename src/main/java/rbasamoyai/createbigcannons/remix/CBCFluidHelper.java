package rbasamoyai.createbigcannons.remix;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public final class CBCFluidHelper {

	public static void readTank(FluidTank tank, HolderLookup.Provider registries, CompoundTag tag) {
		tank.deserialize(TagValueInput.create(ProblemReporter.DISCARDING, registries, tag));
	}

	public static CompoundTag writeTank(FluidTank tank, HolderLookup.Provider registries) {
		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
		tank.serialize(output);
		return output.buildResult();
	}

	public static ResourceHandler<FluidResource> wrapTank(FluidTank tank) {
		return new FluidTankResourceHandler(tank);
	}

	private static final class FluidTankResourceHandler implements ResourceHandler<FluidResource> {
		private final FluidTank tank;
		private final SnapshotJournal<FluidStack> journal = new SnapshotJournal<>() {
			@Override
			protected FluidStack createSnapshot() {
				return FluidTankResourceHandler.this.tank.getFluid().copy();
			}

			@Override
			protected void revertToSnapshot(FluidStack snapshot) {
				FluidTankResourceHandler.this.tank.setFluid(snapshot);
			}
		};

		private FluidTankResourceHandler(FluidTank tank) {
			this.tank = tank;
		}

		@Override
		public int size() {
			return 1;
		}

		@Override
		public FluidResource getResource(int index) {
			return index == 0 ? FluidResource.of(this.tank.getFluid()) : FluidResource.EMPTY;
		}

		@Override
		public long getAmountAsLong(int index) {
			return index == 0 ? this.tank.getFluidAmount() : 0;
		}

		@Override
		public long getCapacityAsLong(int index, FluidResource resource) {
			return index == 0 ? this.tank.getCapacity() : 0;
		}

		@Override
		public boolean isValid(int index, FluidResource resource) {
			return index == 0 && this.tank.isFluidValid(resource.toStack(1));
		}

		@Override
		public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
			TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
			if (index != 0 || amount <= 0) return 0;
			FluidStack stack = resource.toStack(amount);
			int sim = this.tank.fill(stack, IFluidHandler.FluidAction.SIMULATE);
			if (sim <= 0) return 0;
			this.journal.updateSnapshots(transaction);
			return this.tank.fill(resource.toStack(sim), IFluidHandler.FluidAction.EXECUTE);
		}

		@Override
		public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
			TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
			if (index != 0 || amount <= 0) return 0;
			FluidStack current = this.tank.getFluid();
			if (current.isEmpty() || !resource.matches(current)) return 0;
			FluidStack sim = this.tank.drain(resource.toStack(amount), IFluidHandler.FluidAction.SIMULATE);
			if (sim.isEmpty()) return 0;
			this.journal.updateSnapshots(transaction);
			return this.tank.drain(sim, IFluidHandler.FluidAction.EXECUTE).getAmount();
		}
	}

	private CBCFluidHelper() {}
}
