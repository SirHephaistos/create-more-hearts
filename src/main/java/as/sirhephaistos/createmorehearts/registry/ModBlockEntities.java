package as.sirhephaistos.createmorehearts.registry;

import as.sirhephaistos.createmorehearts.CreateMoreHearts;
import as.sirhephaistos.createmorehearts.machine.ForgeBlock;
import as.sirhephaistos.createmorehearts.machine.ForgeBlockEntity;
import com.simibubi.create.api.stress.BlockStressValues;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
	/** One block entity type shared by the three forges; the block decides the tier. */
	public static BlockEntityType<ForgeBlockEntity> FORGE;

	private ModBlockEntities() {}

	public static void register() {
		FORGE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, CreateMoreHearts.id("forge"),
				FabricBlockEntityTypeBuilder.create((pos, state) -> new ForgeBlockEntity(FORGE, pos, state), ModBlocks.FORGES).build());

		ItemStorage.SIDED.registerForBlockEntity((be, side) -> be.itemStorage, FORGE);
		FluidStorage.SIDED.registerForBlockEntity((be, side) -> be.fluidStorage(), FORGE);
		for (ForgeBlock forge : ModBlocks.FORGES)
			BlockStressValues.IMPACTS.register(forge, () -> forge.tier.config().stress);
	}
}
