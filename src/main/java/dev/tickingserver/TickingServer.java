package dev.tickingserver;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;

public final class TickingServer implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("TickingServer");
    private static volatile TickingServerConfig config = TickingServerConfig.DEFAULTS;
    public static TickingServerConfig getConfig() { return config; }
    static void setConfigForTest(TickingServerConfig c) { config = c; }

    @Override public void onInitialize() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("tickingserver.json");
        config = TickingServerConfig.loadOrDefault(file, m -> LOGGER.warn(m));
        LOGGER.info("TickingServer config: {}", config);

        Thread watcher = new Thread(() -> {
            long lastMod = -1; long lastSize = -1;
            try {
                if (Files.exists(file)) { var a = Files.getLastModifiedTime(file); lastMod = a.toMillis(); lastSize = Files.size(file); }
                while (true) {
                    Thread.sleep(2000);
                    if (!Files.exists(file)) continue;
                    long mod = Files.getLastModifiedTime(file).toMillis(); long size = Files.size(file);
                    if (mod == lastMod && size == lastSize) continue;
                    lastMod = mod; lastSize = size;
                    try {
                        TickingServerConfig next = TickingServerConfig.parse(Files.readString(file));
                        config = next;
                        LOGGER.info("TickingServer config reloaded: {}", next);
                    } catch (Exception e) {
                        LOGGER.warn("Ignoring invalid tickingserver.json (kept last good config)", e);
                    }
                }
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            catch (Exception e) { LOGGER.warn("Config watcher error", e); }
        }, "TickingServer-config-watcher");
        watcher.setDaemon(true);
        watcher.start();
    }
}
