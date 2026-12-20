package as.sirhephaistos.createmorehearts.item;

import as.sirhephaistos.createmorehearts.heart.HeartTier;
import as.sirhephaistos.createmorehearts.heart.Hearts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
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

import java.util.List;

/** Undoes the most recently eaten heart. Nothing is refunded. */
public class BrokenHeartItem extends Item {
	public BrokenHeartItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (Hearts.lastEaten(player) == null) {
			if (!level.isClientSide)
				player.displayClientMessage(Component.translatable("message.createmorehearts.nothing_to_break").withStyle(ChatFormatting.RED), true);
			return InteractionResultHolder.fail(stack);
		}
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(stack);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (entity instanceof ServerPlayer player) {
			HeartTier last = Hearts.lastEaten(player);
			if (last != null) {
				Hearts.set(player, last, Hearts.count(player, last) - 1, false);
				player.awardStat(Stats.ITEM_USED.get(this));
				level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WITHER_HURT, SoundSource.PLAYERS, 0.5F, 1.5F);
				level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 0.7F);
				if (level instanceof ServerLevel server)
					server.sendParticles(ParticleTypes.DAMAGE_INDICATOR, player.getX(), player.getY() + 1.2, player.getZ(), 8, 0.3, 0.3, 0.3, 0.1);
				player.displayClientMessage(Component.translatable("message.createmorehearts.broke", Hearts.tierName(last))
						.withStyle(ChatFormatting.DARK_RED), true);
				if (!player.getAbilities().instabuild) stack.shrink(1);
			}
		}
		return stack;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.EAT;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 32;
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("tooltip.createmorehearts.broken_heart").withStyle(ChatFormatting.GRAY));
	}
}
