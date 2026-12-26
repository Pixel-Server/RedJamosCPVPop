package dev.optimizer.mixin;

import dev.optimizer.Optimizer;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
    @Unique
    private boolean optimizer$placingExtra;

    @Inject(method = "attack", at = @At("TAIL"))
    private void optimizer$removeCrystal(Player player, Entity target, CallbackInfo ci) {
        if (Optimizer.enabled && target instanceof EndCrystal && !player.hasEffect(MobEffects.WEAKNESS)) {
            target.discard();
        }
    }

    // Only one glowstone per anchor
    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void optimizer$oneGlowstone(LocalPlayer player, InteractionHand hand, BlockHitResult hit,
                                        CallbackInfoReturnable<InteractionResult> cir) {
        if (!Optimizer.enabled || player.isSecondaryUseActive()) return;
        if (!player.getItemInHand(hand).is(Items.GLOWSTONE)) return;

        BlockState state = player.level().getBlockState(hit.getBlockPos());
        if (state.is(Blocks.RESPAWN_ANCHOR) && state.getValue(RespawnAnchorBlock.CHARGE) >= 1) {
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }

    // One click on the ground places 3 anchors in a row
    @Inject(method = "useItemOn", at = @At("RETURN"))
    private void optimizer$tripleAnchor(LocalPlayer player, InteractionHand hand, BlockHitResult hit,
                                        CallbackInfoReturnable<InteractionResult> cir) {
        if (!Optimizer.enabled || optimizer$placingExtra) return;
        if (!cir.getReturnValue().consumesAction() || hit.getDirection() != Direction.UP) return;
        if (!player.getItemInHand(hand).is(Items.RESPAWN_ANCHOR)) return;

        BlockPos ground = hit.getBlockPos();
        if (player.level().getBlockState(ground).is(Blocks.RESPAWN_ANCHOR)) return;
        if (!player.level().getBlockState(ground.above()).is(Blocks.RESPAWN_ANCHOR)) return;

        Direction side = player.getDirection().getClockWise();
        optimizer$placingExtra = true;
        try {
            for (Direction direction : new Direction[] { side, side.getOpposite() }) {
                BlockPos next = ground.relative(direction);
                BlockState state = player.level().getBlockState(next);
                if (state.isAir() || state.is(Blocks.RESPAWN_ANCHOR)) continue;

                Vec3 top = Vec3.atCenterOf(next).add(0, 0.5, 0);
                ((MultiPlayerGameMode) (Object) this).useItemOn(player, hand,
                        new BlockHitResult(top, Direction.UP, next, false));
            }
        } finally {
            optimizer$placingExtra = false;
        }
    }
}
