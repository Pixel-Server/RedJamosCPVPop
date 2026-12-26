package dev.optimizer.mixin;

import dev.optimizer.Optimizer;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
    // Remove a hit crystal on the client right away, so the next one can be placed
    // without waiting for the server's answer.
    @Inject(method = "attack", at = @At("TAIL"))
    private void optimizer$removeCrystal(Player player, Entity target, CallbackInfo ci) {
        // With Weakness the hit may not break the crystal, so leave it alone.
        if (Optimizer.enabled && target instanceof EndCrystal && !player.hasEffect(MobEffects.WEAKNESS)) {
            target.discard();
        }
    }
}
