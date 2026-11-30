package dev.frigidus.mixin;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.temperature.TemperatureManager;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ConsumableWarmthMixin {
    @Inject(method = "finishUsing", at = @At("HEAD"))
    private void frigidus$consume(World world, LivingEntity user, CallbackInfoReturnable<ItemStack> cir) {
        if (!(user instanceof ServerPlayerEntity player) || !TemperatureManager.isActive(player)) return;
        var config = ConfigManager.environment().consumables;
        if (!config.enabled) return;
        ItemStack stack = (ItemStack) (Object) this;
        Double warmth = config.items.get(Registries.ITEM.getId(stack.getItem()).toString());
        if (warmth != null) TemperatureManager.addWarmth(player, warmth);
    }
}
