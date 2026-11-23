package rbasamoyai.createbigcannons.multiloader;

import javax.annotation.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class PonderPlatform {

	public static void drain(BlockEntity be, int count, @Nullable Direction dir) {
		ResourceHandler<FluidResource> handler = be.getLevel().getCapability(Capabilities.Fluid.BLOCK, be.getBlockPos(), be.getBlockState(), be, dir);
		if (handler != null && handler.size() > 0 && count > 0) {
			FluidResource res = handler.getResource(0);
			if (!res.isEmpty()) {
				try (Transaction tx = Transaction.openRoot()) {
					handler.extract(0, res, count, tx);
					tx.commit();
				}
			}
		}
	}

	public static void fillWith(BlockEntity be, Fluid fluid, int count, @Nullable Direction dir) {
		ResourceHandler<FluidResource> handler = be.getLevel().getCapability(Capabilities.Fluid.BLOCK, be.getBlockPos(), be.getBlockState(), be, dir);
		if (handler != null && count > 0) {
			FluidResource res = FluidResource.of(fluid);
			if (!res.isEmpty()) {
				try (Transaction tx = Transaction.openRoot()) {
					handler.insert(res, count, tx);
					tx.commit();
				}
			}
		}
	}

}
