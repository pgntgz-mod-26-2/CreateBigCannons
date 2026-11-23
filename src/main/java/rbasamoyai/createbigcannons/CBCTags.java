package rbasamoyai.createbigcannons;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.palettes.AllPaletteBlocks;
import com.simibubi.create.foundation.block.CopperBlockSet;
import com.simibubi.create.foundation.data.recipe.CommonMetal;

import net.createmod.catnip.api.data.Iterate;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.material.Fluid;
import rbasamoyai.createbigcannons.utils.CBCRegistryUtils;
import rbasamoyai.createbigcannons.utils.CBCUtils;

public class CBCTags {

	public static class CBCBlockTags {
		public static final TagKey<Block>
			THICK_TUBING = makeTag("thick_tubing"),
			REDUCES_SPREAD = makeTag("reduces_spread"),
			DRILL_CAN_PASS_THROUGH = makeTag("drill_can_pass_through"),
		// Datagen tags
		OBSIDIAN = commonTag("obsidian", "obsidian", "obsidian" /* No Fabric c: tag */),
			SANDSTONE = commonTag("sandstone", "sandstone", "sandstone"),
			CONCRETE = commonTag("concrete", "concrete", "concrete"),
			NETHERRACK = commonTag("netherrack", "netherrack", "netherrack"),
			SPARK_EFFECT_ON_IMPACT = makeTag("spark_effect_on_impact"),
			SPLINTER_EFFECT_ON_IMPACT = makeTag("splinter_effect_on_impact"),
			GLASS_EFFECT_ON_IMPACT = makeTag("glass_effect_on_impact");

		public static TagKey<Block> makeTag(String path) {
			return TagKey.create(CBCRegistryUtils.getBlockRegistryKey(), CreateBigCannons.resource(path));
		}

		public static TagKey<Block> commonTag(String mainPath, String forgePath, String fabricPath) {
			return makeTag(mainPath);
		}

		public static void addBlocksToBlockTag(TagKey<Block> tag, Block... blocks) {
		}

		public static void addBlocksToBlockTag(TagKey<Block> tag, Supplier<List<? extends Block>> blocks) {
		}

		@SafeVarargs
		public static void addBlocksToBlockTag(TagKey<Block> tag, Supplier<? extends Block>... blocks) {
		}

		@SafeVarargs
		public static void addTagsToBlockTag(TagKey<Block> tag, TagKey<Block>... tags) {
		}

		public static void addOptionalTagsToBlockTag(TagKey<Block> tag, List<Identifier> ops) {
		}

		public static void addOptionalTagsToBlockTag(TagKey<Block> tag, Identifier... ops) {
		}

		public static void sectionRegister() {
		}

		private static void iterateOverCopperSet(CopperBlockSet set, TagKey<Block> tag) {
			for (boolean waxed : Iterate.falseAndTrue) {
				for (CopperBlockSet.Variant<?> variant : set.getVariants()) {
					for (WeatherState weathering : WeatherState.values()) {
						addBlocksToBlockTag(tag, set.get(variant, weathering, waxed));
					}
				}
			}
		}
	}

	public static class CBCItemTags {

        // Crafting tags
		public static final TagKey<Item>
			IMPACT_FUZE_HEAD = makeTag("impact_fuze_head"),
			GUNPOWDER = commonTag("gunpowder", "gunpowders"),
			GEMS_QUARTZ = commonTag("gems_quartz", "gems/quartz"),
			DUSTS_REDSTONE = commonTag("dusts_redstone", "dusts/redstone"),
			STONE = commonTag("stone", "stones"),
			DUST_GLOWSTONE = commonTag("dust_glowstone", "dusts/glowstone"),
			GLASS = commonTag("glass", "glass_blocks"),
			INEXPENSIVE_BIG_CARTRIDGE_SHEET = makeTag("inexpensive_big_cartridge_sheet"),
			NITROPOWDER = makeTag("nitropowder"),
			BIG_CANNON_PROPELLANT = makeTag("big_cannon_propellant"),
			BIG_CANNON_PROPELLANT_BAGS = makeTag("big_cannon_propellant_bags"),
			BIG_CANNON_CARTRIDGES = makeTag("big_cannon_cartridges"),
			BIG_CANNON_PROJECTILES = makeTag("big_cannon_projectiles"),
			AUTOCANNON_AMMO_CONTAINERS = makeTag("autocannon_ammo_containers"),
			FUZES = makeTag("fuzes"),
			SPENT_AUTOCANNON_CASINGS = makeTag("spent_autocannon_casings"),
			AUTOCANNON_CARTRIDGES = makeTag("autocannon_cartridges"),
			AUTOCANNON_ROUNDS = makeTag("autocannon_rounds"),
			GUNPOWDER_PINCH = makeTag("gunpowder_pinch"),
			GUNCOTTON = makeTag("guncotton"),
			CAN_BE_NITRATED = makeTag("can_be_nitrated"),
			HIGH_EXPLOSIVE_MATERIALS = makeTag("high_explosive_materials"),
			NITRO_ACIDIFIERS = makeTag("nitro_acidifiers"),
			GELATINIZERS = makeTag("gelatinizers"),
			GAS_MASKS = makeTag("gas_masks");

		public static TagKey<Item> makeTag(String loc) {
			return CBCRegistryUtils.createItemTag(CreateBigCannons.resource(loc));
		}

		public static TagKey<Item> commonTag(String mainPath, String path) {
			return makeTag(mainPath);
		}

		public static void addItemsToItemTag(TagKey<Item> tag, Item... items) {
		}

		public static void addItemsToItemTag(TagKey<Item> tag, ItemLike... items) {
		}

		@SafeVarargs
		public static void addTagsToItemTag(TagKey<Item> tag, TagKey<Item>... tags) {
		}

		public static void addIdsToItemTag(TagKey<Item> tag, Identifier... ids) {
		}

		public static void addOptionalTagsToItemTag(TagKey<Item> tag, List<Identifier> ops) {
		}

		public static void sectionRegister() {
			addItemsToItemTag(IMPACT_FUZE_HEAD, Items.STONE_BUTTON, Items.POLISHED_BLACKSTONE_BUTTON);
			addTagsToItemTag(INEXPENSIVE_BIG_CARTRIDGE_SHEET, CommonMetal.GOLD.plates, CommonMetal.COPPER.plates);
			addTagsToItemTag(BIG_CANNON_PROPELLANT, BIG_CANNON_PROPELLANT_BAGS, BIG_CANNON_CARTRIDGES);
			addItemsToItemTag(CAN_BE_NITRATED, Items.PAPER);
			addItemsToItemTag(GELATINIZERS, Items.SLIME_BALL);
			addTagsToItemTag(NITRO_ACIDIFIERS, DUSTS_REDSTONE);
		}
	}

	public static class CBCFluidTags {
		public static final TagKey<Fluid>
			MOLTEN_METAL = makeTag("molten_metal");

		public static TagKey<Fluid> makeTag(String loc) {
			return TagKey.create(CBCRegistryUtils.getFluidRegistryKey(), CreateBigCannons.resource(loc));
		}
	}

	public static void register() {
		CBCBlockTags.sectionRegister();
		CBCItemTags.sectionRegister();
	}

	private static Identifier alloyed(String path) {
		return CBCUtils.location("alloyed", path);
	}

	private static Identifier createdeco(String path) {
		return CBCUtils.location("createdeco", path);
	}

}
