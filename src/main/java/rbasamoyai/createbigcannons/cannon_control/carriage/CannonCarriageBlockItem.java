package rbasamoyai.createbigcannons.cannon_control.carriage;

import java.util.function.Consumer;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import rbasamoyai.createbigcannons.base.CBCTooltip;

public class CannonCarriageBlockItem extends BlockItem {

	public CannonCarriageBlockItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext ctx, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, ctx, display, tooltip, flag);
		if (ctx != null) {
			java.util.List<Component> list = new java.util.ArrayList<>();
			CBCTooltip.appendCannonCarriageText(stack, ctx, list, flag, this);
			list.forEach(tooltip);
		}
	}

}
