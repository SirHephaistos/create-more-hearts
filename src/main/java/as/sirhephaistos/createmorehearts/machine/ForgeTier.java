package as.sirhephaistos.createmorehearts.machine;

import as.sirhephaistos.createmorehearts.config.HeartsConfig;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

/** The three forges. A forge runs recipes whose min_forge is at most its level; higher forges run them faster. */
public enum ForgeTier {
	HEART("heart_forge", 1, HeatLevel.NONE, 1.0F),
	SANGUINE("sanguine_forge", 2, HeatLevel.KINDLED, 1.5F),
	STELLAR("stellar_forge", 3, HeatLevel.SEETHING, 2.0F);

	public final String id;
	public final int level;
	/** Heat a Blaze Burner on any horizontal side must provide; NONE = no burner needed. */
	public final HeatLevel heat;
	public final float speedMultiplier;

	ForgeTier(String id, int level, HeatLevel heat, float speedMultiplier) {
		this.id = id;
		this.level = level;
		this.heat = heat;
		this.speedMultiplier = speedMultiplier;
	}

	public HeartsConfig.Forge config() {
		HeartsConfig.Data d = HeartsConfig.get();
		return switch (this) {
			case HEART -> d.heartForge;
			case SANGUINE -> d.sanguineForge;
			case STELLAR -> d.stellarForge;
		};
	}

	public float minRpm() {
		return Math.max(1F, config().minRpm);
	}

	public boolean needsHeat() {
		return heat != HeatLevel.NONE;
	}
}
