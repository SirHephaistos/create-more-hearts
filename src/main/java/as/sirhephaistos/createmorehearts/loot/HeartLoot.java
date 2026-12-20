package as.sirhephaistos.createmorehearts.loot;

import as.sirhephaistos.createmorehearts.config.HeartsConfig;
import as.sirhephaistos.createmorehearts.heart.HeartTier;
import as.sirhephaistos.createmorehearts.registry.ModItems;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.Map;
import java.util.Set;

/** Adds one extra pool with a configurable chance of a heart to some vanilla structure chests. */
public final class HeartLoot {
	private static final Set<String> COPPER = Set.of("chests/simple_dungeon", "chests/abandoned_mineshaft");
	private static final Set<String> NETHER = Set.of("chests/nether_bridge", "chests/bastion_treasure", "chests/bastion_other",
			"chests/bastion_bridge", "chests/bastion_hoglin_stable");
	private static final Set<String> ANCIENT = Set.of("chests/ancient_city");
	private static final Set<String> END = Set.of("chests/end_city_treasure");

	private HeartLoot() {}

	public static void register() {
		LootTableEvents.MODIFY.register((resourceManager, lootManager, id, builder, source) -> {
			if (!source.isBuiltin() || !"minecraft".equals(id.getNamespace())) return;
			String path = id.getPath();
			HeartsConfig.Loot cfg = HeartsConfig.get().loot;
			LootPool.Builder pool = null;
			if (COPPER.contains(path)) pool = pool(cfg.copperHeart, HeartTier.COPPER);
			else if (NETHER.contains(path)) pool = pool(cfg.ironOrGoldenHeart, HeartTier.IRON, HeartTier.GOLDEN);
			else if (ANCIENT.contains(path)) pool = pool(cfg.brassHeart, HeartTier.BRASS);
			else if (END.contains(path)) pool = pool(cfg.emeraldHeart, HeartTier.EMERALD);
			if (pool != null) builder.withPool(pool);
		});
	}

	private static LootPool.Builder pool(float chance, HeartTier... tiers) {
		if (chance <= 0) return null;
		LootPool.Builder pool = LootPool.lootPool().setRolls(ConstantValue.exactly(1))
				.when(LootItemRandomChanceCondition.randomChance(Math.min(1F, chance)));
		for (HeartTier tier : tiers) pool.add(LootItem.lootTableItem(ModItems.heart(tier)));
		return pool;
	}
}
