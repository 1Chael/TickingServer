package dev.tickingserver;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TickingServerTest {
    @Test void underTimeoutPings() {
        assertEquals(KeepAliveLogic.Decision.SEND_PING, KeepAliveLogic.decide(true, 90_000, 15_000, true, 120));
        assertEquals(KeepAliveLogic.Decision.SEND_PING, KeepAliveLogic.decide(true, 0, 0, false, 120));
    }
    @Test void atAndOverTimeoutVanillaKicks() {
        assertEquals(KeepAliveLogic.Decision.VANILLA, KeepAliveLogic.decide(true, 120_000, 15_000, true, 120));
        assertEquals(KeepAliveLogic.Decision.VANILLA, KeepAliveLogic.decide(true, 150_000, 15_000, true, 120));
    }
    @Test void noPingSpam() {
        assertEquals(KeepAliveLogic.Decision.SUPPRESS, KeepAliveLogic.decide(true, 10_000, 5_000, true, 120));
        assertEquals(KeepAliveLogic.Decision.SUPPRESS, KeepAliveLogic.decide(true, 20_000, 5_000, true, 120));
        assertEquals(KeepAliveLogic.Decision.VANILLA, KeepAliveLogic.decide(false, 0, 0, false, 120));
    }
    @Test void clamping() {
        var c = new TickingServerConfig(1, 9999, 120);
        assertEquals(30, c.keepAliveTimeoutSeconds()); assertEquals(600, c.readTimeoutSeconds());
    }
    @Test void parseBadJsonThrows() {
        assertThrows(Exception.class, () -> TickingServerConfig.parse("{nope"));
    }
    @Test void parseOk() {
        var c = TickingServerConfig.parse("{\"keepAliveTimeoutSeconds\":60,\"readTimeoutSeconds\":90,\"loginTimeoutSeconds\":45}");
        assertEquals(60, c.keepAliveTimeoutSeconds()); assertEquals(90, c.readTimeoutSeconds());
    }
}
