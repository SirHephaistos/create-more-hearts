package as.sirhephaistos.createmorehearts.client;

import as.sirhephaistos.createmorehearts.client.ponder.CmhPonderPlugin;
import as.sirhephaistos.createmorehearts.heart.HeartTier;
import as.sirhephaistos.createmorehearts.heart.Hearts;
import as.sirhephaistos.createmorehearts.machine.ForgeBlock;
import as.sirhephaistos.createmorehearts.registry.ModBlockEntities;
import as.sirhephaistos.createmorehearts.registry.ModBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public class CreateMoreHeartsClient implements ClientModInitializer {
	/** Last counts received from the server; copied onto the local player each tick (it is recreated on respawn). */
	private static final int[] HEARTS = new int[HeartTier.COUNT];

	@Override
	public void onInitializeClient() {
		Hearts.clientPlayer = () -> Minecraft.getInstance().player;
		ClientPlayNetworking.registerGlobalReceiver(Hearts.SYNC, (client, handler, buf, sender) -> {
			int[] counts = buf.readVarIntArray();
			client.execute(() -> {
				java.util.Arrays.fill(HEARTS, 0);
				System.arraycopy(counts, 0, HEARTS, 0, Math.min(counts.length, HEARTS.length));
				copyToPlayer(client);
			});
		});
		ClientTickEvents.END_CLIENT_TICK.register(CreateMoreHeartsClient::copyToPlayer);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> java.util.Arrays.fill(HEARTS, 0));

		for (ForgeBlock forge : ModBlocks.FORGES) BlockRenderLayerMap.INSTANCE.putBlock(forge, RenderType.cutout());
		ForgeRenderer.initPartials();
		BlockEntityRenderers.register(ModBlockEntities.FORGE, ForgeRenderer::new);
		net.createmod.ponder.foundation.PonderIndex.addPlugin(new CmhPonderPlugin());
	}

	private static void copyToPlayer(Minecraft client) {
		if (client.player != null) System.arraycopy(HEARTS, 0, Hearts.of(client.player), 0, HEARTS.length);
	}
}
