package dev.frigidus.temperature.block;

import dev.frigidus.config.BlockConfig;
import dev.frigidus.config.ConfigManager;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.property.Properties;

public final class HeldItemHeatCalculator {

    private HeldItemHeatCalculator() {
    }

    public static double calculate(ServerPlayerEntity player) {
        BlockConfig.HeatingConfig heating =
                ConfigManager.blocks().heating;

        if (!heating.enabled || !heating.heldItemHeating.enabled) {
            return 0.0;
        }

        return calculateItem(player.getMainHandStack())
                + calculateItem(player.getOffHandStack());
    }

    public static double calculateItem(ItemStack stack) {
        BlockConfig.HeatingConfig heating =
                ConfigManager.blocks().heating;

        BlockConfig.HeldItemHeatingConfig config =
                heating.heldItemHeating;

        if (stack.isEmpty()
                || !heating.enabled
                || !config.enabled) {
            return 0.0;
        }

        String itemId = Registries.ITEM
                .getId(stack.getItem())
                .toString();

        Double override = config.items.get(itemId);

        if (override != null) {
            return override;
        }

        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return 0.0;
        }

        BlockState state = blockItem.getBlock().getDefaultState();

        if (state.contains(Properties.LIT)) {
            state = state.with(Properties.LIT, true);
        }

        if (config.placedBlockMultiplier == 0.0) {
            return 0.0;
        }

        return BlockHeatCalculator.calculate(state, 1.0)
                * config.placedBlockMultiplier;
    }
}