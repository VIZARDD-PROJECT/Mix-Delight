package vizardd.mixdelight;

import net.fabricmc.api.ModInitializer;
import vizardd.mixdelight.block.ModBlocks;

public class MixDelight implements ModInitializer {
    @Override
    public void onInitialize() {
        ModBlocks.registerModBlocks();
    }
}
