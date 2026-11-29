package dev.frigidus.mixin;

import dev.frigidus.attribute.FrigidusAttributes;
import dev.frigidus.config.ConfigManager;
import dev.frigidus.temperature.TemperatureData;
import dev.frigidus.temperature.TemperatureHolder;
import net.minecraft.block.BlockState;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin implements TemperatureHolder {

    @Unique
    private static final String FRIGIDUS_NBT_KEY = "Frigidus";

    @Unique
    private TemperatureData frigidus$temperatureData;

    @Inject(
            method = "createPlayerAttributes",
            at = @At("RETURN")
    )
    private static void frigidus$addPlayerAttributes(
            CallbackInfoReturnable<DefaultAttributeContainer.Builder> cir
    ) {
        cir.getReturnValue().add(
                FrigidusAttributes.BLOCK_BREAK_SPEED
        );
    }

    @Inject(
            method = "getBlockBreakingSpeed",
            at = @At("RETURN"),
            cancellable = true
    )
    private void frigidus$modifyBlockBreakingSpeed(
            BlockState state,
            CallbackInfoReturnable<Float> cir
    ) {
        PlayerEntity player = (PlayerEntity) (Object) this;

        double multiplier = player.getAttributeValue(
                FrigidusAttributes.BLOCK_BREAK_SPEED
        );

        cir.setReturnValue(
                (float) (cir.getReturnValue() * multiplier)
        );
    }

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