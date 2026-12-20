package as.sirhephaistos.createmorehearts.client.ponder;

import as.sirhephaistos.createmorehearts.heart.HeartTier;
import as.sirhephaistos.createmorehearts.machine.ForgeBlockEntity;
import as.sirhephaistos.createmorehearts.registry.ModItems;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/**
 * Structures (5x3x5): base plate, creative motor at (2,1,2), forge at (2,2,2), Blaze Burner at (1,2,2) for the
 * sanguine and stellar forges. Lang keys createmorehearts.ponder.&lt;scene&gt;.header / text_N follow showText order.
 */
public final class ForgeScenes {
	private ForgeScenes() {}

	private record Ctx(CreateSceneBuilder scene, SceneBuildingUtil util, BlockPos machine, Selection machineSel, Vec3 top) {}

	private static Ctx intro(SceneBuilder builder, SceneBuildingUtil util, String id, String title, String text, int rpm,
			String powerText) {
		CreateSceneBuilder scene = new CreateSceneBuilder(builder);
		scene.title(id, title);
		scene.configureBasePlate(0, 0, 5);
		scene.showBasePlate();

		BlockPos machine = util.grid().at(2, 2, 2);
		BlockPos motor = util.grid().at(2, 1, 2);
		Selection machineSel = util.select().position(machine);
		Selection motorSel = util.select().position(motor);
		Vec3 top = util.vector().topOf(machine);

		scene.idle(10);
		scene.world().setKineticSpeed(machineSel, 0);
		scene.world().setKineticSpeed(motorSel, 0);
		scene.world().showSection(machineSel, Direction.DOWN);
		scene.idle(15);
		scene.overlay().showText(70).attachKeyFrame().text(text).pointAt(top).placeNearTarget();
		scene.idle(80);

		scene.world().showSection(motorSel, Direction.DOWN);
		scene.idle(10);
		scene.world().setKineticSpeed(motorSel, rpm);
		scene.world().setKineticSpeed(machineSel, rpm);
		scene.effects().rotationSpeedIndicator(motor);
		scene.idle(10);
		scene.overlay().showText(70).attachKeyFrame().colored(PonderPalette.GREEN).text(powerText)
				.pointAt(util.vector().blockSurface(machine, Direction.DOWN)).placeNearTarget();
		scene.idle(80);
		return new Ctx(scene, util, machine, machineSel, top);
	}

	private static void burner(Ctx c, String text) {
		BlockPos burner = c.util().grid().at(1, 2, 2);
		c.scene().world().showSection(c.util().select().position(burner), Direction.EAST);
		c.scene().idle(15);
		c.scene().overlay().showText(70).attachKeyFrame().colored(PonderPalette.RED).text(text)
				.pointAt(c.util().vector().topOf(burner)).placeNearTarget();
		c.scene().idle(80);
	}

	private static void inputs(Ctx c, String text, ItemStack... stacks) {
		c.scene().overlay().showText(80).attachKeyFrame().text(text).pointAt(c.top()).placeNearTarget();
		for (ItemStack stack : stacks) {
			c.scene().overlay().showControls(c.top(), Pointing.DOWN, 25).rightClick().withItem(stack);
			c.scene().idle(30);
		}
		c.scene().idle(10);
	}

	private static void work(Ctx c, String text, ItemStack result, String outputText) {
		CreateSceneBuilder scene = c.scene();
		scene.world().modifyBlockEntity(c.machine(), ForgeBlockEntity.class, be -> be.setPonderWorking(true));
		scene.overlay().showText(70).attachKeyFrame().text(text).pointAt(c.top()).placeNearTarget();
		scene.idle(90);
		scene.world().modifyBlockEntity(c.machine(), ForgeBlockEntity.class, be -> be.setPonderWorking(false));
		scene.effects().indicateSuccess(c.machine());
		scene.idle(15);
		scene.overlay().showControls(c.top(), Pointing.DOWN, 40).rightClick().withItem(result);
		scene.overlay().showText(80).attachKeyFrame().text(outputText).pointAt(c.top()).placeNearTarget();
		scene.idle(90);
		scene.markAsFinished();
	}

	private static final String OUTPUT = "Use it with an empty hand to take the heart. With nothing finished, an empty hand takes the last input back";

	public static void heartForge(SceneBuilder builder, SceneBuildingUtil util) {
		Ctx c = intro(builder, util, "heart_forge", "Forging Hearts with the Heart Forge",
				"The Heart Forge presses common materials into the first three hearts: Copper, Iron and Golden", 32,
				"Power it with a shaft from below at 32 RPM or more. Faster shafts work faster");
		inputs(c, "Insert ingredients by hand, funnel, hopper or belt. A Copper Heart takes 4 Copper Ingots, an Apple and 2 Redstone",
				new ItemStack(Items.COPPER_INGOT, 4), new ItemStack(Items.APPLE), new ItemStack(Items.REDSTONE, 2));
		work(c, "The press hammers while it works", new ItemStack(ModItems.heart(HeartTier.COPPER)), OUTPUT);
	}

	public static void sanguineForge(SceneBuilder builder, SceneBuildingUtil util) {
		Ctx c = intro(builder, util, "sanguine_forge", "Forging Hearts with the Sanguine Forge",
				"The Sanguine Forge forges hearts up to the Blaze Heart, and makes the first three 1.5x faster", 64,
				"Power it with a shaft from below at 64 RPM or more");
		burner(c, "It needs a lit Blaze Burner on any side, at least Kindled");
		inputs(c, "A Brass Heart takes a Golden Heart, 4 Brass Sheets and a Precision Mechanism",
				new ItemStack(ModItems.heart(HeartTier.GOLDEN)), AllItems.BRASS_SHEET.asStack(4), AllItems.PRECISION_MECHANISM.asStack());
		work(c, "The mold turns with the shaft and the heart pulses while it works", new ItemStack(ModItems.heart(HeartTier.BRASS)), OUTPUT);
	}

	public static void stellarForge(SceneBuilder builder, SceneBuildingUtil util) {
		Ctx c = intro(builder, util, "stellar_forge", "Forging Hearts with the Stellar Forge",
				"The Stellar Forge forges every heart up to the Stellar Heart, and runs lower recipes twice as fast", 128,
				"Power it with a shaft from below at 128 RPM or more");
		burner(c, "It needs a Seething Blaze Burner on any side: feed it a Blaze Cake");
		Vec3 side = c.util().vector().blockSurface(c.machine(), Direction.SOUTH);
		c.scene().overlay().showText(90).attachKeyFrame().colored(PonderPalette.BLUE)
				.text("Netherite, Echo and Stellar Hearts also need 500 mB of Liquid Experience, piped in from any side. Without Create Enchantment Industry, 8 Experience Nuggets are used instead")
				.pointAt(side).placeNearTarget();
		c.scene().overlay().showControls(side, Pointing.RIGHT, 60).withItem(new ItemStack(Items.EXPERIENCE_BOTTLE));
		c.scene().idle(100);
		inputs(c, "A Stellar Heart takes an Echo Heart, a Nether Star and Dragon's Breath",
				new ItemStack(ModItems.heart(HeartTier.ECHO)), new ItemStack(Items.NETHER_STAR), new ItemStack(Items.DRAGON_BREATH));
		work(c, "The rings counter-rotate and the heart floats while it works", new ItemStack(ModItems.heart(HeartTier.STELLAR)), OUTPUT);
	}
}
