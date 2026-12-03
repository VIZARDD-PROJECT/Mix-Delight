package vizardd.mixdelight;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import vizardd.mixdelight.block.StewpotBlock;
import vizardd.mixdelight.item.StewBowlItem;

public class MixDelight implements ModInitializer {
    public static final String MOD_ID = "mixdelight";

    // 1. Регистрируем миску с блюдом
    public static final Item STEW_BOWL = Registry.register(
            BuiltInRegistries.ITEM,
            new ResourceLocation(MOD_ID, "stew_bowl"),
            new StewBowlItem(new Item.Properties())
    );

    // 2. Регистрируем блок кастрюли
    public static final Block STEWPOT = Registry.register(
            BuiltInRegistries.BLOCK,
            new ResourceLocation(MOD_ID, "stewpot"),
            new StewpotBlock(BlockBehaviour.Properties.copy(Blocks.CAULDRON), STEW_BOWL)
    );

    // 3. Регистрируем предмет кастрюли (чтобы ставить её из инвентаря)
    public static final Item STEWPOT_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            new ResourceLocation(MOD_ID, "stewpot"),
            new BlockItem(STEWPOT, new Item.Properties())
    );

    @Override
    public void onInitialize() {
        // Добавляем кастрюлю и миску в ванильную вкладку креатива "Еда и напитки"
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(entries -> {
            entries.accept(STEWPOT_ITEM);
            entries.accept(STEW_BOWL);
        });
    }
}
