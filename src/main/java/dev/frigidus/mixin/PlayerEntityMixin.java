
package dev.frigidus.mixin;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.temperature.TemperatureData;
import dev.frigidus.temperature.TemperatureHolder;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin implements TemperatureHolder {

    @Unique
    private static final String FRIGIDUS_NBT_KEY = "Frigidus";

    @Unique
    private TemperatureData frigidus$temperatureData;

    @Override
    public TemperatureData frigidus$getTemperatureData() {
        if (frigidus$temperatureData == null) {
            frigidus$temperatureData = new TemperatureData(
                    ConfigManager.general().initialWarmth
            );
        }

        return frigidus$temperatureData;
    }

    @Inject(
            method = "writeCustomDataToNbt",
            at = @At("TAIL")
    )
    private void frigidus$writeTemperatureData(
            NbtCompound nbt,
            CallbackInfo ci
    ) {
        if (!((Object) this instanceof ServerPlayerEntity)) {
            return;
        }

        nbt.put(
                FRIGIDUS_NBT_KEY,
                frigidus$getTemperatureData().writeNbt()
        );
    }

    @Inject(
            method = "readCustomDataFromNbt",
            at = @At("TAIL")
    )
    private void frigidus$readTemperatureData(
            NbtCompound nbt,
            CallbackInfo ci
    ) {
        if (!((Object) this instanceof ServerPlayerEntity)) {
            return;
        }

        double initialWarmth =
                ConfigManager.general().initialWarmth;

        TemperatureData data = frigidus$getTemperatureData();

        if (nbt.contains(
                FRIGIDUS_NBT_KEY,
                NbtElement.COMPOUND_TYPE
        )) {
            data.readNbt(
                    nbt.getCompound(FRIGIDUS_NBT_KEY),
                    initialWarmth
            );
        } else {
            data.reset(initialWarmth);
        }
    }
}
