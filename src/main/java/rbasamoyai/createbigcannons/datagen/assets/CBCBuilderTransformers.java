package rbasamoyai.createbigcannons.datagen.assets;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.api.schematic.requirement.SchematicRequirementRegistries;
import com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.foundation.data.BlockStateGen;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import com.tterrag.registrate.providers.loot.RegistrateBlockLootTables;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;

import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.CopyNameFunction;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import rbasamoyai.createbigcannons.CBCTags;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannon_control.cannon_mount.CannonMountBlock;
import rbasamoyai.createbigcannons.cannon_control.carriage.CannonCarriageBlock;
import rbasamoyai.createbigcannons.cannon_control.carriage.CannonCarriageBlockItem;
import rbasamoyai.createbigcannons.cannon_control.fixed_cannon_mount.FixedCannonMountBlock;
import rbasamoyai.createbigcannons.cannon_loading.CannonLoaderGen;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBarrelBlock;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBlock;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBlockItem;
import rbasamoyai.createbigcannons.cannons.autocannon.breech.AutocannonBreechBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlockItem;
import rbasamoyai.createbigcannons.crafting.boring.CannonDrillGen;
import rbasamoyai.createbigcannons.crafting.builtup.CannonBuilderGen;
import rbasamoyai.createbigcannons.crafting.builtup.CannonBuilderHeadBlock;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastMouldBlock;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.index.CBCItems;
import rbasamoyai.createbigcannons.munitions.autocannon.ammo_container.AutocannonAmmoContainerBlock;
import rbasamoyai.createbigcannons.munitions.autocannon.ammo_container.AutocannonAmmoContainerItem;
import rbasamoyai.createbigcannons.munitions.big_cannon.BigCannonMunitionBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCannonPropellantBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCartridgeBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCartridgeBlockItem;
import rbasamoyai.createbigcannons.utils.CBCUtils;

public class CBCBuilderTransformers {

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> cannonBarrel(String material, boolean bored) {
		NonNullUnaryOperator<BlockBuilder<T, P>> b1 = cannonPart(CreateBigCannons.resource("block/cannon_barrel"),
			"cannon_barrel/" + material + "_cannon_barrel_side",
			"cannon_barrel/" + (bored ? "" : "unbored_") + material + "_cannon_barrel_end");
		return bored ? b1.andThen(b -> b.tag(CBCTags.CBCBlockTags.REDUCES_SPREAD)) : b1;
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> builtUpCannonBarrel(String material, boolean bored) {
		NonNullUnaryOperator<BlockBuilder<T, P>> b1 = cannonPart(CreateBigCannons.resource("block/built_up_cannon_barrel"),
			"cannon_barrel/built_up_" + material + "_cannon_barrel_side",
			"cannon_barrel/" + (bored ? "" : "unbored_") + "built_up_" + material + "_cannon_barrel_end");
		return bored ? b1.andThen(b -> b.tag(CBCTags.CBCBlockTags.REDUCES_SPREAD)) : b1;
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> cannonChamber(String material, boolean bored) {
		NonNullUnaryOperator<BlockBuilder<T, P>> b1 = cannonPart(CBCUtils.location("block/cube_column"),
			"cannon_chamber/" + material + "_cannon_chamber_side",
			"cannon_chamber/" + (bored ? "" : "unbored_") + material + "_cannon_chamber_end");
		return bored ? b1.andThen(b -> b.tag(CBCTags.CBCBlockTags.THICK_TUBING).tag(CBCTags.CBCBlockTags.REDUCES_SPREAD)) : b1;
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> builtUpCannonChamber(String material, boolean bored) {
		NonNullUnaryOperator<BlockBuilder<T, P>> b1 = cannonPart(CreateBigCannons.resource("block/built_up_cannon_chamber"),
			"cannon_chamber/built_up_" + material + "_cannon_chamber_side",
			"cannon_chamber/" + (bored ? "" : "unbored_") + "built_up_" + material + "_cannon_chamber_end");
		return bored ? b1.andThen(b -> b.tag(CBCTags.CBCBlockTags.THICK_TUBING).tag(CBCTags.CBCBlockTags.REDUCES_SPREAD)) : b1;
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> thickCannonChamber(String material, boolean bored) {
		NonNullUnaryOperator<BlockBuilder<T, P>> b1 = cannonPart(CreateBigCannons.resource("block/thick_cannon_chamber"),
			"cannon_chamber/thick_" + material + "_cannon_chamber_side",
			"cannon_chamber/" + (bored ? "" : "unbored_") + "thick_" + material + "_cannon_chamber_end");
		return bored ? b1.andThen(b -> b.tag(CBCTags.CBCBlockTags.THICK_TUBING).tag(CBCTags.CBCBlockTags.REDUCES_SPREAD)) : b1;
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> cannonPart(Identifier model, String side, String end) {
		Identifier sideLoc = CreateBigCannons.resource("block/" + side);
		Identifier endLoc = CreateBigCannons.resource("block/" + end);
		return b -> b.properties(p -> p.noOcclusion());
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> sizedHollowCannon(String sizePath, String pathAndMaterial) {
		Identifier baseLoc = CreateBigCannons.resource("block/" + sizePath + "_cannon_tube");
		Identifier tubeLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_cannon_tube");
		return b -> b.properties(p -> p.noOcclusion());
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> cannonEnd(String pathAndMaterial) {
		Identifier baseLoc = CreateBigCannons.resource("block/cannon_end");
		Identifier sideLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_cannon_end_side");
		Identifier topLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_cannon_end_top");
		Identifier bottomLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_cannon_end_bottom");
		Identifier knobLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_cannon_end_knob");
		return b -> b.properties(p -> p.noOcclusion());
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> dropMortarEnd(String pathAndMaterial) {
		Identifier baseLoc = CreateBigCannons.resource("block/drop_mortar_end");
		Identifier sideLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_cannon_end_side");
		Identifier topLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_cannon_end_top");
		Identifier bottomLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_cannon_end_bottom");
		Identifier knobLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_cannon_end_knob");
		Identifier spikeLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_drop_mortar_end_spike");
		return b -> b.properties(p -> p.noOcclusion());
	}

	public static <T extends Block & BigCannonBlock, P> NonNullUnaryOperator<BlockBuilder<T, P>> slidingBreech(String pathAndMaterial) {
		Identifier itemBaseLoc = CreateBigCannons.resource("block/sliding_breech_item");
		Identifier holeLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_sliding_breech_hole");
		Identifier sideLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_sliding_breech_side");
		Identifier sideHoleLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_sliding_breech_side_hole");
		Identifier insideLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_sliding_breech_inside");
		Identifier breechblockTopLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_sliding_breech_breechblock_top");
		Identifier breechblockEndLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_sliding_breech_breechblock_end");
		Identifier breechblockSideLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_sliding_breech_breechblock_side");
		Identifier breechblockBottomLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_sliding_breech_breechblock_bottom");
		return b -> b.properties(p -> p.noOcclusion())
			.item(BigCannonBlockItem::new)
			.build();
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> slidingBreechUnbored(String pathAndMaterial) {
		return b -> b.properties(p -> p.noOcclusion());
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> slidingBreechIncomplete(String pathAndMaterial) {
		return b -> b.properties(p -> p.noOcclusion());
	}

	public static <T extends Block & BigCannonBlock, P> NonNullUnaryOperator<BlockBuilder<T, P>> screwBreech(String pathAndMaterial) {
		Identifier baseLoc = CreateBigCannons.resource("block/screw_breech");
		Identifier itemBaseLoc = CreateBigCannons.resource("block/screw_breech_item");
		Identifier topLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_screw_breech_top");
		Identifier bottomLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_screw_breech_bottom");
		Identifier sideLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_screw_breech_side");
		Identifier lockLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_screw_lock");
		return b -> b.properties(p -> p.noOcclusion())
			.item(BigCannonBlockItem::new)
			.build();
	}

	public static <T extends Block & BigCannonBlock, P> NonNullUnaryOperator<BlockBuilder<T, P>> screwBreechUnbored(String pathAndMaterial, String typePathAndMaterial) {
		Identifier baseLoc = CreateBigCannons.resource("block/screw_breech");
		Identifier itemBaseLoc = CreateBigCannons.resource("block/screw_breech_item");
		Identifier topLoc = CreateBigCannons.resource("block/" + typePathAndMaterial + "_screw_breech_top");
		Identifier bottomLoc = CreateBigCannons.resource("block/" + typePathAndMaterial + "_screw_breech_bottom");
		Identifier sideLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_screw_breech_side");
		return b -> b.properties(p -> p.noOcclusion())
			.item(BigCannonBlockItem::new)
			.build();
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> screwBreechIncomplete(String pathAndMaterial) {
		return b -> b.properties(p -> p.noOcclusion());
	}

	public static <T extends Item, P> NonNullUnaryOperator<ItemBuilder<T, P>> screwLock(String pathAndMaterial) {
		return b -> b;
	}

	public static <T extends Block & AutocannonBlock, P> NonNullUnaryOperator<BlockBuilder<T, P>> autocannonBarrel(String pathAndMaterial) {
		Identifier texLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_autocannon");
		return b -> b.properties(p -> p.noOcclusion())
			.item(AutocannonBlockItem::new)
			.build();
	}

	public static <T extends Block & AutocannonBlock, P> NonNullUnaryOperator<BlockBuilder<T, P>> autocannonBreech(String pathAndMaterial, boolean complete) {
		Identifier texLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_autocannon");
		Identifier tex1Loc = CreateBigCannons.resource("block/" + pathAndMaterial + "_autocannon_1");
		Identifier baseLoc = CreateBigCannons.resource("block/autocannon/breech");
		Identifier handleLoc = CreateBigCannons.resource("block/autocannon/breech_handle");
		NonNullUnaryOperator<BlockBuilder<T, P>> result = b -> b.properties(p -> p.noOcclusion());
		if (complete) {
			result = result.andThen(b -> b.item(AutocannonBlockItem::new)
				.build());
		} else {
			result = result.andThen(b -> b.item(AutocannonBlockItem::new)
				.build());
		}
		return result;
	}

	public static <T extends Block & AutocannonBlock, P> NonNullUnaryOperator<BlockBuilder<T, P>> autocannonRecoilSpring(String pathAndMaterial, boolean complete) {
		Identifier texLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_autocannon");
		NonNullUnaryOperator<BlockBuilder<T, P>> result = b -> b.properties(p -> p.noOcclusion());
		if (complete) {
			result = result.andThen(b -> b.item(AutocannonBlockItem::new)
				.build());
		} else {
			result = result.andThen(b -> b.item(AutocannonBlockItem::new)
				.build());
		}
		return result;
	}

	public static <T extends Block & AutocannonBlock, P> NonNullUnaryOperator<BlockBuilder<T, P>> unboredAutocannonBarrel(String pathAndMaterial) {
		return unboredAutocannonBlock(CreateBigCannons.resource("block/" + pathAndMaterial + "_autocannon"),
			CreateBigCannons.resource("block/" + pathAndMaterial + "_autocannon_1"),
			CreateBigCannons.resource("block/autocannon/unbored_barrel"));
	}

	public static <T extends Block & AutocannonBlock, P> NonNullUnaryOperator<BlockBuilder<T, P>> unboredAutocannonRecoilSpring(String pathAndMaterial) {
		return unboredAutocannonBlock(CreateBigCannons.resource("block/" + pathAndMaterial + "_autocannon"),
			CreateBigCannons.resource("block/" + pathAndMaterial + "_autocannon_1"),
			CreateBigCannons.resource("block/autocannon/unbored_recoil_spring"));
	}

	public static <T extends Block & AutocannonBlock, P> NonNullUnaryOperator<BlockBuilder<T, P>> unboredAutocannonBreech(String pathAndMaterial) {
		return unboredAutocannonBlock(CreateBigCannons.resource("block/" + pathAndMaterial + "_autocannon"),
			CreateBigCannons.resource("block/" + pathAndMaterial + "_autocannon_1"),
			CreateBigCannons.resource("block/autocannon/unbored_breech"));
	}

	private static <T extends Block & AutocannonBlock, P> NonNullUnaryOperator<BlockBuilder<T, P>> unboredAutocannonBlock(Identifier tex, Identifier tex1, Identifier model) {
		return b -> b.properties(p -> p.noOcclusion())
			.item(AutocannonBlockItem::new)
			.build();
	}

	public static <T extends Item, P> NonNullUnaryOperator<ItemBuilder<T, P>> autocannonBreechExtractor(String pathAndMaterial) {
		return b -> b;
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> ramHead() {
		return b -> b.properties(p -> p.noOcclusion());
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> wormHead() {
		return b -> b.properties(p -> p.noOcclusion());
	}

	public static <T extends DirectionalAxisKineticBlock, P> NonNullUnaryOperator<BlockBuilder<T, P>> cannonLoader() {
		return b -> b.properties(p -> p.noOcclusion())
			.item()
			.build();
	}

	public static <T extends DirectionalAxisKineticBlock, P> NonNullUnaryOperator<BlockBuilder<T, P>> cannonDrill() {
		return b -> b.properties(p -> p.noOcclusion())
			.item()
			.build();
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> cannonDrillBit() {
		return b -> b.properties(p -> p.noOcclusion());
	}

	public static <T extends DirectionalAxisKineticBlock, P> NonNullUnaryOperator<BlockBuilder<T, P>> cannonBuilder() {
		return b -> b.properties(p -> p.noOcclusion())
			.item()
			.build();
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> cannonBuilderHead() {
		Identifier notAttachedLoc = CreateBigCannons.resource("block/cannon_builder/cannon_builder_head");
		Identifier attachedLoc = CreateBigCannons.resource("block/cannon_builder/cannon_builder_head_attached");
		return b -> b.properties(p -> p.noOcclusion());
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> projectileLegacy(String pathAndMaterial) {
		return projectile(pathAndMaterial, true);
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> projectile(String pathAndMaterial) {
		return projectile(pathAndMaterial, false);
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> projectile(String pathAndMaterial, boolean useStandardModel) {
		Identifier baseLoc = CreateBigCannons.resource(String.format("block/%sprojectile_block", useStandardModel ? "standard_" : ""));
		Identifier sideLoc = CreateBigCannons.resource("block/" + pathAndMaterial);
		Identifier topLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_top");
		Identifier bottomLoc = CreateBigCannons.resource("block/" + pathAndMaterial + "_bottom");
		return b -> b.properties(p -> p.noOcclusion());
	}

	public static <T extends Item, P> NonNullUnaryOperator<ItemBuilder<T, P>> fuzedProjectileItem(String pathAndMaterial) {
		return b -> b;
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> powderCharge() {
		Identifier baseLoc = CreateBigCannons.resource("block/powder_charge");
		return b -> b.properties(p -> p.noOcclusion());
	}

	public static <T extends BigCartridgeBlock & BigCannonPropellantBlock, P> NonNullUnaryOperator<BlockBuilder<T, P>> bigCartridge() {
		Identifier filledLoc = CreateBigCannons.resource("block/big_cartridge_filled");
		Identifier emptyLoc = CreateBigCannons.resource("block/big_cartridge_empty");
		return b -> b.properties(p -> p.noOcclusion())
            .tag(AllBlockTags.SAFE_NBT.tag)
			.item(BigCartridgeBlockItem::new)
			.tag(CBCTags.CBCItemTags.BIG_CANNON_CARTRIDGES)
			.build();
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> autocannonAmmoContainer(boolean isCreative) {
		String root = isCreative ? "creative": "regular";
		return b -> b
			.item(AutocannonAmmoContainerItem::new)
			.properties(p -> p.stacksTo(1))
			.properties(p -> isCreative ? p.rarity(Rarity.EPIC) : p)
			.tag(CBCTags.CBCItemTags.AUTOCANNON_AMMO_CONTAINERS)
			.build();
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> cannonMount() {
		Identifier baseLoc = CreateBigCannons.resource("block/cannon_mount/cannon_mount");
		Identifier flipLoc = CreateBigCannons.resource("block/cannon_mount/cannon_mount_flipped");
		return b -> b.properties(p -> p.noOcclusion())
			.tag(AllBlockTags.SAFE_NBT.tag)
			.item()
			.build();
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> yawController() {
		return b -> b.properties(p -> p.noOcclusion())
			.tag(AllBlockTags.SAFE_NBT.tag)
			.item()
			.build();
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> cannonMountExtension() {
		return b -> b.properties(p -> p.noOcclusion())
			.tag(AllBlockTags.SAFE_NBT.tag)
			.item()
			.build();
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> fixedCannonMount() {
		String key = "block/cannon_mount/fixed_cannon_mount_";
		return b -> b.properties(p -> p.noOcclusion())
			.tag(AllBlockTags.SAFE_NBT.tag)
			.item()
			.build();
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> cannonCarriage() {
		return b -> b.properties(p -> p.noOcclusion())
			.tag(AllBlockTags.SAFE_NBT.tag)
			.item(CannonCarriageBlockItem::new)
			.build();
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> invisibleWithParticle(String path) {
		return b -> b.properties(p -> p.noOcclusion());
	}

	public static <T extends Item, P> NonNullUnaryOperator<ItemBuilder<T, P>> slidingBreechblock(String pathAndMaterial) {
		return b -> b;
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> castMould(String size) {
		return b -> b.properties(p -> p.mapColor(MapColor.PODZOL))
			.properties(p -> p.strength(2.0f, 3.0f))
			.properties(p -> p.sound(SoundType.WOOD))
			.properties(p -> p.noOcclusion())
			.tag(BlockTags.MINEABLE_WITH_AXE)
            .onRegister(c -> SchematicRequirementRegistries.BLOCKS.register(c, (state, be) -> {
                List<ItemStack> stacks = new ArrayList<>();
                stacks.add(new ItemStack(state.getBlock()));
                if (state.getValue(CannonCastMouldBlock.SAND))
                    stacks.add(CBCBlocks.CASTING_SAND.asStack());
                return new ItemRequirement(ItemRequirement.ItemUseType.CONSUME, stacks);
            }))
			.item()
			.build();
	}

	public static <T extends Block> NonNullBiConsumer<RegistrateBlockLootTables, T> castIronScrapLoot(int count) {
		return (t, u) -> t.add(u, t.createSingleItemTableWithSilkTouch(u, CBCItems.CAST_IRON_NUGGET.get(), ConstantValue.exactly(count)));
	}

	public static <T extends Block> NonNullBiConsumer<RegistrateBlockLootTables, T> bronzeScrapLoot(int count) {
		return (t, u) -> t.add(u, t.createSingleItemTableWithSilkTouch(u, CBCItems.BRONZE_SCRAP.get(), ConstantValue.exactly(count)));
	}

	public static <T extends Block> NonNullBiConsumer<RegistrateBlockLootTables, T> steelScrapLoot(int count) {
		return (t, u) -> t.add(u, t.createSingleItemTableWithSilkTouch(u, CBCItems.STEEL_SCRAP.get(), ConstantValue.exactly(count)));
	}

	public static <T extends Block> NonNullBiConsumer<RegistrateBlockLootTables, T> nethersteelScrapLoot(int count) {
		return (t, u) -> {};
	}

	public static <T extends Block> NonNullBiConsumer<RegistrateBlockLootTables, T> tracerProjectileLoot() {
		return (t, u) -> {};
	}

	public static <T extends Block> NonNullBiConsumer<RegistrateBlockLootTables, T> tracerProjectileLoot(
            NonNullFunction<CopyComponentsFunction.Builder, CopyComponentsFunction.Builder> additionalCopyData) {
		return (t, u) -> {};
	}

	public static <T extends Block> NonNullBiConsumer<RegistrateBlockLootTables, T> shellLoot(
            NonNullFunction<CopyComponentsFunction.Builder, CopyComponentsFunction.Builder> additionalCopyData) {
		return (t, u) -> {};
	}

	public static <T extends Block> NonNullBiConsumer<RegistrateBlockLootTables, T> shellLoot() {
		return (t, u) -> {};
	}

	public static <T extends Block> NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockstateProvider> builtUpCannon() {
		return (c, p) -> {};
	}

	public static <T extends Block> NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockstateProvider> simpleBlock(String path) {
		return (c, p) -> {};
	}

	public static <T extends Block> NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockstateProvider> trafficCone() {
		return (c, p) -> {};
	}

	public static <T extends Block, P> NonNullUnaryOperator<BlockBuilder<T, P>> dropMortarShell() {
		return b -> b.properties(p -> p.noOcclusion());
	}

	public static <T extends Item, P> NonNullUnaryOperator<ItemBuilder<T, P>> dropMortarShellItem() {
		return b -> b;
	}

}
