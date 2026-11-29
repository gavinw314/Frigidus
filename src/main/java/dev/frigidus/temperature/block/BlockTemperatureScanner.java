
package dev.frigidus.temperature.block;

import dev.frigidus.config.BlockConfig;
import dev.frigidus.config.ConfigManager;
import net.minecraft.block.BlockState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.chunk.WorldChunk;

import java.util.HashMap;
import java.util.Map;

public final class BlockTemperatureScanner {

    private BlockTemperatureScanner() {
    }

    public record Result(
            double heating,
            double nearbyCooling,
            double contactCooling
    ) {
    }

    public static Result scan(
            ServerPlayerEntity player
    ) {
        BlockConfig config = ConfigManager.blocks();

        if (!config.heating.enabled
                && !config.cooling.enabled) {
            return new Result(0.0, 0.0, 0.0);
        }

        ServerWorld world = player.getServerWorld();

        int radius = ConfigManager.general().blockSearchRadius;

        BlockPos origin = player.getBlockPos();
        BlockPos.Mutable pos = new BlockPos.Mutable();

        Map<Long, WorldChunk> chunks = new HashMap<>();

        double heating = Math.min(
                config.heating.maximumCombinedHeat,
                HeldItemHeatCalculator.calculate(player)
        );

        double nearbyCooling = 0.0;

        for (BlockSearchOffsets.Offset offset :
                BlockSearchOffsets.get(radius)) {

            boolean scanHeating = config.heating.enabled
                    && heating < config.heating.maximumCombinedHeat;

            boolean scanCooling = config.cooling.enabled
                    && nearbyCooling < config.cooling.maximumNearbyCooling;

            if (!scanHeating && !scanCooling) {
                break;
            }

            pos.set(
                    origin.getX() + offset.x(),
                    origin.getY() + offset.y(),
                    origin.getZ() + offset.z()
            );

            BlockState state = getLoadedBlockState(
                    world,
                    pos,
                    chunks
            );

            if (state == null || state.isAir()) {
                continue;
            }

            if (scanHeating) {
                double contribution = BlockHeatCalculator.calculate(
                        state,
                        offset.falloff()
                );

                if (contribution > 0.0
                        && (!config.heating.requireLineOfSight
                        || hasLineOfSight(player, pos, chunks))) {

                    heating = Math.min(
                            config.heating.maximumCombinedHeat,
                            heating + contribution
                    );
                }
            }

            if (scanCooling) {
                double contribution =
                        BlockColdCalculator.calculateNearby(
                                state,
                                offset.falloff()
                        );

                nearbyCooling = Math.min(
                        config.cooling.maximumNearbyCooling,
                        nearbyCooling + contribution
                );
            }
        }

        double contactCooling = calculateContactCooling(
                player,
                chunks
        );

        return new Result(
                heating,
                nearbyCooling,
                contactCooling
        );
    }

    private static double calculateContactCooling(
            ServerPlayerEntity player,
            Map<Long, WorldChunk> chunks
    ) {
        BlockConfig.CoolingConfig config =
                ConfigManager.blocks().cooling;

        if (!config.enabled) {
            return 0.0;
        }

        ServerWorld world = player.getServerWorld();

        Box box = player.getBoundingBox().expand(0.001);

        int minX = MathHelper.floor(box.minX);
        int minY = MathHelper.floor(box.minY);
        int minZ = MathHelper.floor(box.minZ);

        int maxX = MathHelper.floor(box.maxX);
        int maxY = MathHelper.floor(box.maxY);
        int maxZ = MathHelper.floor(box.maxZ);

        BlockPos.Mutable pos = new BlockPos.Mutable();

        double cooling = 0.0;

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {

                    pos.set(x, y, z);

                    BlockState state = getLoadedBlockState(
                            world,
                            pos,
                            chunks
                    );

                    if (state == null || state.isAir()) {
                        continue;
                    }

                    cooling += BlockColdCalculator.calculateContact(
                            state
                    );

                    if (cooling >= config.maximumContactCooling) {
                        return config.maximumContactCooling;
                    }
                }
            }
        }

        return cooling;
    }

    private static WorldChunk getLoadedChunk(
            ServerWorld world,
            int chunkX,
            int chunkZ,
            Map<Long, WorldChunk> chunks
    ) {
        long key = ((long) chunkX << 32)
                | (chunkZ & 0xffffffffL);

        if (!chunks.containsKey(key)) {
            chunks.put(
                    key,
                    world.getChunkManager().getWorldChunk(
                            chunkX,
                            chunkZ,
                            false
                    )
            );
        }

        return chunks.get(key);
    }

    private static BlockState getLoadedBlockState(
            ServerWorld world,
            BlockPos pos,
            Map<Long, WorldChunk> chunks
    ) {
        if (world.isOutOfHeightLimit(pos)) {
            return null;
        }

        WorldChunk chunk = getLoadedChunk(
                world,
                pos.getX() >> 4,
                pos.getZ() >> 4,
                chunks
        );

        if (chunk == null) {
            return null;
        }

        return chunk.getBlockState(pos);
    }

    private static boolean hasLineOfSight(
            ServerPlayerEntity player,
            BlockPos source,
            Map<Long, WorldChunk> chunks
    ) {
        ServerWorld world = player.getServerWorld();

        Vec3d start = player.getEyePos();
        Vec3d end = Vec3d.ofCenter(source);

        int minChunkX = MathHelper.floor(
                Math.min(start.x, end.x) - 0.001
        ) >> 4;

        int maxChunkX = MathHelper.floor(
                Math.max(start.x, end.x) + 0.001
        ) >> 4;

        int minChunkZ = MathHelper.floor(
                Math.min(start.z, end.z) - 0.001
        ) >> 4;

        int maxChunkZ = MathHelper.floor(
                Math.max(start.z, end.z) + 0.001
        ) >> 4;

        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int z = minChunkZ; z <= maxChunkZ; z++) {
                if (getLoadedChunk(world, x, z, chunks) == null) {
                    return false;
                }
            }
        }

        BlockHitResult result = world.raycast(
                new RaycastContext(
                        start,
                        end,
                        RaycastContext.ShapeType.COLLIDER,
                        RaycastContext.FluidHandling.NONE,
                        player
                )
        );

        return result.getType() == HitResult.Type.MISS
                || result.getBlockPos().equals(source);
    }
}
