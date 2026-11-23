package rbasamoyai.createbigcannons.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBehaviour.ValueSettings;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsScreen;

@Mixin(ValueSettingsScreen.class)
public interface ValueSettingsScreenAccessor {
	@Invoker("getClosestCoordinate")
	ValueSettings callGetClosestCoordinate(int mouseX, int mouseY);
}
