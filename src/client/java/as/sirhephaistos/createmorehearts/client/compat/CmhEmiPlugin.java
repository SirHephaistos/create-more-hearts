package as.sirhephaistos.createmorehearts.client.compat;

import as.sirhephaistos.createmorehearts.CreateMoreHearts;
import as.sirhephaistos.createmorehearts.recipe.HeartForgingRecipe;
import as.sirhephaistos.createmorehearts.registry.ModItems;
import as.sirhephaistos.createmorehearts.registry.ModRecipes;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Optional EMI support: one category for heart forging, with the three forges as workstations. Loaded only when EMI is. */
public class CmhEmiPlugin implements EmiPlugin {
	public static final EmiRecipeCategory FORGING = new EmiRecipeCategory(CreateMoreHearts.id("heart_forging"),
			EmiStack.of(ModItems.HEART_FORGE));

	@Override
	public void register(EmiRegistry registry) {
		registry.addCategory(FORGING);
		registry.addWorkstation(FORGING, EmiStack.of(ModItems.HEART_FORGE));
		registry.addWorkstation(FORGING, EmiStack.of(ModItems.SANGUINE_FORGE));
		registry.addWorkstation(FORGING, EmiStack.of(ModItems.STELLAR_FORGE));
		for (HeartForgingRecipe recipe : registry.getRecipeManager().getAllRecipesFor(ModRecipes.HEART_FORGING))
			registry.addRecipe(new ForgingRecipe(recipe));
	}

	private static final class ForgingRecipe extends BasicEmiRecipe {
		private final HeartForgingRecipe recipe;

		ForgingRecipe(HeartForgingRecipe recipe) {
			super(FORGING, recipe.getId(), 140, 46);
			this.recipe = recipe;
			for (HeartForgingRecipe.CountedIngredient c : recipe.countedIngredients())
				inputs.add(EmiIngredient.of(c.ingredient(), c.count()));
			if (recipe.needsFluid()) inputs.add(EmiStack.of(recipe.fluid(), recipe.fluidMb() * 81L));
			outputs.add(EmiStack.of(recipe.result()));
			catalysts.add(EmiStack.of(forge(recipe.minForge())));
		}

		private static ItemStack forge(int level) {
			return new ItemStack(level >= 3 ? ModItems.STELLAR_FORGE : level == 2 ? ModItems.SANGUINE_FORGE : ModItems.HEART_FORGE);
		}

		@Override
		public void addWidgets(WidgetHolder widgets) {
			int x = 0;
			for (EmiIngredient input : inputs) {
				widgets.addSlot(input, x, 0);
				x += 18;
			}
			widgets.addTexture(EmiTexture.EMPTY_ARROW, 92, 1);
			widgets.addSlot(outputs.get(0), 120, 0).recipeContext(this);
			widgets.addSlot(catalysts.get(0), 0, 24).catalyst(true);
			float seconds = recipe.processingTime() / 20F;
			widgets.addText(Component.translatable("emi.createmorehearts.forging_info", forge(recipe.minForge()).getHoverName(),
					seconds == (int) seconds ? String.valueOf((int) seconds) : String.valueOf(seconds)), 22, 29, 0xFF404040, false);
		}
	}
}
