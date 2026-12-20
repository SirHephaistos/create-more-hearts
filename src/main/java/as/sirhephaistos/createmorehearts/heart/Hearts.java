package as.sirhephaistos.createmorehearts.heart;

import as.sirhephaistos.createmorehearts.CreateMoreHearts;
import as.sirhephaistos.createmorehearts.config.HeartsConfig;
import as.sirhephaistos.createmorehearts.registry.ModItems;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.Supplier;

/** Per-player heart counts, the max health modifier they produce, and the tier gating rules. */
public final class Hearts {
	public static final UUID MODIFIER_ID = UUID.fromString("6a1c5f0e-3b7d-4e29-9c41-c3e4a8f7b2d1");
	/** Server to client: the player's per-tier counts. */
	public static final ResourceLocation SYNC = CreateMoreHearts.id("sync");
	/** Set by the client entrypoint so item tooltips can show the local player's progress. */
	public static Supplier<Player> clientPlayer = () -> null;

	private Hearts() {}

	public static int[] of(Player player) {
		return ((HeartHolder) player).createmorehearts$getHearts();
	}

	public static int perTier() {
		return HeartsConfig.get().heartsPerTier;
	}

	public static int total(Player player) {
		int sum = 0;
		for (int c : of(player)) sum += c;
		return sum;
	}

	public static int count(Player player, HeartTier tier) {
		return of(player)[tier.ordinal()];
	}

	public static Component tierName(HeartTier tier) {
		return ModItems.HEARTS.get(tier).getDescription();
	}

	/** Why this heart can't be eaten now, or null when it can. */
	@Nullable
	public static Component whyCantEat(Player player, HeartTier tier) {
		int[] counts = of(player);
		int per = perTier();
		if (total(player) >= HeartsConfig.get().maxTotal)
			return Component.translatable("message.createmorehearts.max_total", HeartsConfig.get().maxTotal);
		if (counts[tier.ordinal()] >= per)
			return Component.translatable("message.createmorehearts.tier_full", tierName(tier), per);
		if (tier.ordinal() > 0 && counts[tier.ordinal() - 1] < per) {
			HeartTier prev = HeartTier.values()[tier.ordinal() - 1];
			return Component.translatable("message.createmorehearts.needs_tier", tierName(prev),
					counts[prev.ordinal()], per, tierName(tier));
		}
		return null;
	}

	/** The tier of the most recently eaten heart (highest tier with any eaten), or null. */
	@Nullable
	public static HeartTier lastEaten(Player player) {
		int[] counts = of(player);
		for (int i = counts.length - 1; i >= 0; i--) if (counts[i] > 0) return HeartTier.values()[i];
		return null;
	}

	public static void set(ServerPlayer player, HeartTier tier, int count, boolean healGain) {
		of(player)[tier.ordinal()] = Math.max(0, Math.min(perTier(), count));
		apply(player, healGain);
		sync(player);
	}

	public static void reset(ServerPlayer player) {
		java.util.Arrays.fill(of(player), 0);
		apply(player, false);
		sync(player);
	}

	/** Re-applies the max health modifier from the stored counts. */
	public static void apply(ServerPlayer player, boolean healGain) {
		AttributeInstance inst = player.getAttribute(Attributes.MAX_HEALTH);
		if (inst == null) return;
		float oldMax = player.getMaxHealth();
		inst.removeModifier(MODIFIER_ID);
		int hearts = Math.min(total(player), HeartsConfig.get().maxTotal);
		double bonus = hearts * HeartsConfig.get().hpPerHeart;
		if (bonus != 0)
			inst.addPermanentModifier(new AttributeModifier(MODIFIER_ID, "Create More Hearts", bonus, AttributeModifier.Operation.ADDITION));
		float newMax = player.getMaxHealth();
		if (player.getHealth() > newMax) player.setHealth(newMax);
		else if (healGain && newMax > oldMax) player.heal(newMax - oldMax);
	}

	public static void sync(ServerPlayer player) {
		FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
		buf.writeVarIntArray(of(player));
		ServerPlayNetworking.send(player, SYNC, buf);
	}
}
