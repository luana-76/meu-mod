package com.survivorauth.mixin;

import com.mojang.authlib.GameProfile;
import com.survivorauth.vip.VipData;
import com.survivorauth.vip.VipRank;

import net.minecraft.server.dedicated.DedicatedPlayerList;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** VIP Diamante entra mesmo com o servidor cheio. O NeoForge não tem evento para isso. */
@Mixin(DedicatedPlayerList.class)
public abstract class DedicatedPlayerListMixin {

    @Inject(method = "canBypassPlayerLimit", at = @At("HEAD"), cancellable = true)
    private void survivorauth$vipBypass(GameProfile profile, CallbackInfoReturnable<Boolean> cir) {
        PlayerList list = (PlayerList) (Object) this;
        if (VipData.get(list.getServer()).rankOf(profile.getId()) == VipRank.DIAMANTE) {
            cir.setReturnValue(true);
        }
    }
}
