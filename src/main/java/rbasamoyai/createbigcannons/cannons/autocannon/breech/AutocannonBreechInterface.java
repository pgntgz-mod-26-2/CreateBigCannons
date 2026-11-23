package rbasamoyai.createbigcannons.cannons.autocannon.breech;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import rbasamoyai.createbigcannons.munitions.autocannon.AutocannonAmmoItem;

public class AutocannonBreechInterface implements ResourceHandler<ItemResource> {
	private final AbstractAutocannonBreechBlockEntity breech;
	private final SnapshotJournal<Snapshot> journal = new SnapshotJournal<>() {
		@Override
		protected Snapshot createSnapshot() {
			List<ItemStack> inputs = new ArrayList<>();
			for (ItemStack stack : AutocannonBreechInterface.this.breech.getInputBuffer()) {
				inputs.add(stack.copy());
			}
			return new Snapshot(AutocannonBreechInterface.this.breech.getOutputBuffer().copy(), inputs);
		}

		@Override
		protected void revertToSnapshot(Snapshot snapshot) {
			AutocannonBreechInterface.this.breech.setOutputBuffer(snapshot.output());
			Deque<ItemStack> buf = AutocannonBreechInterface.this.breech.getInputBuffer();
			buf.clear();
			buf.addAll(snapshot.inputs());
		}

		@Override
		protected void onRootCommit(Snapshot originalState) {
			AutocannonBreechInterface.this.breech.setChanged();
		}
	};

	private record Snapshot(ItemStack output, List<ItemStack> inputs) {}

	public AutocannonBreechInterface(AbstractAutocannonBreechBlockEntity breech) {
		this.breech = breech;
	}

	@Override
	public int size() {
		return 2;
	}

	private ItemStack getStack(int index) {
		Deque<ItemStack> inputBuffer = this.breech.getInputBuffer();
		return switch (index) {
			case 0 -> this.breech.getOutputBuffer();
			case 1 -> this.breech.isInputFull() && !inputBuffer.isEmpty() ? inputBuffer.peekLast() : ItemStack.EMPTY;
			default -> ItemStack.EMPTY;
		};
	}

	@Override
	public ItemResource getResource(int index) {
		return ItemResource.of(this.getStack(index));
	}

	@Override
	public long getAmountAsLong(int index) {
		return this.getStack(index).getCount();
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		return 1;
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return resource.getItem() instanceof AutocannonAmmoItem;
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		if (index != 1 || !this.isValid(index, resource) || this.breech.isInputFull() || amount <= 0) return 0;
		int maxCount = Math.min(this.breech.getQueueLimit() - this.breech.getInputBuffer().size(), amount);
		if (maxCount <= 0) return 0;
		this.journal.updateSnapshots(transaction);
		ItemStack single = resource.toStack(1);
		for (int i = 0; i < maxCount; ++i) {
			this.breech.getInputBuffer().add(single.copy());
		}
		return maxCount;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		if (index != 0 || amount <= 0) return 0;
		ItemStack out = this.breech.getOutputBuffer();
		if (out.isEmpty() || !resource.matches(out)) return 0;
		this.journal.updateSnapshots(transaction);
		int extracted = Math.min(out.getCount(), amount);
		out.split(extracted);
		return extracted;
	}
}
