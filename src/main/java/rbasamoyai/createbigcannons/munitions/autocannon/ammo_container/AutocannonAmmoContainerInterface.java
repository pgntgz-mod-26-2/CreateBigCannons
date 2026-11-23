package rbasamoyai.createbigcannons.munitions.autocannon.ammo_container;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import rbasamoyai.createbigcannons.munitions.autocannon.AutocannonAmmoType;

public class AutocannonAmmoContainerInterface implements ResourceHandler<ItemResource> {

	private static final int AMMO_SLOT = 0;
	private static final int TRACER_SLOT = 1;

	private final AutocannonAmmoContainerBlockEntity be;
	private final SnapshotJournal<Snapshot> journal = new SnapshotJournal<>() {
		@Override
		protected Snapshot createSnapshot() {
			return new Snapshot(
				AutocannonAmmoContainerInterface.this.be.getMainAmmoStack().copy(),
				AutocannonAmmoContainerInterface.this.be.getTracerStack().copy()
			);
		}

		@Override
		protected void revertToSnapshot(Snapshot snapshot) {
			AutocannonAmmoContainerInterface.this.be.setItem(AMMO_SLOT, snapshot.ammo());
			AutocannonAmmoContainerInterface.this.be.setItem(TRACER_SLOT, snapshot.tracer());
		}

		@Override
		protected void onRootCommit(Snapshot originalState) {
			AutocannonAmmoContainerInterface.this.be.setChanged();
		}
	};

	private record Snapshot(ItemStack ammo, ItemStack tracer) {}

	public AutocannonAmmoContainerInterface(AutocannonAmmoContainerBlockEntity be) {
		this.be = be;
	}

	@Override
	public int size() {
		return 2;
	}

	private ItemStack getStack(int slot) {
		return switch (slot) {
			case AMMO_SLOT -> this.be.getMainAmmoStack();
			case TRACER_SLOT -> this.be.getTracerStack();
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
		if (index != AMMO_SLOT && index != TRACER_SLOT) return 0;
		return index == AMMO_SLOT ? this.be.getMainAmmoCapacity() : this.be.getTracerAmmoCapacity();
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return this.be.getAmmoType().isValidMunition(resource.toStack(1));
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		if ((index != AMMO_SLOT && index != TRACER_SLOT) || amount <= 0) return 0;
		ItemStack stack = resource.toStack(1);
		AutocannonAmmoType ammoType = this.be.getAmmoType();
		if (!ammoType.isValidMunition(stack)) return 0;

		boolean ammoSlot = index == AMMO_SLOT;
		ItemStack currentStack = ammoSlot ? this.be.getMainAmmoStack() : this.be.getTracerStack();
		if (!currentStack.isEmpty() && !resource.matches(currentStack)) return 0;

		int currentCapacity;
		if (ammoType == AutocannonAmmoType.NONE) {
			currentCapacity = AutocannonAmmoType.of(stack).getCapacity();
		} else {
			currentCapacity = ammoSlot ? this.be.getMainAmmoCapacity() : this.be.getTracerAmmoCapacity();
			currentCapacity -= currentStack.getCount();
		}
		int canAdd = Math.min(currentCapacity, amount);
		if (canAdd < 1) return 0;

		this.journal.updateSnapshots(transaction);
		if (currentStack.isEmpty()) {
			this.be.setItem(index, resource.toStack(canAdd));
		} else {
			currentStack.grow(canAdd);
		}
		return canAdd;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		if ((index != AMMO_SLOT && index != TRACER_SLOT) || amount <= 0) return 0;

		ItemStack currentStack = index == AMMO_SLOT ? this.be.getMainAmmoStack() : this.be.getTracerStack();
		if (currentStack.isEmpty() || !resource.matches(currentStack)) return 0;

		int maxRemove = Math.min(currentStack.getCount(), amount);
		if (maxRemove < 1) return 0;

		this.journal.updateSnapshots(transaction);
		currentStack.shrink(maxRemove);
		if (currentStack.isEmpty()) this.be.setItem(index, ItemStack.EMPTY);
		return maxRemove;
	}
}
