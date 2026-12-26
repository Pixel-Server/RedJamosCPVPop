package dev.optimizer.mixin;

import dev.optimizer.Optimizer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Inventory.class)
public abstract class InventoryMixin {
    @Shadow @Final public Player player;

    @Inject(method = "setSelectedSlot", at = @At("HEAD"), cancellable = true)
    private void optimizer$lockTotem(int slot, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if (!Optimizer.enabled || player != client.player) return;
        if (!((Inventory) (Object) this).getItem(slot).is(Items.TOTEM_OF_UNDYING)) return;

        if (client.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            BlockState state = player.level().getBlockState(hit.getBlockPos());
            if (state.is(Blocks.RESPAWN_ANCHOR) && state.getValue(RespawnAnchorBlock.CHARGE) == 0) {
                ci.cancel();
            }
        }
    }
}
