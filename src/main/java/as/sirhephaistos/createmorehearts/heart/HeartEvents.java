package as.sirhephaistos.createmorehearts.heart;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public final class HeartEvents {
	private HeartEvents() {}

	public static void register() {
		// Hearts are kept on death and when returning from the End.
		ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
			int[] from = Hearts.of(oldPlayer);
			System.arraycopy(from, 0, Hearts.of(newPlayer), 0, from.length);
		});
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			Hearts.apply(newPlayer, false);
			newPlayer.setHealth(alive ? oldPlayer.getHealth() : newPlayer.getMaxHealth());
			Hearts.sync(newPlayer);
		});
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			Hearts.apply(handler.player, false);
			Hearts.sync(handler.player);
		});
		ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> Hearts.sync(player));
	}
}
