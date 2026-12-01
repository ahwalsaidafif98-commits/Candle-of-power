package com.batuwarna;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Semua kekuatan batu. Ubah angka di sini untuk mengatur kekuatannya. */
public final class Kekuatan {
    private Kekuatan() {
    }

    /** MERAH: bola api ledak seperti tembakan Ghast. */
    public static boolean bolaApi(ServerLevel level, ServerPlayer player) {
        int dayaLedak = 1; // sama dengan Ghast
        Vec3 arah = player.getLookAngle();
        Vec3 asal = player.getEyePosition().add(arah.scale(1.5));

        LargeFireball bola = new LargeFireball(level, player, arah, dayaLedak);
        bola.setPos(asal.x, asal.y - 0.5, asal.z);
        level.addFreshEntity(bola);

        suara(level, player, SoundEvents.GHAST_SHOOT);
        return true;
    }

    /** PUTIH: melesat 5 blok, atau 10 blok saat melompat. Tidak memakai lapar. */
    public static boolean melesat(ServerLevel level, ServerPlayer player) {
        double jarak = sedangMelompat(level, player) ? 10.0 : 5.0;
        double langkah = 0.25;
        Vec3 arah = Vec3.directionFromRotation(0.0F, player.getYRot());
        Vec3 geser = Vec3.ZERO;

        for (double d = langkah; d <= jarak + 0.001; d += langkah) {
            Vec3 coba = new Vec3(arah.x * d, geser.y, arah.z * d);
            if (!muat(level, player, coba)) {
                // coba naik satu blok (tangga atau gundukan)
                coba = coba.add(0.0, 1.0, 0.0);
                if (geser.y >= 1.0 || !muat(level, player, coba)) {
                    break;
                }
            }
            geser = coba;
        }
        if (geser.lengthSqr() == 0.0) {
            return false;
        }

        partikel(level, player.position(), ParticleTypes.CLOUD, 15);
        pindah(player, player.position().add(geser));
        suara(level, player, SoundEvents.ENDER_DRAGON_FLAP);
        return true;
    }

    /** BIRU: membekukan semua mob dalam radius 7 blok selama 5 detik. */
    public static boolean bekukan(ServerLevel level, ServerPlayer player) {
        for (Mob mob : mobSekitar(level, player, 7.0)) {
            mob.hurtServer(level, level.damageSources().freeze(), 4.0F);
            if (mob.isAlive()) {
                Pembekuan.bekukan(level, mob);
            }
            partikel(level, mob.position(), ParticleTypes.SNOWFLAKE, 30);
        }
        partikel(level, player.position(), ParticleTypes.SNOWFLAKE, 60);
        suara(level, player, SoundEvents.GLASS_BREAK);
        return true;
    }

    /** HIJAU: pulihkan 4 hati, regenerasi, padamkan api, hilangkan racun. */
    public static boolean sembuhkan(ServerLevel level, ServerPlayer player) {
        player.heal(8.0F);
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
        player.removeEffect(MobEffects.POISON);
        player.removeEffect(MobEffects.WITHER);
        player.clearFire();
        partikel(level, player.position(), ParticleTypes.HAPPY_VILLAGER, 30);
        suara(level, player, SoundEvents.PLAYER_LEVELUP);
        return true;
    }

    /** KUNING: petir ke mob atau blok yang dibidik, maksimal 48 blok. */
    public static boolean petir(ServerLevel level, ServerPlayer player) {
        HitResult kena = ProjectileUtil.getHitResultOnViewVector(
                player, e -> e instanceof Mob && e.isAlive(), 48.0);
        if (kena.getType() == HitResult.Type.MISS) {
            return false;
        }
        LightningBolt kilat = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (kilat == null) {
            return false;
        }
        Vec3 titik = kena.getLocation();
        kilat.setPos(titik.x, titik.y, titik.z);
        kilat.setCause(player);
        level.addFreshEntity(kilat);
        return true;
    }

    /** UNGU: teleport ke blok yang dibidik, maksimal 32 blok. */
    public static boolean teleport(ServerLevel level, ServerPlayer player) {
        HitResult kena = player.pick(32.0, 1.0F, false);
        if (!(kena instanceof BlockHitResult blok) || kena.getType() == HitResult.Type.MISS) {
            return false;
        }
        BlockPos samping = blok.getBlockPos().relative(blok.getDirection());
        // coba posisi di samping blok, lalu sedikit ke bawah (kalau membidik langit-langit)
        for (BlockPos pos : new BlockPos[] {samping, samping.below()}) {
            Vec3 tujuan = Vec3.atBottomCenterOf(pos);
            if (muat(level, player, tujuan.subtract(player.position()))) {
                partikel(level, player.position(), ParticleTypes.PORTAL, 40);
                pindah(player, tujuan);
                partikel(level, tujuan, ParticleTypes.PORTAL, 40);
                suara(level, player, SoundEvents.ENDERMAN_TELEPORT);
                return true;
            }
        }
        return false;
    }

    /** HITAM: tarik semua mob dalam radius 12 blok ke arah pemain. */
    public static boolean tarik(ServerLevel level, ServerPlayer player) {
        List<Mob> daftar = mobSekitar(level, player, 12.0);
        if (daftar.isEmpty()) {
            return false;
        }
        for (Mob mob : daftar) {
            Vec3 menuju = player.position().subtract(mob.position());
            Vec3 dorong = menuju.scale(0.18).add(0.0, 0.35, 0.0);
            mob.setDeltaMovement(dorong);
            mob.hurtMarked = true;
            mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
            partikel(level, mob.position(), ParticleTypes.SQUID_INK, 15);
        }
        suara(level, player, SoundEvents.ENDERMAN_TELEPORT);
        return true;
    }

    /** ORANYE: meluncur tinggi ke atas, turun pelan-pelan. */
    public static boolean roket(ServerLevel level, ServerPlayer player) {
        Vec3 gerak = player.getDeltaMovement();
        player.setDeltaMovement(gerak.x, 1.5, gerak.z);
        player.hurtMarked = true;
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0));
        partikel(level, player.position(), ParticleTypes.FLAME, 30);
        suara(level, player, SoundEvents.ENDER_DRAGON_FLAP);
        return true;
    }

    /** PINK: pelindung selama 10 detik (tahan damage dan hati tambahan). */
    public static boolean pelindung(ServerLevel level, ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 200, 1));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 1));
        partikel(level, player.position(), ParticleTypes.HEART, 15);
        suara(level, player, SoundEvents.PLAYER_LEVELUP);
        return true;
    }

    /** TOSKA: bernapas di air, berenang cepat, dan melihat dalam gelap selama 60 detik. */
    public static boolean penyelam(ServerLevel level, ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 1200, 0));
        player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 1200, 0));
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1200, 0));
        partikel(level, player.position(), ParticleTypes.HAPPY_VILLAGER, 25);
        suara(level, player, SoundEvents.PLAYER_LEVELUP);
        return true;
    }

    /** COKELAT: menambang lebih cepat dan melihat dalam gelap selama 30 detik. */
    public static boolean penambang(ServerLevel level, ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.HASTE, 600, 1));
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 0));
        partikel(level, player.position(), ParticleTypes.HAPPY_VILLAGER, 25);
        suara(level, player, SoundEvents.PLAYER_LEVELUP);
        return true;
    }

    /** ABU-ABU: menghilang dan berlari cepat selama 20 detik. */
    public static boolean bayangan(ServerLevel level, ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 400, 0));
        player.addEffect(new MobEffectInstance(MobEffects.SPEED, 400, 1));
        partikel(level, player.position(), ParticleTypes.CLOUD, 30);
        suara(level, player, SoundEvents.ENDERMAN_TELEPORT);
        return true;
    }

    /** HIJAU MUDA: meracuni (efek wither) semua mob dalam radius 6 blok. */
    public static boolean racun(ServerLevel level, ServerPlayer player) {
        List<Mob> daftar = mobSekitar(level, player, 6.0);
        if (daftar.isEmpty()) {
            return false;
        }
        for (Mob mob : daftar) {
            mob.addEffect(new MobEffectInstance(MobEffects.WITHER, 160, 1));
            partikel(level, mob.position(), ParticleTypes.HAPPY_VILLAGER, 20);
        }
        suara(level, player, SoundEvents.GLASS_BREAK);
        return true;
    }

    /** BIRU MUDA: hembusan angin yang mendorong semua mob menjauh. */
    public static boolean angin(ServerLevel level, ServerPlayer player) {
        for (Mob mob : mobSekitar(level, player, 8.0)) {
            Vec3 jauh = mob.position().subtract(player.position()).multiply(1.0, 0.0, 1.0).normalize();
            mob.setDeltaMovement(jauh.x * 1.8, 0.6, jauh.z * 1.8);
            mob.hurtMarked = true;
        }
        partikel(level, player.position(), ParticleTypes.CLOUD, 60);
        suara(level, player, SoundEvents.ENDER_DRAGON_FLAP);
        return true;
    }

    /** KREM: langsung memenuhkan bar makan dan saturasi. */
    public static boolean kenyang(ServerLevel level, ServerPlayer player) {
        FoodData makanan = player.getFoodData();
        if (!makanan.needsFood()) {
            return false; // sudah penuh, batu tidak masuk jeda
        }
        makanan.setFoodLevel(20);
        makanan.setSaturation(20.0F);
        partikel(level, player.position(), ParticleTypes.HAPPY_VILLAGER, 20);
        suara(level, player, SoundEvents.PLAYER_LEVELUP);
        return true;
    }

    // ---------- alat bantu ----------

    private static boolean sedangMelompat(ServerLevel level, ServerPlayer player) {
        if (player.getAbilities().flying || player.isInWater() || player.onClimbable() || player.isPassenger()) {
            return false;
        }
        // cek langsung apakah ada pijakan di bawah kaki (onGround di server bisa telat setelah teleport)
        return muat(level, player, new Vec3(0.0, -0.2, 0.0));
    }

    private static boolean muat(ServerLevel level, ServerPlayer player, Vec3 geser) {
        return level.noCollision(player, player.getBoundingBox().move(geser));
    }

    private static void pindah(ServerPlayer player, Vec3 tujuan) {
        if (player.isPassenger()) {
            player.stopRiding();
        }
        player.teleportTo(tujuan.x, tujuan.y, tujuan.z);
        player.resetFallDistance();
    }

    private static List<Mob> mobSekitar(ServerLevel level, Entity pusat, double radius) {
        return level.getEntitiesOfClass(Mob.class, pusat.getBoundingBox().inflate(radius), Mob::isAlive);
    }

    private static void partikel(ServerLevel level, Vec3 p, ParticleOptions jenis, int jumlah) {
        level.sendParticles(jenis, p.x, p.y + 1.0, p.z, jumlah, 0.5, 0.7, 0.5, 0.02);
    }

    private static void suara(ServerLevel level, Entity sumber, SoundEvent bunyi) {
        level.playSound(null, sumber.getX(), sumber.getY(), sumber.getZ(),
                bunyi, SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
