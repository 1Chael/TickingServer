package dev.tickingserver;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;

/** Immutable config snapshot; swapped atomically behind a volatile field. */
public record TickingServerConfig(int keepAliveTimeoutSeconds, int readTimeoutSeconds, int loginTimeoutSeconds) {
    public static final TickingServerConfig DEFAULTS = new TickingServerConfig(120, 120, 120);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public TickingServerConfig {
        keepAliveTimeoutSeconds = clamp(keepAliveTimeoutSeconds, "keepAliveTimeoutSeconds");
        readTimeoutSeconds = clamp(readTimeoutSeconds, "readTimeoutSeconds");
        loginTimeoutSeconds = clamp(loginTimeoutSeconds, "loginTimeoutSeconds");
    }

    private static int clamp(int v, String name) {
        int c = Math.max(30, Math.min(600, v));
        if (c != v) System.err.println("[TickingServer] WARN clamped " + name + "=" + v + " to " + c);
        return c;
    }

    /** Mutable POJO for Gson. */
    static class Pojo { int keepAliveTimeoutSeconds = 120, readTimeoutSeconds = 120, loginTimeoutSeconds = 120; }

    public static TickingServerConfig parse(String json) {
        Pojo p = GSON.fromJson(json, Pojo.class);
        if (p == null) throw new IllegalArgumentException("empty config");
        return new TickingServerConfig(p.keepAliveTimeoutSeconds, p.readTimeoutSeconds, p.loginTimeoutSeconds);
    }

    public void save(Path file) throws IOException {
        Pojo p = new Pojo();
        p.keepAliveTimeoutSeconds = keepAliveTimeoutSeconds; p.readTimeoutSeconds = readTimeoutSeconds; p.loginTimeoutSeconds = loginTimeoutSeconds;
        if (file.getParent() != null) Files.createDirectories(file.getParent());
        Files.writeString(file, GSON.toJson(p), StandardCharsets.UTF_8);
    }

    public static TickingServerConfig loadOrDefault(Path file, Consumer<String> warn) {
        try {
            if (Files.isRegularFile(file)) return parse(Files.readString(file, StandardCharsets.UTF_8));
        } catch (Exception e) { warn.accept("Failed to read " + file + ": " + e); }
        TickingServerConfig d = DEFAULTS;
        try { d.save(file); } catch (Exception e) { warn.accept("Failed to write default config: " + e); }
        return d;
    }
}
