package as.sirhephaistos.createmorehearts.client.ponder;

import as.sirhephaistos.createmorehearts.CreateMoreHearts;
import as.sirhephaistos.createmorehearts.registry.ModItems;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public class CmhPonderPlugin implements PonderPlugin {
	@Override
	public String getModId() {
		return CreateMoreHearts.MOD_ID;
	}

	@Override
	public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
		helper.forComponents(BuiltInRegistries.ITEM.getKey(ModItems.HEART_FORGE))
				.addStoryBoard("heart_forge", ForgeScenes::heartForge);
		helper.forComponents(BuiltInRegistries.ITEM.getKey(ModItems.SANGUINE_FORGE))
				.addStoryBoard("sanguine_forge", ForgeScenes::sanguineForge);
		helper.forComponents(BuiltInRegistries.ITEM.getKey(ModItems.STELLAR_FORGE))
				.addStoryBoard("stellar_forge", ForgeScenes::stellarForge);
	}
}
