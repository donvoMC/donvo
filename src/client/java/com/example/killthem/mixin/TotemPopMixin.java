package com.example.killthem.mixin;

import com.example.killthem.KillThem;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class TotemPopMixin {
    // TAIL is only reached on the main client thread
    @Inject(method = "handleEntityEvent", at = @At("TAIL"))
    private void killthem$onEntityEvent(ClientboundEntityEventPacket packet, CallbackInfo ci) {
        if (packet.getEventId() == 35) { // totem of undying used
            KillThem.onTotemPop(packet);
        }
    }
}
