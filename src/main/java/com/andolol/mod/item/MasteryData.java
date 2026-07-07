package com.andolol.mod.item;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class MasteryData {
    private static final Map<UUID, MasteryStats> DATA = new HashMap<>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static File dataFile;
    private static long lastSave;

    private MasteryData() {}

    public static void init(MinecraftServer server) {
        dataFile = server.getServerDirectory().resolve("andolol_masteries.json").toFile();
        load();
    }

    public static void save() {
        if (dataFile == null) return;
        try (FileWriter writer = new FileWriter(dataFile)) {
            GSON.toJson(DATA, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void load() {
        if (dataFile == null || !dataFile.exists()) return;
        try (FileReader reader = new FileReader(dataFile)) {
            Type type = new TypeToken<Map<UUID, MasteryStats>>(){}.getType();
            Map<UUID, MasteryStats> loaded = GSON.fromJson(reader, type);
            if (loaded != null) {
                DATA.putAll(loaded);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static MasteryStats get(Player player) {
        return DATA.computeIfAbsent(player.getUUID(), k -> new MasteryStats());
    }

    public static void addDamageDealt(Player player, float amount) {
        get(player).totalDamageDealt += amount;
        markDirty();
    }

    public static void addDamageTaken(Player player, float amount) {
        get(player).totalDamageTaken += amount;
        markDirty();
    }

    public static void addBlocksBroken(Player player, int count) {
        get(player).totalBlocksBroken += count;
        markDirty();
    }

    public static void addKill(Player player) {
        get(player).totalKills++;
        markDirty();
    }

    public static int combatMasteryLevel(Player player) {
        return get(player).totalDamageDealt >= 50000 ? 3
             : get(player).totalDamageDealt >= 20000 ? 2
             : get(player).totalDamageDealt >= 5000 ? 1 : 0;
    }

    public static int fortitudeMasteryLevel(Player player) {
        return get(player).totalDamageTaken >= 30000 ? 3
             : get(player).totalDamageTaken >= 10000 ? 2
             : get(player).totalDamageTaken >= 3000 ? 1 : 0;
    }

    public static int miningMasteryLevel(Player player) {
        return get(player).totalBlocksBroken >= 5000 ? 3
             : get(player).totalBlocksBroken >= 2000 ? 2
             : get(player).totalBlocksBroken >= 500 ? 1 : 0;
    }

    public static int slayerMasteryLevel(Player player) {
        return get(player).totalKills >= 200 ? 3
             : get(player).totalKills >= 75 ? 2
             : get(player).totalKills >= 20 ? 1 : 0;
    }

    public static float combatDamageBonus(Player player) {
        return combatMasteryLevel(player) * 0.05F;
    }

    public static float fortitudeDRBonus(Player player) {
        return fortitudeMasteryLevel(player) * 0.03F;
    }

    public static float miningSpeedBonus(Player player) {
        return miningMasteryLevel(player) * 0.10F;
    }

    public static float slayerDamageBonus(Player player) {
        return slayerMasteryLevel(player) * 0.08F;
    }

    private static void markDirty() {
        long now = System.currentTimeMillis();
        if (now - lastSave > 30000) {
            lastSave = now;
            save();
        }
    }

    public static class MasteryStats {
        public float totalDamageDealt;
        public float totalDamageTaken;
        public int totalBlocksBroken;
        public int totalKills;
    }
}
