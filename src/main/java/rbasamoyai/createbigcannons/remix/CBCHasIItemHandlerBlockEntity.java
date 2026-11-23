package rbasamoyai.createbigcannons.remix;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

import javax.annotation.Nullable;

public interface CBCHasIItemHandlerBlockEntity {
    @Nullable ResourceHandler<ItemResource> getItemHandler(Direction side);
}
