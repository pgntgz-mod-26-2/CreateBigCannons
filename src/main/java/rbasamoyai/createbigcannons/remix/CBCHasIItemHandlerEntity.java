package rbasamoyai.createbigcannons.remix;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

import javax.annotation.Nullable;

public interface CBCHasIItemHandlerEntity {
    @Nullable ResourceHandler<ItemResource> getItemHandler();
}
