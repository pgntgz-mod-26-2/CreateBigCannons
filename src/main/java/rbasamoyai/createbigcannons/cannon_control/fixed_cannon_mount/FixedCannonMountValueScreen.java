package rbasamoyai.createbigcannons.cannon_control.fixed_cannon_mount;

import java.util.function.Consumer;

import com.mojang.blaze3d.platform.Window;
import com.simibubi.create.AllKeys;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBehaviour.ValueSettings;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsScreen;

import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import rbasamoyai.createbigcannons.multiloader.NetworkPlatform;
import rbasamoyai.createbigcannons.network.ServerboundSetFixedCannonMountValuePacket;

public class FixedCannonMountValueScreen extends ValueSettingsScreen {

	private final boolean pitch;
	private final BlockPos posCopy;

	public FixedCannonMountValueScreen(BlockPos pos, ValueSettingsBoard board, ValueSettings valueSettings,
                                       Consumer<ValueSettings> onHover, boolean pitch, int netId) {
		super(pos, board, valueSettings, onHover, netId);
		this.pitch = pitch;
		this.posCopy = pos;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (this.minecraft != null && this.minecraft.options.keyUse.matchesMouse(event)) {
			this.saveAndClose(event.x(), event.y());
			return true;
		}
		return super.mouseReleased(event);
	}

	@Override
	public boolean keyReleased(KeyEvent event) {
		if (this.minecraft != null && this.minecraft.options.keyUse.matches(event)) {
			Window window = this.minecraft.getWindow();
			double mouseX = this.minecraft.mouseHandler.xpos() * (double) window.getGuiScaledWidth() / (double) window.getScreenWidth();
			double mouseY = this.minecraft.mouseHandler.ypos() * (double) window.getGuiScaledHeight() / (double) window.getScreenHeight();
			this.saveAndClose(mouseX, mouseY);
			return true;
		}
		return super.keyReleased(event);
	}

	protected void saveAndClose(double pMouseX, double pMouseY) {
		ValueSettings closest = ((rbasamoyai.createbigcannons.mixin.client.ValueSettingsScreenAccessor) (Object) this)
			.callGetClosestCoordinate((int) pMouseX, (int) pMouseY);
		// FIXME: value settings may be face-sensitive on future components - taken from ValueSettingsScreen#saveAndClose
		NetworkPlatform.sendToServer(new ServerboundSetFixedCannonMountValuePacket(this.posCopy, closest.row(), closest.value(),
			null, null, Direction.UP, AllKeys.ctrlDown(), this.pitch));
		this.onClose();
	}

}
