package com.npstra.casualcreations.materials.projectile;

import net.minecraft.item.ItemStack;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class ArrowMaterialRegistry {
    private static volatile Map<String, ArrowHeadMaterial> heads = Collections.emptyMap();
    private static volatile Map<String, ArrowShaftMaterial> shafts = Collections.emptyMap();
    private static volatile Map<String, String> headItemMap = Collections.emptyMap();
    private static volatile Map<String, String> shaftItemMap = Collections.emptyMap();
    private static volatile Map<String, String> headOreMap = Collections.emptyMap();
    private static volatile Map<String, String> shaftOreMap = Collections.emptyMap();

    public static void setHeads(Map<String, ArrowHeadMaterial> map) {
        heads = Collections.unmodifiableMap(new HashMap<>(map));
        headItemMap = buildHeadItemMap(heads);
        headOreMap = buildHeadOreMap(heads);
    }

    public static void setShafts(Map<String, ArrowShaftMaterial> map) {
        shafts = Collections.unmodifiableMap(new HashMap<>(map));
        shaftItemMap = buildShaftItemMap(shafts);
        shaftOreMap = buildShaftOreMap(shafts);
    }

    public static Map<String, ArrowHeadMaterial> getHeads() { return heads; }
    public static Map<String, ArrowShaftMaterial> getShafts() { return shafts; }
    public static ArrowHeadMaterial getHead(String name) { return heads.get(name); }
    public static ArrowShaftMaterial getShaft(String name) { return shafts.get(name); }

    public static String getHeadNameByItem(ItemStack stack) {
        String regName = stack.getItem().getRegistryName().toString();
        return getByItem(headItemMap, regName, stack.getMetadata());
    }

    public static String getShaftNameByItem(ItemStack stack) {
        String regName = stack.getItem().getRegistryName().toString();
        return getByItem(shaftItemMap, regName, stack.getMetadata());
    }

    public static String getHeadNameByOreDict(String oreName) {
        return headOreMap.get(oreName);
    }

    public static String getShaftNameByOreDict(String oreName) {
        return shaftOreMap.get(oreName);
    }

    private static String getByItem(Map<String, String> map, String regName, int meta) {
        String result = map.get(regName + ":" + meta);
        return result != null ? result : map.get(regName + ":0");
    }

    private static Map<String, String> buildHeadItemMap(Map<String, ArrowHeadMaterial> source) {
        Map<String, String> map = new HashMap<>();
        for (Map.Entry<String, ArrowHeadMaterial> e : source.entrySet()) {
            String item = e.getValue().getItem();
            if (item != null && !item.isEmpty()) {
                map.put(item + ":" + e.getValue().getMeta(), e.getKey());
            }
        }
        return Collections.unmodifiableMap(map);
    }

    private static Map<String, String> buildShaftItemMap(Map<String, ArrowShaftMaterial> source) {
        Map<String, String> map = new HashMap<>();
        for (Map.Entry<String, ArrowShaftMaterial> e : source.entrySet()) {
            String item = e.getValue().getItem();
            if (item != null && !item.isEmpty()) {
                map.put(item + ":" + e.getValue().getMeta(), e.getKey());
            }
        }
        return Collections.unmodifiableMap(map);
    }

    private static Map<String, String> buildHeadOreMap(Map<String, ArrowHeadMaterial> source) {
        Map<String, String> map = new HashMap<>();
        for (Map.Entry<String, ArrowHeadMaterial> e : source.entrySet()) {
            String ore = e.getValue().getOreDict();
            if (ore != null && !ore.isEmpty()) {
                map.put(ore, e.getKey());
            }
        }
        return Collections.unmodifiableMap(map);
    }

    private static Map<String, String> buildShaftOreMap(Map<String, ArrowShaftMaterial> source) {
        Map<String, String> map = new HashMap<>();
        for (Map.Entry<String, ArrowShaftMaterial> e : source.entrySet()) {
            String ore = e.getValue().getOreDict();
            if (ore != null && !ore.isEmpty()) {
                map.put(ore, e.getKey());
            }
        }
        return Collections.unmodifiableMap(map);
    }
}
