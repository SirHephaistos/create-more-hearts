package as.sirhephaistos.createmorehearts.registry;

import as.sirhephaistos.createmorehearts.CreateMoreHearts;
import as.sirhephaistos.createmorehearts.recipe.HeartForgingRecipe;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public final class ModRecipes {
	public static final RecipeType<HeartForgingRecipe> HEART_FORGING = new RecipeType<>() {
		@Override
		public String toString() {
			return "createmorehearts:heart_forging";
		}
	};
	public static final RecipeSerializer<HeartForgingRecipe> HEART_FORGING_SERIALIZER = new HeartForgingRecipe.Serializer();

	private ModRecipes() {}

	public static void register() {
		Registry.register(BuiltInRegistries.RECIPE_TYPE, CreateMoreHearts.id("heart_forging"), HEART_FORGING);
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, CreateMoreHearts.id("heart_forging"), HEART_FORGING_SERIALIZER);
	}
}
