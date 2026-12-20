package as.sirhephaistos.createmorehearts.mixin;

import as.sirhephaistos.createmorehearts.heart.HeartHolder;
import as.sirhephaistos.createmorehearts.heart.HeartTier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Stores the per-tier heart counts in the player's own save data ("CreateMoreHearts" int array). */
@Mixin(Player.class)
public abstract class PlayerMixin implements HeartHolder {
	@Unique
	private final int[] createmorehearts$hearts = new int[HeartTier.COUNT];

	@Override
	public int[] createmorehearts$getHearts() {
		return createmorehearts$hearts;
	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	private void createmorehearts$save(CompoundTag tag, CallbackInfo ci) {
		tag.putIntArray("CreateMoreHearts", createmorehearts$hearts.clone());
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void createmorehearts$load(CompoundTag tag, CallbackInfo ci) {
		if (!tag.contains("CreateMoreHearts", Tag.TAG_INT_ARRAY)) return;
		int[] saved = tag.getIntArray("CreateMoreHearts");
		java.util.Arrays.fill(createmorehearts$hearts, 0);
		System.arraycopy(saved, 0, createmorehearts$hearts, 0, Math.min(saved.length, createmorehearts$hearts.length));
	}
}
