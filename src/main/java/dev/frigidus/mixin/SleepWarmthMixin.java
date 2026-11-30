package dev.frigidus.mixin;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.temperature.TemperatureManager;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerWorld.class)
public abstract class SleepWarmthMixin {
    @Inject(method = "wakeSleepingPlayers", at = @At("HEAD"))
    private void frigidus$completedSleep(CallbackInfo ci) {
        var config = ConfigManager.environment().sleeping;
        if (!config.enabled) return;
        for (var player : ((ServerWorld) (Object) this).getPlayers()) {
            if (player.isSleeping() && TemperatureManager.isActive(player)) {
                TemperatureManager.addWarmth(player, config.warmthRestoration);
            }
        }
    }
}
