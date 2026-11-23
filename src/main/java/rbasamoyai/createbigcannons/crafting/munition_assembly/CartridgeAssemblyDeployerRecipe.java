package rbasamoyai.createbigcannons.crafting.munition_assembly;

import com.google.common.collect.Lists;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.index.CBCItems;
import rbasamoyai.createbigcannons.index.CBCRecipeTypes;
import rbasamoyai.createbigcannons.munitions.autocannon.AutocannonRoundItem;

public class CartridgeAssemblyDeployerRecipe implements Recipe<RecipeInput> { // TODO c6 playtest

	private final ItemStack round;

	public CartridgeAssemblyDeployerRecipe() {
		this.round = ItemStack.EMPTY;
	}

    public CartridgeAssemblyDeployerRecipe(CraftingBookCategory cat) {
        this();
    }

	public CartridgeAssemblyDeployerRecipe(ItemStack round) {
		this.round = round.copy();
	}

	@Override
	public boolean matches(RecipeInput container, Level level) {
		return CBCItems.FILLED_AUTOCANNON_CARTRIDGE.isIn(container.getItem(0)) && this.round.getItem() instanceof AutocannonRoundItem;
	}

	@Override public ItemStack assemble(RecipeInput inv) { return this.getResultItem(null); }

	public ItemStack getResultItem(HolderLookup.Provider registries) {
		ItemStack result = CBCItems.AUTOCANNON_CARTRIDGE.asStack();
		ItemStack roundCopy = this.round.copy();
		roundCopy.setCount(1);
		result.set(CBCDataComponents.PROJECTILE, ItemContainerContents.fromItems(Lists.newArrayList(roundCopy)));
		return result;
	}

	@Override public boolean showNotification() { return false; }
	@Override public String group() { return ""; }
	@Override public PlacementInfo placementInfo() { return PlacementInfo.NOT_PLACEABLE; }
	@Override public RecipeBookCategory recipeBookCategory() { return RecipeBookCategories.CRAFTING_MISC; }

	@SuppressWarnings("unchecked")
	@Override public RecipeSerializer<CartridgeAssemblyDeployerRecipe> getSerializer() { return (RecipeSerializer<CartridgeAssemblyDeployerRecipe>) CBCRecipeTypes.CARTRIDGE_ASSEMBLY_DEPLOYER.getSerializer(); }
	@SuppressWarnings("unchecked")
	@Override public RecipeType<CartridgeAssemblyDeployerRecipe> getType() { return (RecipeType<CartridgeAssemblyDeployerRecipe>) (RecipeType<?>) CBCRecipeTypes.CARTRIDGE_ASSEMBLY_DEPLOYER.getType(); }

}
