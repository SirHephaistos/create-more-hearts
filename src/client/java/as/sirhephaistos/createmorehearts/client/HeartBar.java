package as.sirhephaistos.createmorehearts.client;

import as.sirhephaistos.createmorehearts.CreateMoreHearts;
import as.sirhephaistos.createmorehearts.config.HeartsConfig;
import as.sirhephaistos.createmorehearts.heart.HeartTier;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

/**
 * One row of hearts for any max health. Each 20 HP band is a layer: layer 1 is vanilla red, layer k uses tier k-1's
 * colour from textures/gui/hearts.png (18x90: row = tier, full heart at x=0, half at x=9).
 * Poison, wither and freezing keep the single row and draw every layer with vanilla's sprite for that state.
 */
public final class HeartBar {
	private static final ResourceLocation ICONS = new ResourceLocation("textures/gui/icons.png");
	private static final ResourceLocation HEARTS = CreateMoreHearts.id("textures/gui/hearts.png");
	private static final int LAYER_HP = 20;
	private static Boolean sheetPresent;

	private HeartBar() {}

	/** Whether the custom bar replaces vanilla for this player this frame. */
	public static boolean active(Player player) {
		return HeartsConfig.get().customHeartBar && player.getMaxHealth() > LAYER_HP;
	}

	/** u of vanilla's full-heart sprite for the player's state (icons.png), or -1 when no status applies. */
	private static int statusU(Player player) {
		if (player.hasEffect(MobEffects.POISON)) return 88;
		if (player.hasEffect(MobEffects.WITHER)) return 124;
		if (player.isFullyFrozen()) return 178;
		return -1;
	}

	public static void resetSheetCheck() {
		sheetPresent = null;
	}

	private static boolean sheetPresent() {
		if (sheetPresent == null)
			sheetPresent = Minecraft.getInstance().getResourceManager().getResource(HEARTS).isPresent();
		return sheetPresent;
	}

	/** Half-hearts shown at slot i (0..9) for a health value, counting every layer below. */
	private static int slotValue(int health, int i) {
		int layers = health / LAYER_HP;
		return 2 * layers + Mth.clamp(health % LAYER_HP - 2 * i, 0, 2);
	}

	public static void render(GuiGraphics g, Player player, int x, int y, int rowHeight, int regenIndex, int health,
			int displayHealth, int absorption, boolean highlight, RandomSource random) {
		int v = player.level().getLevelData().isHardcore() ? 45 : 0;
		int fullLayers = health / LAYER_HP;
		int rem = health % LAYER_HP;
		int status = statusU(player);

		for (int i = 0; i < 10; i++) {
			int px = x + i * 8;
			int py = y;
			if (health + absorption <= 4) py += random.nextInt(2);
			if (i == regenIndex) py -= 2;

			g.blit(ICONS, px, py, highlight ? 25 : 16, v, 9, 9);
			if (highlight && slotValue(displayHealth, i) > slotValue(health, i))
				g.blit(ICONS, px, py, 70, v, 9, 9);
			int slotHp = Mth.clamp(rem - 2 * i, 0, 2);
			if (status >= 0) {
				// Poisoned, withered or frozen: one vanilla status heart per slot, still a single row.
				if (fullLayers >= 1 || slotHp > 0)
					g.blit(ICONS, px, py, fullLayers == 0 && slotHp == 1 ? status + 9 : status, v, 9, 9);
				continue;
			}
			if (fullLayers >= 1) drawLayer(g, fullLayers, false, px, py, v);
			if (slotHp > 0) drawLayer(g, fullLayers + 1, slotHp == 1, px, py, v);
		}

		// Absorption: vanilla golden hearts on the rows above, like vanilla does after the health row.
		int absHearts = Mth.ceil(absorption / 2.0);
		for (int k = 0; k < absHearts; k++) {
			int m = 10 + k;
			int px = x + (m % 10) * 8;
			int py = y - (m / 10) * rowHeight;
			if (health + absorption <= 4) py += random.nextInt(2);
			g.blit(ICONS, px, py, 16, v, 9, 9);
			boolean half = 2 * k + 1 == absorption;
			g.blit(ICONS, px, py, half ? 169 : 160, v, 9, 9);
		}
	}

	private static int layerColor(int layer) {
		return layer <= 1 ? 0xFFFF5555 : 0xFF000000 | HeartTier.byNumber(layer - 1).color;
	}

	private static void drawLayer(GuiGraphics g, int layer, boolean half, int px, int py, int v) {
		if (layer <= 1) {
			g.blit(ICONS, px, py, half ? 61 : 52, v, 9, 9);
			return;
		}
		HeartTier tier = HeartTier.byNumber(layer - 1);
		if (sheetPresent()) {
			g.blit(HEARTS, px, py, half ? 9 : 0, tier.ordinal() * 9, 9, 9, 18, 90);
		} else {
			// No sprite sheet (e.g. a resource pack removed it): tint vanilla's white heart.
			int c = tier.color;
			RenderSystem.setShaderColor((c >> 16 & 255) / 255F, (c >> 8 & 255) / 255F, (c & 255) / 255F, 1F);
			g.blit(ICONS, px, py, half ? 79 : 70, v, 9, 9);
			RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
		}
	}
}
