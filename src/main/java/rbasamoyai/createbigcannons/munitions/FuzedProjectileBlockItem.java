package rbasamoyai.createbigcannons.munitions;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.munitions.big_cannon.ProjectileBlockItem;
import rbasamoyai.createbigcannons.munitions.fuzes.FuzeItem;

public class FuzedProjectileBlockItem extends ProjectileBlockItem {

	public FuzedProjectileBlockItem(Block block, Properties properties) {
		super(block, properties.component(CBCDataComponents.FUZE, ItemContainerContents.EMPTY));
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext ctx, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltipAdder, TooltipFlag flag) {
		super.appendHoverText(stack, ctx, display, tooltipAdder, flag);
		java.util.List<Component> tooltip = new java.util.ArrayList<>();
        ItemContainerContents items = stack.getOrDefault(CBCDataComponents.FUZE, ItemContainerContents.EMPTY);
		ItemStack fuze = items.copyOne();
		if (!fuze.isEmpty()) {
			tooltip.add(CreateLang.builder("block")
				.translate(CreateBigCannons.MOD_ID + ".shell.tooltip.fuze")
				.add(Component.literal(" "))
				.add(fuze.getDisplayName().copy())
				.component());
			if (fuze.getItem() instanceof FuzeItem) {
				List<Component> subTooltip = new ArrayList<>();
				fuze.getItem().appendHoverText(fuze, ctx, display, subTooltip::add, flag);
				subTooltip.replaceAll(sibling -> Component.literal("  ").append(sibling).withStyle(ChatFormatting.GRAY));
				tooltip.addAll(subTooltip);
			}
		}
		tooltip.forEach(tooltipAdder);
	}

}
