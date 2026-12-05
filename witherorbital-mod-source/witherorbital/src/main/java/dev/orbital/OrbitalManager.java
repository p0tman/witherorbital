package dev.orbital;

import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * Runs orbital strikes. Lag control:
 *  - hard cap on live skulls (MAX_ALIVE)
 *  - skulls are spawned in small batches every tick instead of all at once
 *  - skulls are short lived, never break blocks, and only spawn in loaded chunks
 *  - impacts use one cheap box query + a couple of particles (no explosions)
 */
public final class OrbitalManager {
    private OrbitalManager() {}

    // ===== TWEAK THESE =====
    public static final int DEFAULT_RADIUS = 40;   // "big" by default
    public static final int MAX_RADIUS = 120;
    static final int DURATION_TICKS = 200;         // 10 seconds
    static final int SKULLS_PER_TICK = 6;          // spawn rate
    static final int MAX_ALIVE = 120;              // global live-skull cap (the anti-lag knob)
    static final int HEIGHT = 45;                  // spawn height above the center
    // =======================

    public enum Mode { FLAT, CIRCLE }

    private static final class Session {
        final ServerWorld world;
        final Vec3d center;
        final Mode mode;
        final int radius;
        final UUID ownerId;
        int ticksLeft = DURATION_TICKS;
        double angle = 0;

        Session(ServerWorld w, Vec3d c, Mode m, int r, UUID o) {
            world = w; center = c; mode = m; radius = r; ownerId = o;
        }
    }

    private static final List<Session> SESSIONS = new ArrayList<>();
    static int alive = 0;

    public static void start(ServerWorld world, Vec3d center, Mode mode, int radius, Entity owner) {
        SESSIONS.add(new Session(world, center, mode, radius, owner == null ? null : owner.getUuid()));
    }

    public static void stopAll() {
        SESSIONS.clear();
    }

    public static void tick() {
        Iterator<Session> it = SESSIONS.iterator();
        while (it.hasNext()) {
            Session s = it.next();
            if (--s.ticksLeft <= 0) { it.remove(); continue; }

            Entity owner = s.ownerId == null ? null : s.world.getEntity(s.ownerId);
            int budget = Math.min(SKULLS_PER_TICK, MAX_ALIVE - alive);

            for (int i = 0; i < budget; i++) {
                double x, z;
                if (s.mode == Mode.FLAT) {
                    // uniform filled disc
                    double r = s.radius * Math.sqrt(s.world.random.nextDouble());
                    double a = s.world.random.nextDouble() * Math.PI * 2;
                    x = s.center.x + Math.cos(a) * r;
                    z = s.center.z + Math.sin(a) * r;
                } else {
                    // ring of skulls around the circumference
                    s.angle += 0.21;
                    double r = s.radius + (s.world.random.nextDouble() - 0.5) * 3.0;
                    x = s.center.x + Math.cos(s.angle) * r;
                    z = s.center.z + Math.sin(s.angle) * r;
                }
                double y = Math.min(s.center.y + HEIGHT, s.world.getTopY() - 2);

                if (!s.world.isChunkLoaded(BlockPos.ofFloor(x, y, z))) continue;

                OrbitalSkull skull = new OrbitalSkull(s.world, owner);
                skull.refreshPositionAndAngles(x, y, z, 0, 0);
                skull.counted = true;
                alive++;
                if (!s.world.spawnEntity(skull)) {
                    skull.counted = false;
                    alive--;
                }
            }
        }
    }
}
