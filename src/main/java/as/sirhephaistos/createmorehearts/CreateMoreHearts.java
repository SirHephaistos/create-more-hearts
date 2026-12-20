package as.sirhephaistos.createmorehearts;

import as.sirhephaistos.createmorehearts.command.HeartsCommand;
import as.sirhephaistos.createmorehearts.config.HeartsConfig;
import as.sirhephaistos.createmorehearts.heart.HeartEvents;
import as.sirhephaistos.createmorehearts.loot.HeartLoot;
import as.sirhephaistos.createmorehearts.registry.ModBlockEntities;
import as.sirhephaistos.createmorehearts.registry.ModBlocks;
import as.sirhephaistos.createmorehearts.registry.ModItems;
import as.sirhephaistos.createmorehearts.registry.ModRecipes;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CreateMoreHearts implements ModInitializer {
	public static final String MOD_ID = "createmorehearts";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		HeartsConfig.load();
		ModBlocks.register();
		ModItems.register();
		ModBlockEntities.register();
		ModRecipes.register();
		HeartEvents.register();
		HeartLoot.register();
		HeartsCommand.register();
		HeartsCommand.registerDebug();
		LOGGER.info("Create More Hearts: forges are warm.");
	}
}
