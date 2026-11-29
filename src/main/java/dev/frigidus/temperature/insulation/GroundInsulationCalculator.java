package dev.frigidus.temperature.insulation;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.config.InsulationConfig;
import dev.frigidus.temperature.block.BlockRuleResolver;
import net.minecraft.block.BlockState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;

public final class GroundInsulationCalculator {

    private GroundInsulationCalculator() {
    }

    public static double calculate(ServerPlayerEntity player) {
        InsulationConfig config = ConfigManager.insulation();

        if (!config.enabled
                || !config.groundInsulation.enabled
                || !player.isOnGround()
                || player.hasVehicle()
                || player.getAbilities().flying) {
            return 0.0;
        }

        ServerWorld world = player.getServerWorld();
        BlockPos pos = player.getSteppingPos();

        if (world.isOutOfHeightLimit(pos)) {
            return 0.0;
        }

        WorldChunk chunk = world.getChunkManager().getWorldChunk(
                pos.getX() >> 4,
                pos.getZ() >> 4,
                false
        );

        if (chunk == null) {
            return 0.0;
        }

        BlockState state = chunk.getBlockState(pos);

        if (state.isAir()) {
            return 0.0;
        }

        Double insulation = BlockRuleResolver.resolve(
                state,
                config.groundInsulation.blocks
        );

        return insulation == null ? 0.0 : insulation;
    }
}