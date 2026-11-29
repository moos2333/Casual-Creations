package com.npstra.casualcreations.materials.projectile;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.npstra.casualcreations.CasualCreations;
import com.npstra.casualcreations.config.ConfigHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

public class RangeMaterialLoader {
    private static final Logger LOGGER = LogManager.getLogger(CasualCreations.MODID);
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();
    private static final String[] ARROW_HEAD_MATERIALS = {"wood", "stone", "iron", "gold", "diamond", "obsidian", "prismarine", "shulker", "quartz"};
    private static final String[] ARROW_SHAFT_MATERIALS = {"wood", "bone", "blaze", "chorus"};

    public static void loadMaterials() {
        Map<String, ArrowHeadMaterial> heads = new HashMap<>();
        Map<String, ArrowShaftMaterial> shafts = new HashMap<>();

        heads.putAll(getDefaultArrowHeads());
        shafts.putAll(getDefaultArrowShafts());

        loadArrowHeadsFromAssets(heads);
        loadArrowShaftsFromAssets(shafts);

        if (ConfigHandler.enableExternalMaterials) {
            loadArrowHeadsFromConfig(heads);
            loadArrowShaftsFromConfig(shafts);
            generateDefaultArrowFiles();
        }

        ArrowMaterialRegistry.setHeads(heads);
        ArrowMaterialRegistry.setShafts(shafts);
    }

    private static void loadArrowHeadsFromAssets(Map<String, ArrowHeadMaterial> map) {
        for (String name : ARROW_HEAD_MATERIALS) {
            try {
                String path = "/assets/" + CasualCreations.MODID + "/materials/arrow_heads/" + name + ".json";
                java.io.InputStream stream = CasualCreations.class.getResourceAsStream(path);
                if (stream == null) continue;
                try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                    ArrowHeadMaterial material = GSON.fromJson(reader, ArrowHeadMaterial.class);
                    if (material.getName() != null && isValidArrowHead(material)) {
                        map.put(name, material);
                    }
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to load arrow head material from assets: {}", name, e);
            }
        }
    }

    private static void loadArrowShaftsFromAssets(Map<String, ArrowShaftMaterial> map) {
        for (String name : ARROW_SHAFT_MATERIALS) {
            try {
                String path = "/assets/" + CasualCreations.MODID + "/materials/arrow_shafts/" + name + ".json";
                java.io.InputStream stream = CasualCreations.class.getResourceAsStream(path);
                if (stream == null) continue;
                try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                    ArrowShaftMaterial material = GSON.fromJson(reader, ArrowShaftMaterial.class);
                    if (material.getName() != null && isValidArrowShaft(material)) {
                        map.put(name, material);
                    }
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to load arrow shaft material from assets: {}", name, e);
            }
        }
    }

    private static void loadArrowHeadsFromConfig(Map<String, ArrowHeadMaterial> map) {
        File headsDir = new File(ConfigHandler.configDir, "materials/arrow_heads");
        if (!headsDir.exists()) return;
        File[] files = headsDir.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null) return;
        for (File file : files) {
            try (InputStreamReader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
                ArrowHeadMaterial material = GSON.fromJson(reader, ArrowHeadMaterial.class);
                if (material.getName() != null && isValidArrowHead(material)) {
                    map.put(material.getName(), material);
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to load arrow head material from config: {}", file.getName(), e);
            }
        }
    }

    private static void loadArrowShaftsFromConfig(Map<String, ArrowShaftMaterial> map) {
        File shaftsDir = new File(ConfigHandler.configDir, "materials/arrow_shafts");
        if (!shaftsDir.exists()) return;
        File[] files = shaftsDir.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null) return;
        for (File file : files) {
            try (InputStreamReader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
                ArrowShaftMaterial material = GSON.fromJson(reader, ArrowShaftMaterial.class);
                if (material.getName() != null && isValidArrowShaft(material)) {
                    map.put(material.getName(), material);
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to load arrow shaft material from config: {}", file.getName(), e);
            }
        }
    }

    private static boolean isValidArrowHead(ArrowHeadMaterial material) {
        return material.getBaseDamage() > 0f && material.getItem() != null && !material.getItem().isEmpty();
    }

    private static boolean isValidArrowShaft(ArrowShaftMaterial material) {
        return material.getDamageMultiplier() > 0f && material.getItem() != null && !material.getItem().isEmpty();
    }

    private static Map<String, ArrowHeadMaterial> getDefaultArrowHeads() {
        Map<String, ArrowHeadMaterial> defaults = new HashMap<>();
        defaults.put("wood", new ArrowHeadMaterial("wood", 0.5f, 2.5f, 0.25f, 0x9B6A3B, "minecraft:planks", 0, "plankWood", "recycle"));
        defaults.put("stone", new ArrowHeadMaterial("stone", 1.0f, 2.0f, 0.0f, 0xC0C0C0, "minecraft:cobblestone", 0, "stone", "heavy"));
        defaults.put("iron", new ArrowHeadMaterial("iron", 2.0f, 3.0f, 0.2f, 0xF8F8F8, "minecraft:iron_ingot", 0, "ingotIron", null));
        defaults.put("gold", new ArrowHeadMaterial("gold", 1.0f, 3.3f, -0.1f, 0xFFE86E, "minecraft:gold_ingot", 0, "ingotGold", "renew"));
        defaults.put("diamond", new ArrowHeadMaterial("diamond", 3.0f, 3.2f, 0.70f, 0x88F0FF, "minecraft:diamond", 0, "gemDiamond", "smash"));
        defaults.put("obsidian", new ArrowHeadMaterial("obsidian", 2.5f, 2.5f, 0.0f, 0x3C3056, "minecraft:obsidian", 0, "obsidian", "heavy"));
        defaults.put("prismarine", new ArrowHeadMaterial("prismarine", 1.5f, 3.1f, 0.0f, 0x73B5AA, "minecraft:prismarine_shard", 0, "gemPrismarine", "swift"));
        defaults.put("shulker", new ArrowHeadMaterial("shulker", 1.5f, 2.5f, 0.80f, 0x976997, "minecraft:shulker_shell", 0, null, "recycle"));
        defaults.put("quartz", new ArrowHeadMaterial("quartz", 1.8f, 3.0f, 0.0f, 0xE5DFD6, "minecraft:quartz", 0, "gemQuartz", "smash"));
        return defaults;
    }

    private static Map<String, ArrowShaftMaterial> getDefaultArrowShafts() {
        Map<String, ArrowShaftMaterial> defaults = new HashMap<>();
        defaults.put("wood", new ArrowShaftMaterial("wood", 1.0f, 1.0f, 0x9B6A3B, "minecraft:stick", 0, "stickWood", "recycle"));
        defaults.put("bone", new ArrowShaftMaterial("bone", 1.0f, 1.08f, 0xF0F0F0, "minecraft:bone", 0, "bone", "swift"));
        defaults.put("blaze", new ArrowShaftMaterial("blaze", 1.15f, 1.0f, 0xFFA500, "minecraft:blaze_rod", 0, "blazeRod", "smash"));
        defaults.put("chorus", new ArrowShaftMaterial("chorus", 1.05f, 1.05f, 0x9B6F9B, "minecraft:chorus_fruit_popped", 0, null, "recycle"));
        return defaults;
    }

    private static void generateDefaultArrowFiles() {
        File headsDir = new File(ConfigHandler.configDir, "materials/arrow_heads");
        File shaftsDir = new File(ConfigHandler.configDir, "materials/arrow_shafts");
        headsDir.mkdirs();
        shaftsDir.mkdirs();

        for (Map.Entry<String, ArrowHeadMaterial> entry : getDefaultArrowHeads().entrySet()) {
            writeIfAbsent(new File(headsDir, entry.getKey() + ".json"), entry.getValue());
        }
        for (Map.Entry<String, ArrowShaftMaterial> entry : getDefaultArrowShafts().entrySet()) {
            writeIfAbsent(new File(shaftsDir, entry.getKey() + ".json"), entry.getValue());
        }
    }

    private static void writeIfAbsent(File target, Object material) {
        if (target.exists()) return;
        File tmp = new File(target.getParentFile(), target.getName() + ".tmp");
        try (Writer writer = new OutputStreamWriter(Files.newOutputStream(tmp.toPath()), StandardCharsets.UTF_8)) {
            GSON.toJson(material, writer);
        } catch (Exception e) {
            LOGGER.error("Failed to write default arrow material JSON: {}", target.getName(), e);
            tmp.delete();
            return;
        }
        try {
            Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            LOGGER.error("Failed to move default arrow material JSON into place: {}", target.getName(), e);
            tmp.delete();
        }
    }
}