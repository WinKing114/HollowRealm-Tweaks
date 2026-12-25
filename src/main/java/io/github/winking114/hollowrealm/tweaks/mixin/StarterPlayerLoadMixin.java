package io.github.winking114.hollowrealm.tweaks.mixin;

import io.github.winking114.hollowrealm.tweaks.starter.StarterGuideBookBlocker;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PlayerList.class, remap = false)
public abstract class StarterPlayerLoadMixin {
    @Inject(method = {"load(Lnet/minecraft/server/level/ServerPlayer;)Lnet/minecraft/nbt/CompoundTag;",
            "m_11224_(Lnet/minecraft/server/level/ServerPlayer;)Lnet/minecraft/nbt/CompoundTag;"},
            at = @At("RETURN"), require = 1)
    private void hr$observeLoad(ServerPlayer player, CallbackInfoReturnable<CompoundTag> cir) {
        StarterGuideBookBlocker.observeLoad(player, cir.getReturnValue());
    }

    @Inject(method = {"placeNewPlayer(Lnet/minecraft/network/Connection;Lnet/minecraft/server/level/ServerPlayer;)V",
            "m_11261_(Lnet/minecraft/network/Connection;Lnet/minecraft/server/level/ServerPlayer;)V"},
            at = @At("RETURN"), require = 1)
    private void hr$finishLogin(Connection connection, ServerPlayer player, CallbackInfo ci) {
        StarterGuideBookBlocker.finishLogin(player);
    }
}
