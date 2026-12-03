package vizardd.mixdelight.logic;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.*;

public class SoupCalculator {

    private static final TagKey<Item> TAG_MEAT = TagKey.create(Registries.ITEM, new ResourceLocation("c", "foods/raw_meat"));
    private static final TagKey<Item> TAG_COOKED_MEAT = TagKey.create(Registries.ITEM, new ResourceLocation("c", "foods/cooked_meat"));
    private static final TagKey<Item> TAG_VEGETABLES = TagKey.create(Registries.ITEM, new ResourceLocation("c", "foods/vegetables"));
    private static final TagKey<Item> TAG_FRUITS = TagKey.create(Registries.ITEM, new ResourceLocation("c", "foods/fruits"));
    private static final TagKey<Item> TAG_BREADS = TagKey.create(Registries.ITEM, new ResourceLocation("c", "foods/breads"));
    private static final TagKey<Item> TAG_FISH = TagKey.create(Registries.ITEM, new ResourceLocation("c", "foods/raw_fish"));
    private static final TagKey<Item> TAG_COOKED_FISH = TagKey.create(Registries.ITEM, new ResourceLocation("c", "foods/cooked_fish"));

    public record SoupStats(int nutrition, float saturationModifier) {}

    public static SoupStats calculate(List<ItemStack> ingredients, int portions) {
        if (ingredients.isEmpty() || portions <= 0) {
            return new SoupStats(0, 0.0f);
        }

        Map<Item, Integer> itemCounts = new HashMap<>();
        Set<String> uniqueCategories = new HashSet<>();

        double totalNutrition = 0.0;
        double totalSaturation = 0.0;

        for (ItemStack stack : ingredients) {
            if (stack.isEmpty() || !stack.isEdible()) continue;

            FoodProperties food = stack.getItem().getFoodProperties();
            if (food == null) continue;

            Item item = stack.getItem();
            int count = itemCounts.getOrDefault(item, 0);
            itemCounts.put(item, count + 1);

            double duplicatePenalty = Math.pow(0.5, count);

            int nutrition = food.getNutrition();
            float saturation = nutrition * food.getSaturationModifier() * 2.0f;

            totalNutrition += nutrition * duplicatePenalty;
            totalSaturation += saturation * duplicatePenalty;

            uniqueCategories.add(detectCategory(stack));
        }

        double synergyMultiplier = 1.0 + 0.15 * Math.max(0, uniqueCategories.size() - 1);

        int finalNutrition = (int) Math.round((totalNutrition * synergyMultiplier) / portions);
        float finalSaturation = (float) ((totalSaturation * synergyMultiplier) / portions);

        finalNutrition = Mth.clamp(finalNutrition, 1, 18);
        float saturationMod = finalNutrition > 0 ? Mth.clamp(finalSaturation / (finalNutrition * 2.0f), 0.1f, 1.2f) : 0.1f;

        return new SoupStats(finalNutrition, saturationMod);
    }

    private static String detectCategory(ItemStack stack) {
        if (stack.is(TAG_MEAT) || stack.is(TAG_COOKED_MEAT)) return "MEAT";
        if (stack.is(TAG_VEGETABLES)) return "VEG";
        if (stack.is(TAG_FRUITS)) return "FRUIT";
        if (stack.is(TAG_BREADS)) return "GRAIN";
        if (stack.is(TAG_FISH) || stack.is(TAG_COOKED_FISH)) return "FISH";
        return "OTHER";
    }
}
