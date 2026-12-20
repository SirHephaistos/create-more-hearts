package as.sirhephaistos.createmorehearts.item;

import as.sirhephaistos.createmorehearts.heart.HeartTier;
import as.sirhephaistos.createmorehearts.heart.Hearts;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;

/** Eaten like food (even when not hungry) for one permanent extra heart of its tier. */
public class HeartItem extends Item {
	public final HeartTier tier;

	public HeartItem(HeartTier tier, Properties properties) {
		super(properties);
		this.tier = tier;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		Component why = Hearts.whyCantEat(player, tier);
		if (why != null) {
			if (!level.isClientSide) player.displayClientMessage(why.copy().withStyle(ChatFormatting.RED), true);
			return InteractionResultHolder.fail(stack);
		}
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(stack);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (entity instanceof ServerPlayer player && Hearts.whyCantEat(player, tier) == null) {
			Hearts.set(player, tier, Hearts.count(player, tier) + 1, true);
			CriteriaTriggers.CONSUME_ITEM.trigger(player, stack);
			player.awardStat(Stats.ITEM_USED.get(this));
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6F, 1.4F);
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.0F);
			if (level instanceof ServerLevel server) {
				int c = tier.color;
				server.sendParticles(new DustParticleOptions(new Vector3f((c >> 16 & 255) / 255F, (c >> 8 & 255) / 255F, (c & 255) / 255F), 1.2F),
						player.getX(), player.getY() + 1.0, player.getZ(), 24, 0.4, 0.5, 0.4, 0.0);
				server.sendParticles(net.minecraft.core.particles.ParticleTypes.HEART, player.getX(), player.getY() + 2.0, player.getZ(), 3, 0.3, 0.1, 0.3, 0.0);
			}
			player.displayClientMessage(Component.translatable("message.createmorehearts.ate", Hearts.tierName(tier),
					Hearts.count(player, tier), Hearts.perTier()).withStyle(ChatFormatting.GREEN), true);
			if (!player.getAbilities().instabuild) stack.shrink(1);
		}
		return stack;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.EAT;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 24;
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return tier == HeartTier.STELLAR;
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("tooltip.createmorehearts.heart_tier", tier.number()).withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.translatable("tooltip.createmorehearts.heart_effect").withStyle(ChatFormatting.BLUE));
		if (tier.ordinal() > 0) {
			HeartTier prev = HeartTier.values()[tier.ordinal() - 1];
			tooltip.add(Component.translatable("tooltip.createmorehearts.heart_requires", Hearts.perTier(), Hearts.tierName(prev))
					.withStyle(ChatFormatting.DARK_GRAY));
		}
		Player player = Hearts.clientPlayer.get();
		if (player != null)
			tooltip.add(Component.translatable("tooltip.createmorehearts.heart_progress", Hearts.count(player, tier), Hearts.perTier())
					.withStyle(ChatFormatting.DARK_AQUA));
	}
}
