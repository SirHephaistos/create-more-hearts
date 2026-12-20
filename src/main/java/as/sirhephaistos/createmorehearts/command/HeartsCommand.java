package as.sirhephaistos.createmorehearts.command;

import as.sirhephaistos.createmorehearts.heart.HeartTier;
import as.sirhephaistos.createmorehearts.heart.Hearts;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

/** /morehearts get|set|reset, permission level 2. */
public final class HeartsCommand {
	private HeartsCommand() {}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
				Commands.literal("morehearts").requires(s -> s.hasPermission(2))
						.then(Commands.literal("get")
								.then(Commands.argument("player", EntityArgument.player())
										.executes(ctx -> get(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
						.then(Commands.literal("set")
								.then(Commands.argument("player", EntityArgument.player())
										.then(Commands.argument("tier", IntegerArgumentType.integer(1, HeartTier.COUNT))
												.then(Commands.argument("count", IntegerArgumentType.integer(0))
														.executes(ctx -> set(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"),
																IntegerArgumentType.getInteger(ctx, "tier"),
																IntegerArgumentType.getInteger(ctx, "count")))))))
						.then(Commands.literal("reset")
								.then(Commands.argument("player", EntityArgument.player())
										.executes(ctx -> reset(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))));
	}

	private static int get(CommandSourceStack source, ServerPlayer player) {
		MutableComponent msg = Component.translatable("command.createmorehearts.get", player.getDisplayName(), Hearts.total(player),
				(int) player.getMaxHealth());
		for (HeartTier tier : HeartTier.values())
			msg.append("\n ").append(Component.translatable("command.createmorehearts.get_line", tier.number(), Hearts.tierName(tier),
					Hearts.count(player, tier), Hearts.perTier()));
		source.sendSuccess(() -> msg, false);
		return Hearts.total(player);
	}

	private static int set(CommandSourceStack source, ServerPlayer player, int tierNumber, int count) {
		HeartTier tier = HeartTier.byNumber(tierNumber);
		Hearts.set(player, tier, count, true);
		source.sendSuccess(() -> Component.translatable("command.createmorehearts.set", player.getDisplayName(), Hearts.tierName(tier),
				Hearts.count(player, tier), (int) player.getMaxHealth()), true);
		return Hearts.count(player, tier);
	}

	private static int reset(CommandSourceStack source, ServerPlayer player) {
		Hearts.reset(player);
		source.sendSuccess(() -> Component.translatable("command.createmorehearts.reset", player.getDisplayName()), true);
		return 1;
	}
}
