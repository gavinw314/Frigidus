package dev.frigidus.client.mixin;

import dev.frigidus.client.effects.TemperatureScreenEffects;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {

    @Inject(
            method = "render(Lnet/minecraft/client/gui/DrawContext;F)V",
            at = @At("HEAD")
    )
    private void frigidus$renderScreenEffects(
            DrawContext context,
            float tickDelta,
            CallbackInfo ci
    ) {
        TemperatureScreenEffects.render(
                context,
                tickDelta
        );
    }
}