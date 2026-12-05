package dev.frigidus.mixin;

import dev.frigidus.config.ConfigManager;
import dev.frigidus.temperature.ConsumableWarmth;
import dev.frigidus.temperature.ConsumptionContext;
import dev.frigidus.temperature.TemperatureManager;
import dev.frigidus.network.ServerTemperatureSync;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemStack.class)
public abstract class ConsumableWarmthMixin {
    @Redirect(method = "finishUsing", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/item/Item;finishUsing(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;Lnet/minecraft/entity/LivingEntity;)Lnet/minecraft/item/ItemStack;"))
    private ItemStack frigidus$consume(Item item, ItemStack stack, World world, LivingEntity user) {
        if (!(user instanceof ServerPlayerEntity player) || !TemperatureManager.isActive(player)) {
            return item.finishUsing(stack, world, user);
        }
        var config = ConfigManager.environment().consumables;
        if (!ConsumableWarmth.isConsumable(stack) && ConsumableWarmth.itemWarmth(stack, config) <= 0.0) {
            return item.finishUsing(stack, world, user);
        }
        var context = ConsumptionContext.open(player, config,
                ConsumableWarmth.declaredWarmth(stack, config, true));
        ItemStack result;
        try {
            result = item.finishUsing(stack, world, user);
        } finally {
            context.close();
        }
        if (context.warmth() > 0.0 && TemperatureManager.isActive(player)) {
            TemperatureManager.addWarmth(player, context.warmth());
            ServerTemperatureSync.synchronize(player);
        }
        return result;
    }
}
