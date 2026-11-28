package dev.frigidus.client.mixin;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.command.CommandSource;
import net.minecraft.network.packet.s2c.play.CommandTreeS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientCommandTreeMixin {

    @Inject(method = "onCommandTree", at = @At("TAIL"))
    private void frigidus$mergeClientCommands(
            CommandTreeS2CPacket packet,
            CallbackInfo ci
    ) {
        CommandDispatcher<FabricClientCommandSource> clientDispatcher =
                ClientCommandManager.getActiveDispatcher();

        if (clientDispatcher == null) {
            return;
        }

        CommandNode<FabricClientCommandSource> clientRoot =
                clientDispatcher.getRoot().getChild("frigidus");

        if (clientRoot == null) {
            return;
        }

        CommandNode<FabricClientCommandSource> clientBranch =
                clientRoot.getChild("client");

        if (clientBranch == null) {
            return;
        }

        ClientPlayNetworkHandler handler =
                (ClientPlayNetworkHandler) (Object) this;

        CommandNode<CommandSource> serverRoot =
                handler.getCommandDispatcher()
                        .getRoot()
                        .getChild("frigidus");

        if (serverRoot == null) {
            return;
        }

        serverRoot.addChild(copyNode(clientBranch));
    }

    @SuppressWarnings("unchecked")
    private static CommandNode<CommandSource> copyNode(
            CommandNode<FabricClientCommandSource> original
    ) {
        CommandNode<CommandSource> copy =
                (CommandNode<CommandSource>) (CommandNode<?>)
                        original.createBuilder()
                                .requires(source -> true)
                                .executes(
                                        original.getCommand() == null
                                                ? null
                                                : context -> 0
                                )
                                .build();

        for (CommandNode<FabricClientCommandSource> child
                : original.getChildren()) {
            copy.addChild(copyNode(child));
        }

        return copy;
    }
}