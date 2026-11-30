package com.example.gunworks;

import com.example.gunworks.GunAttachments.Mag;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Gunworks.MOD_ID)
public final class GunLogic {
    private GunLogic() {}

    private static final Set<UUID> AIMING = ConcurrentHashMap.newKeySet();

    public static void setAiming(ServerPlayer sp, boolean on) {
        if (on) AIMING.add(sp.getUUID());
        else AIMING.remove(sp.getUUID());
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        AIMING.remove(event.getEntity().getUUID());
    }

    private static void sound(ServerLevel level, ServerPlayer p, SoundEvent s, float vol, float pitch) {
        level.playSound(null, p.getX(), p.getY(), p.getZ(), s, SoundSource.PLAYERS, vol, pitch);
    }

    public static void fire(ServerPlayer sp) {
        ItemStack gun = sp.getMainHandItem();
        if (!(gun.getItem() instanceof GunItem gi) || sp.isSpectator()) return;
        GunDef def = gi.def();
        if (sp.getCooldowns().isOnCooldown(gun.getItem()) || GunData.isReloading(gun)) return;

        ServerLevel level = sp.serverLevel();
        int ammo = GunData.getAmmo(gun);
        if (ammo <= 0) {
            sound(level, sp, SoundEvents.DISPENSER_FAIL, 0.7f, 1.7f);
            sp.getCooldowns().addCooldown(gun.getItem(), 10);
            startReload(sp);
            return;
        }
        GunData.setAmmo(gun, ammo - 1);
        sp.getCooldowns().addCooldown(gun.getItem(), def.fireInterval);
        boolean suppressed = GunAttachments.suppressed(gun);

        Vec3 eye = sp.getEyePosition();
        Vec3 look = sp.getLookAngle();
        float spread = def.spread
                * (sp.isShiftKeyDown() ? 0.5f : 1.0f)
                * (AIMING.contains(sp.getUUID()) ? def.aimSpread * (GunAttachments.optic(sp.getMainHandItem()).overlay ? 0.7f : 1.0f) : 1.0f)
                * (sp.getDeltaMovement().horizontalDistanceSqr() > 0.003 ? 1.6f : 1.0f);
        RandomSource r = sp.getRandom();
        Vec3 dir = look.add((r.nextDouble() - 0.5) * 2 * spread,
                            (r.nextDouble() - 0.5) * 2 * spread,
                            (r.nextDouble() - 0.5) * 2 * spread).normalize();
        Vec3 end = eye.add(dir.scale(def.range));
        BlockHitResult blockHit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, sp));
        Vec3 stop = blockHit.getType() == HitResult.Type.MISS ? end : blockHit.getLocation();
        AABB box = sp.getBoundingBox().expandTowards(dir.scale(def.range)).inflate(1.0);
        EntityHitResult eh = ProjectileUtil.getEntityHitResult(level, sp, eye, stop, box,
                e -> !e.isSpectator() && e.isPickable());
        Vec3 hit = eh != null ? eh.getLocation() : stop;

        if (eh != null) {
            Entity target = eh.getEntity();
            if (target instanceof LivingEntity le) le.invulnerableTime = 0;
            target.hurt(level.damageSources().playerAttack(sp), def.damage);
        }

        double dist = eye.distanceTo(hit);
        for (double d = 3; d < Math.min(dist, 48); d += 3) {
            Vec3 p = eye.add(dir.scale(d));
            level.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        level.sendParticles(ParticleTypes.SMOKE, hit.x, hit.y, hit.z, 2, 0.05, 0.05, 0.05, 0.01);

        Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize();
        Vec3 muzzle = eye.add(look.scale(1.0)).add(right.scale(0.25)).add(0, -0.2, 0);
        if (suppressed) {
            sound(level, sp, SoundEvents.CROSSBOW_SHOOT, 0.45f, 1.9f);
        } else {
            sound(level, sp, SoundEvents.FIREWORK_ROCKET_BLAST, 1.0f, 2.0f);
            level.sendParticles(ParticleTypes.FLAME, muzzle.x, muzzle.y, muzzle.z, 1, 0.02, 0.02, 0.02, 0.0);
            level.sendParticles(ParticleTypes.SMOKE, muzzle.x, muzzle.y, muzzle.z, 2, 0.04, 0.04, 0.04, 0.01);
        }
    }

    private static int countAmmo(ServerPlayer sp, GunDef def) {
        Inventory inv = sp.getInventory();
        int n = 0;
        for (List<ItemStack> list : List.of(inv.items, inv.offhand))
            for (ItemStack s : list) if (s.is(def.ammo.get())) n += s.getCount();
        return n;
    }

    private static int consumeAmmo(ServerPlayer sp, GunDef def, int want) {
        Inventory inv = sp.getInventory();
        int left = want;
        for (List<ItemStack> list : List.of(inv.items, inv.offhand))
            for (ItemStack s : list) {
                if (left <= 0) break;
                if (s.is(def.ammo.get())) {
                    int n = Math.min(left, s.getCount());
                    s.shrink(n);
                    left -= n;
                }
            }
        return want - left;
    }

    public static void cycleMode(ServerPlayer sp) {
        ItemStack gun = sp.getMainHandItem();
        if (!(gun.getItem() instanceof GunItem gi)) return;
        GunDef def = gi.def();
        if (def.fireModes.length < 2 || GunData.isReloading(gun)) return;
        int next = (Math.floorMod(GunData.getMode(gun), def.fireModes.length) + 1) % def.fireModes.length;
        GunData.setMode(gun, next);
        sound(sp.serverLevel(), sp, SoundEvents.LEVER_CLICK, 0.6f, 1.6f);
        sp.displayClientMessage(Component.literal("Fire mode: " + def.fireModes[next].label), true);
    }

    public static void startReload(ServerPlayer sp) {
        ItemStack gun = sp.getMainHandItem();
        if (!(gun.getItem() instanceof GunItem gi)) return;
        GunDef def = gi.def();
        Mag mag = GunAttachments.mag(gun);
        if (GunData.isReloading(gun) || GunData.getAmmo(gun) >= def.magSize(mag)) return;
        if (!sp.getAbilities().instabuild && countAmmo(sp, def) <= 0) {
            sp.displayClientMessage(Component.literal("No ammo!"), true);
            return;
        }
        int len = def.reloadTicks(mag);
        GunData.startReload(gun, sp.level().getGameTime() + len, len);
        ServerLevel level = sp.serverLevel();
        sound(level, sp, SoundEvents.IRON_TRAPDOOR_OPEN, 0.5f, 1.9f);
        sound(level, sp, SoundEvents.LEVER_CLICK, 0.6f, 1.2f);
    }

    public static void finishReload(ServerPlayer sp, ItemStack gun, GunDef def) {
        Mag mag = GunAttachments.mag(gun);
        int have = GunData.getAmmo(gun);
        int need = def.magSize(mag) - have;
        int taken = sp.getAbilities().instabuild ? need : consumeAmmo(sp, def, need);
        GunData.setAmmo(gun, have + taken);
        GunData.clearReload(gun);
        ServerLevel level = sp.serverLevel();
        sound(level, sp, SoundEvents.IRON_TRAPDOOR_CLOSE, 0.6f, 1.7f);
        sound(level, sp, SoundEvents.LEVER_CLICK, 0.6f, 1.3f);
    }
}
