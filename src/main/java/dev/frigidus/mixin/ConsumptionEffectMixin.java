package dev.frigidus.mixin;

import dev.frigidus.temperature.ConsumptionContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class ConsumptionEffectMixin {
    @Inject(method = "addStatusEffect(Lnet/minecraft/entity/effect/StatusEffectInstance;Lnet/minecraft/entity/Entity;)Z", at = @At("HEAD"))
    private void frigidus$recordEffect(StatusEffectInstance effect, Entity source, CallbackInfoReturnable<Boolean> cir) {
        ConsumptionContext.record((LivingEntity) (Object) this, effect);
    }
}
