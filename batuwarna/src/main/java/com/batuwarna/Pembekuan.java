package com.batuwarna;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** Mob yang dibekukan diam total dan terbungkus es selama beberapa detik. */
public final class Pembekuan {
    private static final int LAMA = 100; // 20 tick = 1 detik
    private static final String TAG_BEKU = "batuwarna_beku";
    private static final String TAG_ES = "batuwarna_es";
    private static final String AWALAN_PEMILIK = "batuwarna_es_";

    private record Beku(Mob mob, ServerLevel level, long selesai, boolean noAiAwal) {
    }

    private static final Map<UUID, Beku> AKTIF = new HashMap<>();
    private static final List<Entity> PERLU_DICEK = new ArrayList<>();

    private Pembekuan() {
    }

    public static void daftar() {
        ServerTickEvents.END_SERVER_TICK.register(Pembekuan::tick);
        // bersihkan sisa es atau mob yang masih diam setelah dunia ditutup / chunk dimuat ulang
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (entity.getTags().contains(TAG_BEKU) || entity.getTags().contains(TAG_ES)) {
                PERLU_DICEK.add(entity);
            }
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            List.copyOf(AKTIF.values()).forEach(Pembekuan::lepas);
            PERLU_DICEK.clear();
        });
    }

    public static void bekukan(ServerLevel level, Mob mob) {
        if (mob.getType() == EntityType.ENDER_DRAGON || mob.getType() == EntityType.WITHER) {
            return; // bos tidak bisa dibekukan
        }
        Beku lama = AKTIF.get(mob.getUUID());
        boolean noAiAwal = lama != null ? lama.noAiAwal() : mob.isNoAi();
        AKTIF.put(mob.getUUID(), new Beku(mob, level, level.getGameTime() + LAMA, noAiAwal));

        mob.setNoAi(true);
        mob.setDeltaMovement(Vec3.ZERO);
        mob.setTicksFrozen(LAMA * 2);
        if (!noAiAwal) {
            mob.addTag(TAG_BEKU);
        }
        if (lama == null) {
            pasangEs(level, mob);
        }
    }

    private static void tick(MinecraftServer server) {
        for (Beku beku : List.copyOf(AKTIF.values())) {
            Mob mob = beku.mob();
            if (mob.isRemoved() || !mob.isAlive() || beku.level().getGameTime() >= beku.selesai()) {
                lepas(beku);
            } else {
                mob.setTicksFrozen(LAMA * 2);
            }
        }
        if (PERLU_DICEK.isEmpty()) {
            return;
        }
        List<Entity> daftar = List.copyOf(PERLU_DICEK);
        PERLU_DICEK.clear();
        for (Entity entity : daftar) {
            if (entity instanceof Mob mob && mob.getTags().contains(TAG_BEKU)
                    && !AKTIF.containsKey(mob.getUUID())) {
                mob.setNoAi(false);
                mob.removeTag(TAG_BEKU);
            }
            if (entity.getTags().contains(TAG_ES) && !pemilikMasihBeku(entity)) {
                entity.discard();
            }
        }
    }

    private static boolean pemilikMasihBeku(Entity es) {
        return AKTIF.keySet().stream().anyMatch(id -> es.getTags().contains(AWALAN_PEMILIK + id));
    }

    private static void lepas(Beku beku) {
        Mob mob = beku.mob();
        AKTIF.remove(mob.getUUID());
        if (!mob.isRemoved()) {
            mob.setNoAi(beku.noAiAwal());
            mob.removeTag(TAG_BEKU);
            mob.setTicksFrozen(0);
        }
        perintah(beku.level(), "kill @e[type=minecraft:block_display,tag=" + AWALAN_PEMILIK + mob.getUUID() + "]");
    }

    /** Balok es tembus pandang seukuran badan mob. */
    private static void pasangEs(ServerLevel level, Mob mob) {
        float lebar = mob.getBbWidth() + 0.3F;
        float tinggi = mob.getBbHeight() + 0.2F;
        perintah(level, String.format(Locale.ROOT,
                "summon minecraft:block_display %.3f %.3f %.3f {Tags:[\"%s\",\"%s%s\"],"
                        + "block_state:{Name:\"minecraft:ice\"},"
                        + "transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],"
                        + "translation:[%.3ff,0f,%.3ff],scale:[%.3ff,%.3ff,%.3ff]}}",
                mob.getX(), mob.getY(), mob.getZ(), TAG_ES, AWALAN_PEMILIK, mob.getUUID(),
                -lebar / 2, -lebar / 2, lebar, tinggi, lebar));
    }

    private static void perintah(ServerLevel level, String teks) {
        MinecraftServer server = level.getServer();
        server.getCommands().performPrefixedCommand(
                server.createCommandSourceStack().withLevel(level).withSuppressedOutput(), teks);
    }
}
