package dev.tickingserver.mixin;

import dev.tickingserver.TickingServer;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ServerLoginPacketListenerImpl.class)
public final class ServerLoginPacketListenerImplMixin {
    @ModifyConstant(method = "tick", constant = @Constant(intValue = 600))
    private int tickingserver$getLoginTimeoutTicks(int vanillaTicks) {
        return TickingServer.getConfig().loginTimeoutSeconds() * 20;
    }
}
