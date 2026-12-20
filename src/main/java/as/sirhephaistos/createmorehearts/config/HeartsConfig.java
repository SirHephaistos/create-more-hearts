package as.sirhephaistos.createmorehearts.config;

import as.sirhephaistos.createmorehearts.CreateMoreHearts;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Plain JSON config in config/createmorehearts.json. Missing keys fall back to defaults; the file is rewritten on load. */
public final class HeartsConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("createmorehearts.json");

	private static Data data = new Data();

	public static final class Data {
		/** Hearts of one tier that must be eaten before the next tier unlocks. */
		public int heartsPerTier = 10;
		/** Max health gained per heart eaten (2 = one full heart). */
		public double hpPerHeart = 2.0;
		/** Cap on bonus hearts across all tiers. */
		public int maxTotal = 100;
		/** Draw extra health as coloured layers on one row instead of vanilla's extra rows. Client side. */
		public boolean customHeartBar = true;
		public Loot loot = new Loot();
		public Forge heartForge = new Forge(32, 4);
		public Forge sanguineForge = new Forge(64, 8);
		public Forge stellarForge = new Forge(128, 16);
	}

	public static final class Loot {
		/** Dungeons and mineshafts: copper heart. */
		public float copperHeart = 0.15F;
		/** Nether fortresses and bastions: iron or golden heart. */
		public float ironOrGoldenHeart = 0.10F;
		/** Ancient cities: brass heart. */
		public float brassHeart = 0.08F;
		/** End cities: emerald heart. */
		public float emeraldHeart = 0.05F;
	}

	public static final class Forge {
		/** Minimum shaft speed; recipe durations are given at this speed, faster shafts finish sooner. */
		public float minRpm;
		/** Stress impact per RPM (Create's Mechanical Press is 8). Read at startup. */
		public double stress;

		public Forge(float minRpm, double stress) {
			this.minRpm = minRpm;
			this.stress = stress;
		}
	}

	private HeartsConfig() {}

	public static Data get() {
		return data;
	}

	public static void load() {
		try {
			if (Files.exists(FILE)) {
				try (Reader r = Files.newBufferedReader(FILE)) {
					Data read = GSON.fromJson(r, Data.class);
					if (read != null) data = read;
				}
			}
			Data d = new Data();
			if (data.loot == null) data.loot = d.loot;
			if (data.heartForge == null) data.heartForge = d.heartForge;
			if (data.sanguineForge == null) data.sanguineForge = d.sanguineForge;
			if (data.stellarForge == null) data.stellarForge = d.stellarForge;
			data.heartsPerTier = Math.max(1, data.heartsPerTier);
			data.maxTotal = Math.max(0, data.maxTotal);
			Files.createDirectories(FILE.getParent());
			try (Writer w = Files.newBufferedWriter(FILE)) {
				GSON.toJson(data, w);
			}
		} catch (IOException | RuntimeException e) {
			CreateMoreHearts.LOGGER.error("Could not read config/createmorehearts.json, using defaults", e);
			data = new Data();
		}
	}
}
