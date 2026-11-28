package dev.frigidus.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
        targets = "net.fabricmc.fabric.impl.command.client.ClientCommandInternals",
        remap = false
)
public abstract class ClientCommandRoutingMixin {

    @Inject(
            method = "executeCommand",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void frigidus$routeCommands(
            String command,
            CallbackInfoReturnable<Boolean> cir
    ) {
        String[] parts = command.strip().split("\\s+", 3);

        if (parts.length == 0 || !"frigidus".equals(parts[0])) {
            return;
        }

        if (parts.length >= 2 && "client".equals(parts[1])) {
            return;
        }

        cir.setReturnValue(false);
    }
}