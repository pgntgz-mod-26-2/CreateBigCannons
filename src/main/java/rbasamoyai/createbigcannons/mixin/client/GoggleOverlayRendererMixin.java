package rbasamoyai.createbigcannons.mixin.client;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.equipment.goggles.GoggleOverlayRenderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import rbasamoyai.createbigcannons.block_armor_properties.BlockArmorInspectionToolItem;

@Mixin(GoggleOverlayRenderer.class)
public class GoggleOverlayRendererMixin { // TODO c6 playtest, possibly move to common?

	@WrapOperation(method = "renderOverlay", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/equipment/goggles/GoggleOverlayRenderer;addPistonPoleLength(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/core/BlockPos;ZLjava/util/List;)V"))
	private static void createbigcannons$renderOverlay(ClientLevel level, BlockPos pos, boolean wearingGoggles, List<Component> tooltip, Operation<Void> original) {
        original.call(level, pos, wearingGoggles, tooltip);
		Minecraft minecraft = Minecraft.getInstance();
		if (BlockArmorInspectionToolItem.isHoldingTool(minecraft.player))
            BlockArmorInspectionToolItem.addBlockArmorInfo(tooltip, level, pos, level.getBlockState(pos));
    }

}
