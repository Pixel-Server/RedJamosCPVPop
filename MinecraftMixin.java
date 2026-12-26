package dev.optimizer.mixin;

import dev.optimizer.Optimizer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow private int rightClickDelay;
    @Shadow public LocalPlayer player;

    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void optimizer$noPlaceDelay(CallbackInfo ci) {
        if (!Optimizer.enabled || player == null) return;

        // Totem only counts in the main hand (anchor explode); an offhand totem must not match.
        if (optimizer$isFast(player.getMainHandItem())
                || optimizer$isFast(player.getOffhandItem())
                || player.getMainHandItem().is(Items.TOTEM_OF_UNDYING)) {
            rightClickDelay = 0;
        }
    }

    @Unique
    private boolean optimizer$isFast(ItemStack stack) {
        return stack.is(Items.END_CRYSTAL) || stack.is(Items.OBSIDIAN)
                || stack.is(Items.RESPAWN_ANCHOR) || stack.is(Items.GLOWSTONE)
                || stack.is(Items.RAIL) || stack.is(Items.POWERED_RAIL)
                || stack.is(Items.DETECTOR_RAIL) || stack.is(Items.ACTIVATOR_RAIL)
                || stack.is(Items.TNT_MINECART);
    }
}
