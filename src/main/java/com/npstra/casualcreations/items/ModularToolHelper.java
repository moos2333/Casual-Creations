package com.npstra.casualcreations.items;

import com.npstra.casualcreations.materials.HeadMaterial;
import com.npstra.casualcreations.materials.MaterialRegistry;
import com.npstra.casualcreations.materials.RodMaterial;
import com.npstra.casualcreations.materials.TraitRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraftforge.oredict.OreDictionary;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ModularToolHelper {
    private static final Map<CacheKey, ToolStats> STATS_CACHE = new ConcurrentHashMap<>();
    private static volatile int cachedVersion = -1;

    private static ToolStats getStats(NBTTagCompound tag, float toolFactor) {
        if (tag == null || !tag.hasKey(IModularTool.TAG_HEAD) || !tag.hasKey(IModularTool.TAG_ROD)) {
            return null;
        }
        String head = tag.getString(IModularTool.TAG_HEAD);
        String rod = tag.getString(IModularTool.TAG_ROD);
        int version = MaterialRegistry.getVersion();
        if (version != cachedVersion) {
            STATS_CACHE.clear();
            cachedVersion = version;
        }
        CacheKey key = new CacheKey(version, head, rod, toolFactor);
        ToolStats stats = STATS_CACHE.get(key);
        if (stats == null) {
            ToolStats computed = ToolStats.of(head, rod, toolFactor);
            ToolStats existing = STATS_CACHE.putIfAbsent(key, computed);
            stats = existing != null ? existing : computed;
        }
        return stats.valid ? stats : null;
    }

    private static String getHeadMaterial(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        return tag != null && tag.hasKey(IModularTool.TAG_HEAD) ? tag.getString(IModularTool.TAG_HEAD) : null;
    }

    private static String getRodMaterial(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        return tag != null && tag.hasKey(IModularTool.TAG_ROD) ? tag.getString(IModularTool.TAG_ROD) : null;
    }

    public static HeadMaterial getHead(ItemStack stack) {
        String name = getHeadMaterial(stack);
        return name != null ? MaterialRegistry.getHead(name) : null;
    }

    public static RodMaterial getRod(ItemStack stack) {
        String name = getRodMaterial(stack);
        return name != null ? MaterialRegistry.getRod(name) : null;
    }

    public static String getLocalizedMaterialName(String materialName) {
        String key = "casualcreations.material." + materialName;
        String translated = I18n.translateToLocal(key);
        return key.equals(translated) ? materialName : translated;
    }

    public static void applyTraits(ItemStack stack, String headName, String rodName) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) return;
        HeadMaterial head = MaterialRegistry.getHead(headName);
        RodMaterial rod = MaterialRegistry.getRod(rodName);
        if (head == null || rod == null) return;

        String headTraitId = head.getTrait();
        String rodTraitId = rod.getTrait();

        float damage = 0f, speed = 0f, mining = 0f;
        int durability = 0, enchant = 0;

        if (headTraitId == null && rodTraitId == null) {
        } else if (headTraitId != null && headTraitId.equals(rodTraitId)) {
            TraitRegistry trait = TraitRegistry.fromId(headTraitId);
            if (trait != null) {
                damage = trait.getDamagePerLevel() * 2;
                speed = trait.getSpeedPerLevel() * 2;
                durability = trait.getDurabilityPerLevel() * 2;
                mining = trait.getMiningPerLevel() * 2;
                enchant = trait.getEnchantPerLevel() * 2;
            }
        } else {
            if (headTraitId != null) {
                TraitRegistry headTrait = TraitRegistry.fromId(headTraitId);
                if (headTrait != null) {
                    damage += headTrait.getDamagePerLevel();
                    speed += headTrait.getSpeedPerLevel();
                    durability += headTrait.getDurabilityPerLevel();
                    mining += headTrait.getMiningPerLevel();
                    enchant += headTrait.getEnchantPerLevel();
                }
            }
            if (rodTraitId != null) {
                TraitRegistry rodTrait = TraitRegistry.fromId(rodTraitId);
                if (rodTrait != null) {
                    damage += rodTrait.getDamagePerLevel();
                    speed += rodTrait.getSpeedPerLevel();
                    durability += rodTrait.getDurabilityPerLevel();
                    mining += rodTrait.getMiningPerLevel();
                    enchant += rodTrait.getEnchantPerLevel();
                }
            }
        }

        tag.setFloat(IModularTool.TAG_TRAIT_DAMAGE, damage);
        tag.setFloat(IModularTool.TAG_TRAIT_SPEED, speed);
        tag.setInteger(IModularTool.TAG_TRAIT_DURABILITY, durability);
        tag.setFloat(IModularTool.TAG_TRAIT_MINING, mining);
        tag.setInteger(IModularTool.TAG_TRAIT_ENCHANT, enchant);
    }

    public static float getCachedDamage(ItemStack stack, float baseDamage, float toolFactor) {
        NBTTagCompound tag = stack.getTagCompound();
        ToolStats stats = getStats(tag, toolFactor);
        if (stats == null) return baseDamage;
        return (baseDamage + stats.headDamage) * stats.rodDamage + tag.getFloat(IModularTool.TAG_TRAIT_DAMAGE);
    }

    public static float getCachedSpeed(ItemStack stack, float baseSpeed) {
        NBTTagCompound tag = stack.getTagCompound();
        ToolStats stats = getStats(tag, 0f);
        if (stats == null) return baseSpeed;
        return (baseSpeed + stats.headSpeed) * stats.rodSpeed + tag.getFloat(IModularTool.TAG_TRAIT_SPEED);
    }

    public static int getCachedDurability(ItemStack stack, int baseDurability) {
        NBTTagCompound tag = stack.getTagCompound();
        ToolStats stats = getStats(tag, 0f);
        if (stats == null) return baseDurability;
        return (int) ((baseDurability + stats.headDurability) * stats.rodDurability) + tag.getInteger(IModularTool.TAG_TRAIT_DURABILITY);
    }

    public static int getCachedEnchant(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        ToolStats stats = getStats(tag, 0f);
        if (stats == null) return 0;
        return (int) (stats.headEnchant * stats.rodEnchant) + tag.getInteger(IModularTool.TAG_TRAIT_ENCHANT);
    }

    public static float getDestroySpeed(ItemStack stack, float baseSpeed) {
        NBTTagCompound tag = stack.getTagCompound();
        ToolStats stats = getStats(tag, 0f);
        if (stats == null) return baseSpeed;
        return (baseSpeed + stats.headMining) * stats.rodMining + tag.getFloat(IModularTool.TAG_TRAIT_MINING);
    }

    public static int getHarvestLevel(ItemStack stack, String toolClass) {
        HeadMaterial head = getHead(stack);
        return head != null ? head.getHarvestLevel() : -1;
    }

    public static boolean isRepairable(ItemStack tool, ItemStack repair) {
        String headName = getHeadMaterial(tool);
        String rodName = getRodMaterial(tool);
        if (headName == null && rodName == null) return false;

        String repairReg = repair.getItem().getRegistryName().toString();
        if (headName != null) {
            HeadMaterial h = MaterialRegistry.getHead(headName);
            if (h != null && repairReg.equals(h.getItem())) return true;
        }
        if (rodName != null) {
            RodMaterial r = MaterialRegistry.getRod(rodName);
            if (r != null && repairReg.equals(r.getItem())) return true;
        }

        int[] oreIDs = OreDictionary.getOreIDs(repair);
        for (int id : oreIDs) {
            String ore = OreDictionary.getOreName(id);
            if (headName != null) {
                String mapped = MaterialRegistry.getHeadNameByOreDict(ore);
                if (headName.equals(mapped)) return true;
            }
            if (rodName != null) {
                String mapped = MaterialRegistry.getRodNameByOreDict(ore);
                if (rodName.equals(mapped)) return true;
            }
        }
        return false;
    }

    public static void addTraitLines(ItemStack stack, List<String> tooltip) {
        String headName = getHeadMaterial(stack);
        String rodName = getRodMaterial(stack);
        if (headName == null || rodName == null) return;
        HeadMaterial head = MaterialRegistry.getHead(headName);
        RodMaterial rod = MaterialRegistry.getRod(rodName);
        if (head == null || rod == null) return;

        String headTrait = head.getTrait();
        String rodTrait = rod.getTrait();

        boolean validHeadTrait = headTrait != null && !headTrait.isEmpty() && TraitRegistry.fromId(headTrait) != null;
        boolean validRodTrait = rodTrait != null && !rodTrait.isEmpty() && TraitRegistry.fromId(rodTrait) != null;

        if (validHeadTrait && validRodTrait && headTrait.equals(rodTrait)) {
            tooltip.add(TextFormatting.GRAY + I18n.translateToLocal("casualcreations.trait." + headTrait) + " II");
        } else {
            if (validHeadTrait) {
                tooltip.add(TextFormatting.GRAY + I18n.translateToLocal("casualcreations.trait." + headTrait) + " I");
            }
            if (validRodTrait) {
                tooltip.add(TextFormatting.GRAY + I18n.translateToLocal("casualcreations.trait." + rodTrait) + " I");
            }
        }
    }

    private static final class CacheKey {
        private final int version;
        private final String head;
        private final String rod;
        private final int factorBits;
        private final int hash;

        CacheKey(int version, String head, String rod, float factor) {
            this.version = version;
            this.head = head;
            this.rod = rod;
            this.factorBits = Float.floatToIntBits(factor);
            int h = version;
            h = 31 * h + head.hashCode();
            h = 31 * h + rod.hashCode();
            h = 31 * h + factorBits;
            this.hash = h;
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof CacheKey)) return false;
            CacheKey other = (CacheKey) obj;
            return version == other.version && factorBits == other.factorBits
                    && head.equals(other.head) && rod.equals(other.rod);
        }
    }

    private static final class ToolStats {
        static final ToolStats INVALID = new ToolStats();

        boolean valid;
        float headDamage;
        float rodDamage;
        float headSpeed;
        float rodSpeed;
        int headDurability;
        float rodDurability;
        int headEnchant;
        float rodEnchant;
        float headMining;
        float rodMining;

        static ToolStats of(String headName, String rodName, float toolFactor) {
            HeadMaterial head = MaterialRegistry.getHead(headName);
            RodMaterial rod = MaterialRegistry.getRod(rodName);
            if (head == null || rod == null) return INVALID;
            ToolStats stats = new ToolStats();
            stats.valid = true;
            stats.headDamage = head.getAttackDamage() * toolFactor;
            stats.rodDamage = rod.getDamageMultiplier();
            stats.headSpeed = head.getAttackSpeed();
            stats.rodSpeed = rod.getAttackSpeedMultiplier();
            stats.headDurability = head.getDurability();
            stats.rodDurability = rod.getDurabilityMultiplier();
            stats.headEnchant = head.getEnchantability();
            stats.rodEnchant = rod.getEnchantabilityMultiplier();
            stats.headMining = head.getMiningSpeed();
            stats.rodMining = rod.getSpeedMultiplier();
            return stats;
        }
    }
}
