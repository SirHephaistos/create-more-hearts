package as.sirhephaistos.createmorehearts.client;

import as.sirhephaistos.createmorehearts.CreateMoreHearts;
import as.sirhephaistos.createmorehearts.machine.ForgeBlockEntity;
import as.sirhephaistos.createmorehearts.machine.ForgeTier;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Moving parts of the forges. Partials are modelled in place inside the block; transforms happen around fixed pivots.
 * Heart Forge: press slides 0 to -3 px. Sanguine: mold turns with the shaft, heart pulses 1.0-1.1 around (8,10,8).
 * Stellar: rings counter-rotate, heart bobs +-0.5 px and spins around (8,11,8).
 */
public class ForgeRenderer extends KineticBlockEntityRenderer<ForgeBlockEntity> {
	private static final float PX = 1F / 16F;
	private static PartialModel PRESS, MOLD, SANGUINE_HEART, RING_OUTER, RING_INNER, STELLAR_HEART;

	public static void initPartials() {
		PRESS = PartialModel.of(CreateMoreHearts.id("block/heart_forge/press"));
		MOLD = PartialModel.of(CreateMoreHearts.id("block/sanguine_forge/mold"));
		SANGUINE_HEART = PartialModel.of(CreateMoreHearts.id("block/sanguine_forge/heart"));
		RING_OUTER = PartialModel.of(CreateMoreHearts.id("block/stellar_forge/ring_outer"));
		RING_INNER = PartialModel.of(CreateMoreHearts.id("block/stellar_forge/ring_inner"));
		STELLAR_HEART = PartialModel.of(CreateMoreHearts.id("block/stellar_forge/heart"));
	}

	public ForgeRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public boolean shouldRenderOffScreen(ForgeBlockEntity be) {
		return true;
	}

	@Override
	protected void renderSafe(ForgeBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
		BlockState state = be.getBlockState();
		VertexConsumer cutout = buffer.getBuffer(RenderType.cutout());
		float time = AnimationTickHolder.getRenderTime(be.getLevel());
		boolean working = be.isWorking();
		float angle = getAngleForBe(be, be.getBlockPos(), Direction.Axis.Y);

		standardKineticRotationTransform(CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, Direction.DOWN), be, light)
				.renderInto(ms, buffer.getBuffer(RenderType.solid()));

		ForgeTier tier = be.tier();
		if (tier == ForgeTier.HEART) {
			// One stroke per second while working: down 3 px and back up.
			float stroke = working ? 0.5F - 0.5F * Mth.cos(time * Mth.TWO_PI / 20F) : 0F;
			CachedBuffers.partial(PRESS, state).translate(0, -3F * PX * stroke, 0).light(light).renderInto(ms, cutout);
		} else if (tier == ForgeTier.SANGUINE) {
			CachedBuffers.partial(MOLD, state).rotateCentered(angle, Direction.UP).light(light).renderInto(ms, cutout);
			float pulse = working ? 1.05F + 0.05F * Mth.sin(time * Mth.TWO_PI / 20F) : 1.0F;
			scaleAround(CachedBuffers.partial(SANGUINE_HEART, state), 10F * PX, pulse)
					.light(working ? LightTexture.FULL_BRIGHT : light).renderInto(ms, cutout);
		} else {
			CachedBuffers.partial(RING_OUTER, state).rotateCentered(angle, Direction.UP).light(light).renderInto(ms, cutout);
			CachedBuffers.partial(RING_INNER, state).rotateCentered(-angle, Direction.UP).light(light).renderInto(ms, cutout);
			float bob = working ? Mth.sin(time * Mth.TWO_PI / 40F) * 0.5F * PX : 0F;
			float spin = (time * (working ? 4.5F : 0.75F)) % 360F * Mth.DEG_TO_RAD;
			CachedBuffers.partial(STELLAR_HEART, state)
					.translate(0, bob, 0)
					.rotateCentered(spin, Direction.UP)
					.light(LightTexture.FULL_BRIGHT)
					.renderInto(ms, cutout);
		}
	}

	private static SuperByteBuffer scaleAround(SuperByteBuffer buf, float pivotY, float scale) {
		return buf.translate(0.5F, pivotY, 0.5F).scale(scale).translate(-0.5F, -pivotY, -0.5F);
	}
}
