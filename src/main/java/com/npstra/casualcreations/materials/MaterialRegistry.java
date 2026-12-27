package com.npstra.casualcreations.materials;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class MaterialRegistry {
    private static volatile Map<String, HeadMaterial> heads = Collections.emptyMap();
    private static volatile Map<String, RodMaterial> rods = Collections.emptyMap();
    private static volatile Map<String, String> headItemMap = Collections.emptyMap();
    private static volatile Map<String, String> rodItemMap = Collections.emptyMap();
    private static volatile Map<String, String> headOreMap = Collections.emptyMap();
    private static volatile Map<String, String> rodOreMap = Collections.emptyMap();
    private static volatile int version = 0;

    public static void setHeads(Map<String, HeadMaterial> map) {
        heads = Collections.unmodifiableMap(new HashMap<>(map));
        headItemMap = buildHeadItemMap(heads);
        headOreMap = buildHeadOreMap(heads);
        version++;
    }

    public static void setRods(Map<String, RodMaterial> map) {
        rods = Collections.unmodifiableMap(new HashMap<>(map));
        rodItemMap = buildRodItemMap(rods);
        rodOreMap = buildRodOreMap(rods);
        version++;
    }

    public static int getVersion() { return version; }

    public static Map<String, HeadMaterial> getHeads() { return heads; }
    public static Map<String, RodMaterial> getRods() { return rods; }
    public static HeadMaterial getHead(String name) { return heads.get(name); }
    public static RodMaterial getRod(String name) { return rods.get(name); }

    public static String getHeadNameByItem(String itemRegistryName) {
        return headItemMap.get(itemRegistryName);
    }

    public static String getRodNameByItem(String itemRegistryName) {
        return rodItemMap.get(itemRegistryName);
    }

    public static String getHeadNameByOreDict(String oreName) {
        return headOreMap.get(oreName);
    }

    public static String getRodNameByOreDict(String oreName) {
        return rodOreMap.get(oreName);
    }

    private static Map<String, String> buildHeadItemMap(Map<String, HeadMaterial> source) {
        Map<String, String> map = new HashMap<>();
        for (Map.Entry<String, HeadMaterial> entry : source.entrySet()) {
            String item = entry.getValue().getItem();
            if (item != null && !item.isEmpty()) {
                map.put(item, entry.getKey());
            }
        }
        return Collections.unmodifiableMap(map);
    }

    private static Map<String, String> buildRodItemMap(Map<String, RodMaterial> source) {
        Map<String, String> map = new HashMap<>();
        for (Map.Entry<String, RodMaterial> entry : source.entrySet()) {
            String item = entry.getValue().getItem();
            if (item != null && !item.isEmpty()) {
                map.put(item, entry.getKey());
            }
        }
        return Collections.unmodifiableMap(map);
    }

    private static Map<String, String> buildHeadOreMap(Map<String, HeadMaterial> source) {
        Map<String, String> map = new HashMap<>();
        for (Map.Entry<String, HeadMaterial> entry : source.entrySet()) {
            String ore = entry.getValue().getOreDict();
            if (ore != null && !ore.isEmpty()) {
                map.put(ore, entry.getKey());
            }
        }
        String[][] fallback = {
                {"wood", "plankWood"},
                {"stone", "stone"},
                {"iron", "ingotIron"},
                {"gold", "ingotGold"},
                {"diamond", "gemDiamond"},
                {"obsidian", "obsidian"}
        };
        for (String[] pair : fallback) {
            if (source.containsKey(pair[0]) && !map.containsKey(pair[1])) {
                map.put(pair[1], pair[0]);
            }
        }
        return Collections.unmodifiableMap(map);
    }

    private static Map<String, String> buildRodOreMap(Map<String, RodMaterial> source) {
        Map<String, String> map = new HashMap<>();
        for (Map.Entry<String, RodMaterial> entry : source.entrySet()) {
            String ore = entry.getValue().getOreDict();
            if (ore != null && !ore.isEmpty()) {
                map.put(ore, entry.getKey());
            }
        }
        String[][] fallback = {
                {"wood", "stickWood"},
                {"bone", "bone"},
                {"blaze", "blazeRod"},
                {"emerald", "gemEmerald"}
        };
        for (String[] pair : fallback) {
            if (source.containsKey(pair[0]) && !map.containsKey(pair[1])) {
                map.put(pair[1], pair[0]);
            }
        }
        return Collections.unmodifiableMap(map);
    }
}
