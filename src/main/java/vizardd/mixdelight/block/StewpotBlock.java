package vizardd.mixdelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import vizardd.mixdelight.item.StewBowlItem;
import vizardd.mixdelight.logic.SoupCalculator;

import java.util.ArrayList;
import java.util.List;

public class StewpotBlock extends Block {

    private final List<ItemStack> tempIngredients = new ArrayList<>();
    private final Item stewBowlItem;

    public StewpotBlock(Properties properties, Item stewBowlItem) {
        super(properties);
        this.stewBowlItem = stewBowlItem;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;

        ItemStack held = player.getItemInHand(hand);

        if (held.is(Items.BOWL)) {
            if (tempIngredients.isEmpty()) {
                player.displayClientMessage(Component.literal("Кастрюля пуста! Закинь еду."), true);
                return InteractionResult.FAIL;
            }

            SoupCalculator.SoupStats stats = SoupCalculator.calculate(tempIngredients, 1);
            ItemStack readyStew = StewBowlItem.createStew(stewBowlItem, stats.nutrition(), stats.saturationModifier(), tempIngredients);

            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            player.getInventory().placeItemBackInInventory(readyStew);
            tempIngredients.clear();

            player.displayClientMessage(Component.literal("Готово! Сварено блюдо с сытностью: " + stats.nutrition()), true);
            return InteractionResult.CONSUME;
        }

        if (held.isEdible() && tempIngredients.size() < 6) {
            ItemStack copy = held.copy();
            copy.setCount(1);
            tempIngredients.add(copy);

            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            player.displayClientMessage(Component.literal("Добавлено (" + tempIngredients.size() + "/6): " + copy.getHoverName().getString()), true);
            return InteractionResult.CONSUME;
        }

        return InteractionResult.PASS;
    }
}
