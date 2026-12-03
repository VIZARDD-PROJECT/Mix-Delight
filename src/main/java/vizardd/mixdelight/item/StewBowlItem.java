package vizardd.mixdelight.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class StewBowlItem extends Item {

    public StewBowlItem(Properties properties) {
        super(properties.stacksTo(1).food(new FoodProperties.Builder().nutrition(1).saturationMod(0.1f).build()));
    }

    public static ItemStack createStew(Item item, int nutrition, float saturationMod, List<ItemStack> ingredients) {
        ItemStack stack = new ItemStack(item);
        CompoundTag tag = stack.getOrCreateTag();

        tag.putInt("Nutrition", nutrition);
        tag.putFloat("SaturationMod", saturationMod);

        ListTag ingList = new ListTag();
        for (ItemStack ing : ingredients) {
            if (!ing.isEmpty()) {
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(ing.getItem());
                ingList.add(StringTag.valueOf(id.toString()));
            }
        }
        tag.put("Ingredients", ingList);
        return stack;
    }

    @Override
    public Component getName(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains("Ingredients", Tag.TAG_LIST)) {
            ListTag list = tag.getList("Ingredients", Tag.TAG_STRING);
            if (!list.isEmpty()) {
                List<String> names = new ArrayList<>();
                for (int i = 0; i < list.size(); i++) {
                    Item ingItem = BuiltInRegistries.ITEM.get(new ResourceLocation(list.getString(i)));
                    names.add(ingItem.getDescription().getString());
                }
                return Component.literal(String.join(", ", names));
            }
        }
        return super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag tag = stack.getTag();
        if (tag != null) {
            int nutrition = tag.getInt("Nutrition");
            tooltip.add(Component.literal("Сытность: " + nutrition).withStyle(ChatFormatting.GOLD));

            if (tag.contains("Ingredients", Tag.TAG_LIST)) {
                ListTag list = tag.getList("Ingredients", Tag.TAG_STRING);
                MutableComponent composition = Component.literal("Состав: ").withStyle(ChatFormatting.GRAY);
                for (int i = 0; i < list.size(); i++) {
                    Item ingItem = BuiltInRegistries.ITEM.get(new ResourceLocation(list.getString(i)));
                    composition.append(ingItem.getDescription());
                    if (i < list.size() - 1) composition.append(", ");
                }
                tooltip.add(composition);
            }
        }
    }
}
