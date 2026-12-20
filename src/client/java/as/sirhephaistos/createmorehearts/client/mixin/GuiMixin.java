package as.sirhephaistos.createmorehearts.client.mixin;

import as.sirhephaistos.createmorehearts.client.HeartBar;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
	@Shadow
	@Final
	private RandomSource random;

	@Shadow
	protected abstract Player getCameraPlayer();

	/** With the layered bar, lay out the HUD (armor, air, absorption rows) as if max health were 20. */
	@ModifyVariable(method = "renderPlayerHealth", at = @At("STORE"), ordinal = 0)
	private float createmorehearts$oneRow(float maxHealth) {
		Player player = getCameraPlayer();
		return player != null && HeartBar.active(player) ? Math.min(maxHealth, 20F) : maxHealth;
	}

	@Inject(method = "renderHearts", at = @At("HEAD"), cancellable = true)
	private void createmorehearts$renderHearts(GuiGraphics g, Player player, int x, int y, int height, int regenIndex,
			float maxHealth, int currentHealth, int displayHealth, int absorption, boolean highlight, CallbackInfo ci) {
		if (!HeartBar.active(player)) return;
		HeartBar.render(g, player, x, y, height, regenIndex, currentHealth, displayHealth, absorption, highlight, random);
		ci.cancel();
	}
}
