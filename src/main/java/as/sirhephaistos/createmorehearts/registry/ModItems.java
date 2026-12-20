package as.sirhephaistos.createmorehearts.registry;

import as.sirhephaistos.createmorehearts.CreateMoreHearts;
import as.sirhephaistos.createmorehearts.heart.HeartTier;
import as.sirhephaistos.createmorehearts.item.BrokenHeartItem;
import as.sirhephaistos.createmorehearts.item.HeartItem;
import as.sirhephaistos.createmorehearts.machine.ForgeBlock;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

import java.util.EnumMap;
import java.util.Map;

public final class ModItems {
	public static final Map<HeartTier, HeartItem> HEARTS = new EnumMap<>(HeartTier.class);
	public static final BrokenHeartItem BROKEN_HEART = new BrokenHeartItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE));
	public static final BlockItem HEART_FORGE = new BlockItem(ModBlocks.HEART_FORGE, new Item.Properties());
	public static final BlockItem SANGUINE_FORGE = new BlockItem(ModBlocks.SANGUINE_FORGE, new Item.Properties().rarity(Rarity.UNCOMMON));
	public static final BlockItem STELLAR_FORGE = new BlockItem(ModBlocks.STELLAR_FORGE, new Item.Properties().rarity(Rarity.RARE).fireResistant());

	static {
		for (HeartTier tier : HeartTier.values()) {
			Item.Properties props = new Item.Properties().stacksTo(16).rarity(tier.rarity);
			if (tier.ordinal() >= HeartTier.NETHERITE.ordinal()) props.fireResistant();
			HEARTS.put(tier, new HeartItem(tier, props));
		}
	}

	private ModItems() {}

	public static HeartItem heart(HeartTier tier) {
		return HEARTS.get(tier);
	}

	public static void register() {
		for (HeartTier tier : HeartTier.values())
			Registry.register(BuiltInRegistries.ITEM, CreateMoreHearts.id(tier.id), HEARTS.get(tier));
		Registry.register(BuiltInRegistries.ITEM, CreateMoreHearts.id("broken_heart"), BROKEN_HEART);
		BlockItem[] forges = {HEART_FORGE, SANGUINE_FORGE, STELLAR_FORGE};
		for (BlockItem item : forges)
			Registry.register(BuiltInRegistries.ITEM, CreateMoreHearts.id(((ForgeBlock) item.getBlock()).tier.id), item);

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, CreateMoreHearts.id("main"), FabricItemGroup.builder()
				.title(Component.translatable("itemGroup.createmorehearts"))
				.icon(() -> new ItemStack(heart(HeartTier.GOLDEN)))
				.displayItems((params, out) -> {
					for (BlockItem item : forges) out.accept(item);
					for (HeartTier tier : HeartTier.values()) out.accept(HEARTS.get(tier));
					out.accept(BROKEN_HEART);
				})
				.build());
	}
}
