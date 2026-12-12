package vizardd.mixdelight.block;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class ModBlocks {
    public static final Block STEWPOT = registerBlock("stewpot",
            new StewpotBlock(FabricBlockSettings.copyOf(Blocks.FURNACE).requiresCorrectToolForDrops()));

    private static Block registerBlock(String name, Block block) {
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("mixdelight", name),
                new BlockItem(block, new FabricItemSettings()));
        return Registry.register(BuiltInRegistries.BLOCK, new ResourceLocation("mixdelight", name), block);
    }

    public static void registerModBlocks() {
    }
}
