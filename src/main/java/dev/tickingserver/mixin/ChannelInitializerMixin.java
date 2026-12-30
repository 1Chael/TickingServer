package dev.tickingserver.mixin;

import dev.tickingserver.TickingServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = {
        "net/minecraft/network/Connection$1",
        "net/minecraft/server/network/ServerConnectionListener$1"
})
public abstract class ChannelInitializerMixin {
    @ModifyArg(
            method = "initChannel(Lio/netty/channel/Channel;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lio/netty/handler/timeout/ReadTimeoutHandler;<init>(I)V"
            )
    )
    private int tickingserver$getReadTimeout(int timeout) {
        return TickingServer.getConfig().readTimeoutSeconds();
    }
}
