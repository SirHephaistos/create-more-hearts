package as.sirhephaistos.createmorehearts.heart;

import net.minecraft.world.item.Rarity;

/** The ten heart tiers, in unlock order. Tier numbers are 1-based. */
public enum HeartTier {
	COPPER("copper_heart", 0xE07B4F, Rarity.COMMON),
	IRON("iron_heart", 0xD8D8D8, Rarity.COMMON),
	GOLDEN("golden_heart", 0xFAD64A, Rarity.COMMON),
	BRASS("brass_heart", 0xE8B86C, Rarity.UNCOMMON),
	EMERALD("emerald_heart", 0x41F384, Rarity.UNCOMMON),
	DIAMOND("diamond_heart", 0x5DECF5, Rarity.UNCOMMON),
	BLAZE("blaze_heart", 0xFF9A1F, Rarity.RARE),
	NETHERITE("netherite_heart", 0x5A4A4E, Rarity.RARE),
	ECHO("echo_heart", 0x0F8F9A, Rarity.EPIC),
	STELLAR("stellar_heart", 0xC9A6FF, Rarity.EPIC);

	public static final int COUNT = values().length;

	public final String id;
	public final int color;
	public final Rarity rarity;

	HeartTier(String id, int color, Rarity rarity) {
		this.id = id;
		this.color = color;
		this.rarity = rarity;
	}

	/** 1-based tier number. */
	public int number() {
		return ordinal() + 1;
	}

	public static HeartTier byNumber(int n) {
		return values()[Math.max(1, Math.min(COUNT, n)) - 1];
	}
}
