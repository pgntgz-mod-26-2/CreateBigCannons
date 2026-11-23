package rbasamoyai.createbigcannons.crafting.munition_assembly;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import rbasamoyai.createbigcannons.CBCTags;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.index.CBCRecipeTypes;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCartridgeBlockItem;

public class BigCartridgeFillingDeployerRecipe implements Recipe<RecipeInput> { // TODO c6 playtest

	private final int startPower;
	private final int resultPower;

	public BigCartridgeFillingDeployerRecipe() {
		this.startPower = 0;
		this.resultPower = 0;
	}

    public BigCartridgeFillingDeployerRecipe(CraftingBookCategory cat) {
        this();
    }

	public BigCartridgeFillingDeployerRecipe(int startPower, int resultPower) {
		this.startPower = startPower;
		this.resultPower = resultPower;
	}

	@Override
	public boolean matches(RecipeInput input, Level level) {
		ItemStack cartridge = input.getItem(0);
		return CBCBlocks.BIG_CARTRIDGE.isIn(cartridge) && BigCartridgeBlockItem.getPower(cartridge) == this.startPower
			&& input.getItem(1).is(CBCTags.CBCItemTags.NITROPOWDER);
	}

	@Override public ItemStack assemble(RecipeInput input) { return this.getResultItem(null); }
	public ItemStack getResultItem(HolderLookup.Provider registries) { return BigCartridgeBlockItem.getWithPower(this.resultPower); }

	@Override public boolean showNotification() { return false; }
	@Override public String group() { return ""; }
	@Override public PlacementInfo placementInfo() { return PlacementInfo.NOT_PLACEABLE; }
	@Override public RecipeBookCategory recipeBookCategory() { return RecipeBookCategories.CRAFTING_MISC; }

	@SuppressWarnings("unchecked")
	@Override public RecipeSerializer<BigCartridgeFillingDeployerRecipe> getSerializer() { return (RecipeSerializer<BigCartridgeFillingDeployerRecipe>) CBCRecipeTypes.BIG_CARTRIDGE_FILLING_DEPLOYER.getSerializer(); }
	@SuppressWarnings("unchecked")
	@Override public RecipeType<BigCartridgeFillingDeployerRecipe> getType() { return (RecipeType<BigCartridgeFillingDeployerRecipe>) (RecipeType<?>) CBCRecipeTypes.BIG_CARTRIDGE_FILLING_DEPLOYER.getType(); }

}
