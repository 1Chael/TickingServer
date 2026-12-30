package dev.tickingserver;

/** Pure keep-alive decision (no Minecraft imports, unit-testable). */
public final class KeepAliveLogic {
    public static final long PING_INTERVAL_MS = 15_000L;
    public enum Decision { SEND_PING, SUPPRESS, VANILLA }

    private KeepAliveLogic() {}

    /**
     * While a keep-alive is pending and younger than the configured timeout,
     * send a ping heartbeat every 15s and cancel vanilla (Trap 1/2 in plan.md).
     * Otherwise let vanilla run: it sends the keep-alive, or kicks an expired one.
     */
    public static Decision decide(boolean keepAlivePending, long pendingAgeMs, long msSinceLastPing, boolean pingSentBefore, long timeoutSeconds) {
        long timeoutMs = timeoutSeconds * 1000L;
        if (!keepAlivePending || pendingAgeMs >= timeoutMs) return Decision.VANILLA;
        if (!pingSentBefore || msSinceLastPing >= PING_INTERVAL_MS) return Decision.SEND_PING;
        // Pending but ping not due: suppress vanilla, which would kick at 15s.
        return Decision.SUPPRESS;
    }
}
