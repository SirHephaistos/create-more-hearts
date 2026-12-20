package as.sirhephaistos.createmorehearts.machine;

import as.sirhephaistos.createmorehearts.recipe.HeartForgingRecipe;
import as.sirhephaistos.createmorehearts.registry.ModRecipes;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.FilteringStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ForgeBlockEntity extends KineticBlockEntity {
	private static final long TANK_CAPACITY = FluidConstants.BUCKET * 2;

	final SimpleContainer inputs = new SimpleContainer(4) {
		@Override
		public boolean canPlaceItem(int slot, ItemStack stack) {
			return isIngredient(stack);
		}
	};
	final SimpleContainer output = new SimpleContainer(1);

	final SingleVariantStorage<FluidVariant> tank = new SingleVariantStorage<>() {
		@Override
		protected FluidVariant getBlankVariant() {
			return FluidVariant.blank();
		}

		@Override
		protected long getCapacity(FluidVariant variant) {
			return TANK_CAPACITY;
		}

		@Override
		protected void onFinalCommit() {
			setChanged();
			sendData();
		}
	};

	/** Exposed to hoppers, funnels and chutes: insert into the input slots, extract only the result. */
	public final Storage<ItemVariant> itemStorage = new CombinedStorage<>(List.of(
			FilteringStorage.insertOnlyOf(InventoryStorage.of(inputs, null)),
			FilteringStorage.extractOnlyOf(InventoryStorage.of(output, null))));

	private float progress;
	/** Processing time of the running recipe, synced for the goggle tooltip. */
	private float total;
	@Nullable
	private ResourceLocation currentRecipe;
	private boolean working;

	public ForgeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		inputs.addListener(c -> setChanged());
		output.addListener(c -> setChanged());
	}

	public ForgeTier tier() {
		return getBlockState().getBlock() instanceof ForgeBlock f ? f.tier : ForgeTier.HEART;
	}

	@Nullable
	public Storage<FluidVariant> fluidStorage() {
		return tier() == ForgeTier.STELLAR ? tank : null;
	}

	public boolean isWorking() {
		return working;
	}

	private boolean canRun(HeartForgingRecipe recipe) {
		return recipe.minForge() <= tier().level;
	}

	private boolean isIngredient(ItemStack stack) {
		if (level == null) return true;
		for (HeartForgingRecipe r : level.getRecipeManager().getAllRecipesFor(ModRecipes.HEART_FORGING))
			if (canRun(r) && r.usesItem(stack)) return true;
		return false;
	}

	/** True when no burner is needed or one on a horizontal side is hot enough. */
	public boolean isHeated() {
		ForgeTier tier = tier();
		if (!tier.needsHeat() || level == null) return true;
		for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockState s = level.getBlockState(getBlockPos().relative(d));
			if (BlazeBurnerBlock.getHeatLevelOf(s).isAtLeast(tier.heat)) return true;
		}
		return false;
	}

	@Nullable
	private HeartForgingRecipe findRecipe(boolean checkResources) {
		if (level == null) return null;
		for (HeartForgingRecipe r : level.getRecipeManager().getAllRecipesFor(ModRecipes.HEART_FORGING)) {
			if (!canRun(r) || !r.matches(inputs, level)) continue;
			if (checkResources && (!hasFluidFor(r) || !outputFits(r))) continue;
			return r;
		}
		return null;
	}

	@Override
	public void tick() {
		super.tick();
		if (level == null) return;
		if (level.isClientSide) {
			spawnAmbientParticles();
			return;
		}

		HeartForgingRecipe recipe = findRecipe(true);
		if (recipe == null) recipe = findRecipe(false); // keep progress while waiting for fluid or output space
		ForgeTier tier = tier();
		float speed = Math.abs(getSpeed());
		ResourceLocation id = recipe == null ? null : recipe.getId();
		if (!java.util.Objects.equals(id, currentRecipe)) {
			progress = 0;
			currentRecipe = id;
			total = recipe == null ? 0 : recipe.processingTime();
			sendData();
		}
		boolean run = recipe != null && hasFluidFor(recipe) && outputFits(recipe) && speed >= tier.minRpm() && isHeated();
		if (!run) {
			setWorking(false);
			return;
		}
		setWorking(true);
		progress += speed / tier.minRpm() * tier.speedMultiplier;
		if (progress >= recipe.processingTime()) {
			finish(recipe);
			progress = 0;
			sendData();
		} else if (level.getGameTime() % 10 == 0) {
			sendData(); // keep the goggle percentage live on clients
		}
	}

	/** Client only: sparks and flames while working, colour by forge. */
	private void spawnAmbientParticles() {
		if (!working) return;
		BlockPos p = getBlockPos();
		double cx = p.getX() + 0.5, cy = p.getY() + 0.8, cz = p.getZ() + 0.5;
		ForgeTier tier = tier();
		if (level.random.nextInt(4) == 0)
			level.addParticle(tier == ForgeTier.HEART ? ParticleTypes.SMOKE : ParticleTypes.FLAME,
					cx + (level.random.nextDouble() - 0.5) * 0.5, cy, cz + (level.random.nextDouble() - 0.5) * 0.5, 0, 0.02, 0);
		if (level.random.nextInt(tier == ForgeTier.STELLAR ? 3 : 8) == 0)
			level.addParticle(tier == ForgeTier.STELLAR ? ParticleTypes.END_ROD : ParticleTypes.ELECTRIC_SPARK,
					cx + (level.random.nextDouble() - 0.5) * 0.6, cy + 0.1, cz + (level.random.nextDouble() - 0.5) * 0.6, 0, 0.03, 0);
	}

	/** Ponder scenes only: drive the animation without a real recipe. */
	public void setPonderWorking(boolean value) {
		working = value;
	}

	private void setWorking(boolean value) {
		if (working != value) {
			working = value;
			sendData();
		}
	}

	private boolean hasFluidFor(HeartForgingRecipe recipe) {
		if (!recipe.needsFluid()) return true;
		return !tank.isResourceBlank() && tank.getResource().isOf(recipe.fluid())
				&& tank.getAmount() >= recipe.fluidMb() * FluidConstants.BUCKET / 1000;
	}

	private boolean outputFits(HeartForgingRecipe recipe) {
		ItemStack current = output.getItem(0);
		ItemStack result = recipe.result();
		return current.isEmpty() || ItemStack.isSameItemSameTags(current, result)
				&& current.getCount() + result.getCount() <= current.getMaxStackSize();
	}

	private void finish(HeartForgingRecipe recipe) {
		for (HeartForgingRecipe.CountedIngredient c : recipe.countedIngredients()) {
			int left = c.count();
			for (int i = 0; i < inputs.getContainerSize() && left > 0; i++) {
				ItemStack stack = inputs.getItem(i);
				if (!c.ingredient().test(stack)) continue;
				int take = Math.min(left, stack.getCount());
				stack.shrink(take);
				left -= take;
			}
		}
		if (recipe.needsFluid()) {
			try (Transaction tx = Transaction.openOuter()) {
				tank.extract(tank.getResource(), recipe.fluidMb() * FluidConstants.BUCKET / 1000, tx);
				tx.commit();
			}
		}
		ItemStack current = output.getItem(0);
		if (current.isEmpty()) output.setItem(0, recipe.result().copy());
		else current.grow(recipe.result().getCount());

		if (level instanceof ServerLevel server) {
			BlockPos p = getBlockPos();
			server.playSound(null, p, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.6F, 1.4F);
			server.playSound(null, p, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0F, 1.0F);
			server.sendParticles(ParticleTypes.HEART, p.getX() + 0.5, p.getY() + 1.1, p.getZ() + 0.5, 4, 0.2, 0.1, 0.2, 0.0);
			server.sendParticles(ParticleTypes.LAVA, p.getX() + 0.5, p.getY() + 0.8, p.getZ() + 0.5, 6, 0.2, 0.1, 0.2, 0.0);
		}
		setChanged();
		sendData();
	}

	/** Right-click: insert the held item; empty hand takes the result, else the last inserted input. */
	public InteractionResult onUse(Player player, InteractionHand hand) {
		if (level == null) return InteractionResult.PASS;
		ItemStack held = player.getItemInHand(hand);
		if (level.isClientSide) return InteractionResult.SUCCESS;

		if (!held.isEmpty()) {
			if (!isIngredient(held)) return InteractionResult.PASS;
			ItemStack rest = inputs.addItem(held.copy());
			if (rest.getCount() == held.getCount()) return InteractionResult.PASS;
			held.setCount(rest.getCount());
			level.playSound(null, getBlockPos(), SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8F, 0.8F);
			sendData();
			return InteractionResult.SUCCESS;
		}
		if (!output.getItem(0).isEmpty()) {
			player.getInventory().placeItemBackInInventory(output.removeItemNoUpdate(0));
			sendData();
			return InteractionResult.SUCCESS;
		}
		for (int i = inputs.getContainerSize() - 1; i >= 0; i--) {
			ItemStack stack = inputs.removeItemNoUpdate(i);
			if (stack.isEmpty()) continue;
			player.getInventory().placeItemBackInInventory(stack);
			progress = 0;
			level.playSound(null, getBlockPos(), SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.8F, 0.8F);
			sendData();
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	@Override
	protected void write(CompoundTag tag, boolean clientPacket) {
		super.write(tag, clientPacket);
		tag.put("Inputs", inputs.createTag());
		tag.put("Output", output.createTag());
		CompoundTag t = new CompoundTag();
		t.put("Variant", tank.variant.toNbt());
		t.putLong("Amount", tank.amount);
		tag.put("Tank", t);
		tag.putFloat("Progress", progress);
		tag.putFloat("Total", total);
		if (currentRecipe != null) tag.putString("Recipe", currentRecipe.toString());
		tag.putBoolean("Working", working);
	}

	@Override
	protected void read(CompoundTag tag, boolean clientPacket) {
		super.read(tag, clientPacket);
		inputs.removeAllItems();
		inputs.fromTag(tag.getList("Inputs", 10));
		output.removeAllItems();
		output.fromTag(tag.getList("Output", 10));
		CompoundTag t = tag.getCompound("Tank");
		tank.variant = FluidVariant.fromNbt(t.getCompound("Variant"));
		tank.amount = t.getLong("Amount");
		progress = tag.getFloat("Progress");
		total = tag.getFloat("Total");
		currentRecipe = tag.contains("Recipe") ? ResourceLocation.tryParse(tag.getString("Recipe")) : null;
		working = tag.getBoolean("Working");
	}

	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		super.addToGoggleTooltip(tooltip, isPlayerSneaking);
		ForgeTier tier = tier();
		tooltip.add(Component.literal("    ").append(Component.translatable("goggles.createmorehearts." + tier.id)
				.withStyle(ChatFormatting.GRAY)));
		if (total > 0 && progress > 0) {
			int pct = (int) (100 * progress / total);
			tooltip.add(Component.literal("     ").append(Component.translatable("goggles.createmorehearts.progress", pct))
					.withStyle(ChatFormatting.AQUA));
		}
		if (Math.abs(getSpeed()) < tier.minRpm())
			tooltip.add(Component.literal("     ").append(Component.translatable("goggles.createmorehearts.needs_rpm",
					(int) tier.minRpm())).withStyle(ChatFormatting.GOLD));
		if (!isHeated())
			tooltip.add(Component.literal("     ").append(Component.translatable("goggles.createmorehearts.needs_heat",
					Component.translatable("goggles.createmorehearts.heat." + tier.heat.getSerializedName()))).withStyle(ChatFormatting.GOLD));
		if (tier == ForgeTier.STELLAR) {
			Component name = tank.isResourceBlank() ? Component.translatable("goggles.createmorehearts.tank_empty")
					: FluidVariantAttributes.getName(tank.getResource());
			tooltip.add(Component.literal("     ").append(name).append(": " + tank.amount * 1000 / FluidConstants.BUCKET + " mB")
					.withStyle(ChatFormatting.DARK_AQUA));
		}
		return true;
	}
}
