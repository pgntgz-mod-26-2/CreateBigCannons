package rbasamoyai.createbigcannons;

import com.simibubi.create.api.registrate.CreateRegistrateRegistrationCallback;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import net.minecraft.world.item.Item;

public class CBCRegistrate extends CreateRegistrate {

	protected CBCRegistrate(String modid) {
		super(modid);
	}

	public static CreateRegistrate create(String modid) {
		CBCRegistrate registrate = new CBCRegistrate(modid);
		CreateRegistrateRegistrationCallback.provideRegistrate(registrate);
		return registrate;
	}

	@Override
	public <T extends Item, P> ItemBuilder<T, P> item(P parent, String name, NonNullFunction<Item.Properties, T> factory) {
		ItemBuilder<T, P> builder = super.item(parent, name, factory);
		if (parent instanceof BlockBuilder<?, ?>) {
			builder.properties(Item.Properties::useBlockDescriptionPrefix);
		}
		return builder;
	}

}
