package com.austinwing.mcaibuild;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;

public final class NavigationClient implements ClientModInitializer {
    private static boolean active;
    private static int x, z;
    private static Object world;
    private static String status = "Idle";
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(NavigationClient::tick);
    }
    public static void start(MinecraftClient c, int targetX, int targetZ) {
        if (!c.isInSingleplayer() || c.player == null || !c.player.isGliding()) {
            stop("Start while gliding in singleplayer."); return;
        }
        x = targetX; z = targetZ; world = c.world; active = true; status = "Heading assist active";
    }
    public static void stop(String reason) { active = false; world = null; status = reason; }
    public static String status() { return status; }
    private static void tick(MinecraftClient c) {
        if (!active) return;
        if (c.player == null || c.world != world || !c.isInSingleplayer() || !c.player.isGliding()
            || c.currentScreen != null || c.options.forwardKey.isPressed() || c.options.backKey.isPressed()
            || c.options.leftKey.isPressed() || c.options.rightKey.isPressed() || c.options.sneakKey.isPressed()) {
            stop("Disengaged"); return;
        }
        double dx = x - c.player.getX(), dz = z - c.player.getZ();
        if (Math.hypot(dx, dz) < 12) { stop("Waypoint reached"); return; }
        float target = (float)Math.toDegrees(Math.atan2(-dx, dz));
        float delta = net.minecraft.util.math.MathHelper.wrapDegrees(target - c.player.getYaw());
        c.player.setYaw(c.player.getYaw() + Math.max(-3f, Math.min(3f, delta)));
    }
}
