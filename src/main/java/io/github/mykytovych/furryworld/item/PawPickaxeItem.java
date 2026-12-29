package io.github.mykytovych.furryworld.item;

import io.github.mykytovych.furryworld.ServerConfig;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** A paw-shaped pickaxe that digs faster than its tier. */
public class PawPickaxeItem extends Item {
    public PawPickaxeItem(Properties properties) {
        super(properties);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        float speed = super.getDestroySpeed(stack, state);
        // 1.0 means the block is not meant for a pickaxe, so there is nothing to boost.
        return speed > 1.0F ? speed * ServerConfig.PAW_PICKAXE_SPEED_MULTIPLIER.get().floatValue() : speed;
    }
}
