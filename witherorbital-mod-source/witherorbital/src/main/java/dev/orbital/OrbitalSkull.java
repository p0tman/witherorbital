package dev.orbital;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Blue wither skull that falls straight down and hits players very hard, without exploding terrain. */
public class OrbitalSkull extends WitherSkullEntity {
    static final double SPEED = 2.2;     // blocks per tick, straight down
    static final float DAMAGE = 40.0f;   // 20 hearts. Raise for even more.
    static final double BLAST = 3.5;     // damage radius on impact
    static final int MAX_AGE = 100;

    int age = 0;
    boolean counted = false;

    public OrbitalSkull(World world, Entity owner) {
        super(EntityType.WITHER_SKULL, world);
        setOwner(owner);
        setCharged(true); // blue skull
        setNoGravity(true);
    }

    @Override
    public void tick() {
        if (!getWorld().isClient && ++age > MAX_AGE) {
            discard();
            return;
        }
        setVelocity(0, -SPEED, 0);
        super.tick();
    }

    @Override
    protected void onCollision(HitResult hit) {
        World w = getWorld();
        if (w.isClient || !(w instanceof ServerWorld sw)) return;

        Vec3d p = hit.getPos();
        Entity owner = getOwner();
        Box box = new Box(p.x - BLAST, p.y - BLAST, p.z - BLAST, p.x + BLAST, p.y + BLAST, p.z + BLAST);

        for (PlayerEntity pl : sw.getEntitiesByClass(PlayerEntity.class, box,
                e -> e.isAlive() && !e.isSpectator() && e != owner)) {
            pl.damage(getDamageSources().indirectMagic(this, owner), DAMAGE);
        }

        sw.spawnParticles(ParticleTypes.EXPLOSION, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        sw.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 4, 0.3, 0.3, 0.3, 0.02);
        discard();
    }

    @Override
    public void remove(RemovalReason reason) {
        if (counted) {
            counted = false;
            OrbitalManager.alive--;
        }
        super.remove(reason);
    }
}
