package as.sirhephaistos.createmorehearts.registry;

import as.sirhephaistos.createmorehearts.CreateMoreHearts;
import as.sirhephaistos.createmorehearts.machine.ForgeBlock;
import as.sirhephaistos.createmorehearts.machine.ForgeTier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {
	public static final ForgeBlock HEART_FORGE = new ForgeBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(2.5F, 6.0F)
			.sound(SoundType.WOOD).noOcclusion(), ForgeTier.HEART);
	public static final ForgeBlock SANGUINE_FORGE = new ForgeBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.TERRACOTTA_YELLOW).requiresCorrectToolForDrops().strength(3.0F, 6.0F)
			.sound(SoundType.METAL).noOcclusion().lightLevel(s -> 5), ForgeTier.SANGUINE);
	public static final ForgeBlock STELLAR_FORGE = new ForgeBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(5.0F, 1200.0F)
			.sound(SoundType.NETHERITE_BLOCK).noOcclusion().lightLevel(s -> 9), ForgeTier.STELLAR);

	public static final ForgeBlock[] FORGES = {HEART_FORGE, SANGUINE_FORGE, STELLAR_FORGE};

	private ModBlocks() {}

	public static void register() {
		for (ForgeBlock forge : FORGES)
			Registry.register(BuiltInRegistries.BLOCK, CreateMoreHearts.id(forge.tier.id), forge);
	}
}
