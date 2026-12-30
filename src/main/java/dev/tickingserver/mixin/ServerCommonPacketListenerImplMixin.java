package dev.tickingserver.mixin;

import dev.tickingserver.KeepAliveLogic;
import dev.tickingserver.TickingServer;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class ServerCommonPacketListenerImplMixin {
    @org.spongepowered.asm.mixin.Shadow private boolean keepAlivePending;
    @org.spongepowered.asm.mixin.Shadow private long keepAliveTime;
    @org.spongepowered.asm.mixin.Shadow public abstract void send(net.minecraft.network.protocol.Packet<?> packet);

    @org.spongepowered.asm.mixin.Unique private long tickingserver$lastPingMs;
    @org.spongepowered.asm.mixin.Unique private boolean tickingserver$pingSent;

    @Inject(method = "keepConnectionAlive", at = @At("HEAD"), cancellable = true)
    private void tickingserver$onKeepAlive(CallbackInfo ci) {
        if (!keepAlivePending) { tickingserver$pingSent = false; return; }
        long now = Util.getMillis();
        long timeoutSeconds = TickingServer.getConfig().keepAliveTimeoutSeconds();
        var decision = KeepAliveLogic.decide(true, now - keepAliveTime, now - tickingserver$lastPingMs, tickingserver$pingSent, timeoutSeconds);
        switch (decision) {
            case SEND_PING -> {
                send(new ClientboundPingPacket(0));
                tickingserver$lastPingMs = now;
                tickingserver$pingSent = true;
                ci.cancel();
            }
            case SUPPRESS -> ci.cancel();
            case VANILLA -> { /* expired: let vanilla disconnect */ }
        }
    }
}
