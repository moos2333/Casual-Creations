package com.npstra.casualcreations.recipes;

import com.npstra.casualcreations.items.IModularTool;
import com.npstra.casualcreations.items.ModItems;
import com.npstra.casualcreations.materials.MaterialRegistry;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.registries.IForgeRegistryEntry;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public class ModularToolRecipe extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {
    private static final Map<String, ToolPattern> PATTERNS = new LinkedHashMap<>();

    static {
        PATTERNS.put("sword", new ToolPattern(new String[]{" M ", " M ", " R "}, null, 2, 1, () -> ModItems.SWORD));
        PATTERNS.put("pickaxe", new ToolPattern(new String[]{"MMM", " R ", " R "}, null, 3, 2, () -> ModItems.PICKAXE));
        PATTERNS.put("axe", new ToolPattern(new String[]{"MM ", "MR ", " R "}, null, 3, 2, () -> ModItems.AXE));
        PATTERNS.put("shovel", new ToolPattern(new String[]{" M ", " R ", " R "}, null, 1, 2, () -> ModItems.SHOVEL));
        PATTERNS.put("hoe", new ToolPattern(new String[]{"MM ", " R ", " R "}, null, 2, 2, () -> ModItems.HOE));
        PATTERNS.put("knife", new ToolPattern(new String[]{"   ", " M ", " R "}, new String[]{" M", " R"}, 1, 1, () -> ModItems.KNIFE));
        PATTERNS.put("battleaxe", new ToolPattern(new String[]{"MMM", "MRM", " R "}, null, 5, 2, () -> ModItems.BATTLEAXE));
        PATTERNS.put("war_hammer", new ToolPattern(new String[]{"M M", "MRM", " R "}, null, 4, 2, () -> ModItems.WAR_HAMMER));
        PATTERNS.put("war_shovel", new ToolPattern(new String[]{" M ", "MRM", " R "}, null, 3, 2, () -> ModItems.WAR_SHOVEL));
        PATTERNS.put("scythe", new ToolPattern(new String[]{"MMM", "M R", "  R"}, null, 4, 2, () -> ModItems.SCYTHE));
    }

    @Override
    public boolean matches(InventoryCrafting inv, World worldIn) {
        return getResult(inv) != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        ToolResult result = getResult(inv);
        if (result == null) return ItemStack.EMPTY;
        ItemStack stack = new ItemStack(result.tool);
        ((IModularTool) stack.getItem()).setMaterials(stack, result.head, result.rod);
        return stack;
    }

    @Override
    public boolean canFit(int width, int height) {
        return width >= 2 && height >= 2;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(InventoryCrafting inv) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(inv.getSizeInventory(), ItemStack.EMPTY);
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack.getItem() == ModItems.FORGE_CORE) {
                remaining.set(i, stack.copy());
            }
        }
        return remaining;
    }

    private ToolResult getResult(InventoryCrafting inv) {
        int width = inv.getWidth();
        int height = inv.getHeight();
        if (width == 2 && height == 2) {
            ItemStack core = inv.getStackInSlot(2);
            if (core.isEmpty() || core.getItem() != ModItems.FORGE_CORE) return null;
            ToolPattern pattern = PATTERNS.get("knife");
            return pattern != null && pattern.shape2x2 != null
                    ? matchShape(inv, pattern.shape2x2, 2, 2, pattern) : null;
        }
        if (width == 3 && height == 3) {
            ItemStack core = inv.getStackInSlot(6);
            if (core.isEmpty() || core.getItem() != ModItems.FORGE_CORE) return null;
            for (ToolPattern pattern : PATTERNS.values()) {
                if (pattern.shape == null) continue;
                ToolResult result = matchShape(inv, pattern.shape, 6, 3, pattern);
                if (result != null) return result;
                result = matchShape(inv, pattern.flipped, 6, 3, pattern);
                if (result != null) return result;
            }
        }
        return null;
    }

    private ToolResult matchShape(InventoryCrafting inv, String[] shape, int coreIndex, int width, ToolPattern pattern) {
        String headMaterial = null;
        String rodMaterial = null;
        int headCount = 0;
        int rodCount = 0;

        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < width; col++) {
                int index = row * width + col;
                if (index == coreIndex) continue;
                char c = shape[row].charAt(col);
                ItemStack stack = inv.getStackInSlot(index);
                if (c == 'M') {
                    if (stack.isEmpty()) return null;
                    String mat = getHeadMaterial(stack);
                    if (mat == null || (headMaterial != null && !headMaterial.equals(mat))) return null;
                    headMaterial = mat;
                    headCount++;
                } else if (c == 'R') {
                    if (stack.isEmpty()) return null;
                    String mat = getRodMaterial(stack);
                    if (mat == null || (rodMaterial != null && !rodMaterial.equals(mat))) return null;
                    rodMaterial = mat;
                    rodCount++;
                } else if (!stack.isEmpty()) {
                    return null;
                }
            }
        }

        if (headCount == pattern.headCount && rodCount == pattern.rodCount && headMaterial != null && rodMaterial != null) {
            return new ToolResult(pattern.toolSupplier.get(), headMaterial, rodMaterial);
        }
        return null;
    }

    private String getHeadMaterial(ItemStack stack) {
        String regName = stack.getItem().getRegistryName().toString();
        String mat = MaterialRegistry.getHeadNameByItem(regName);
        if (mat != null) return mat;
        for (int id : OreDictionary.getOreIDs(stack)) {
            String mapped = MaterialRegistry.getHeadNameByOreDict(OreDictionary.getOreName(id));
            if (mapped != null) return mapped;
        }
        return null;
    }

    private String getRodMaterial(ItemStack stack) {
        String regName = stack.getItem().getRegistryName().toString();
        String mat = MaterialRegistry.getRodNameByItem(regName);
        if (mat != null) return mat;
        for (int id : OreDictionary.getOreIDs(stack)) {
            String mapped = MaterialRegistry.getRodNameByOreDict(OreDictionary.getOreName(id));
            if (mapped != null) return mapped;
        }
        return null;
    }

    private static class ToolPattern {
        final String[] shape;
        final String[] flipped;
        final String[] shape2x2;
        final int headCount;
        final int rodCount;
        final Supplier<Item> toolSupplier;

        ToolPattern(String[] shape, String[] shape2x2, int headCount, int rodCount, Supplier<Item> toolSupplier) {
            this.shape = shape;
            this.flipped = flip(shape);
            this.shape2x2 = shape2x2;
            this.headCount = headCount;
            this.rodCount = rodCount;
            this.toolSupplier = toolSupplier;
        }

        private static String[] flip(String[] shape) {
            if (shape == null) return null;
            String[] result = new String[shape.length];
            for (int i = 0; i < shape.length; i++) {
                result[i] = new StringBuilder(shape[i]).reverse().toString();
            }
            return result;
        }
    }

    private static class ToolResult {
        final Item tool;
        final String head;
        final String rod;

        ToolResult(Item tool, String head, String rod) {
            this.tool = tool;
            this.head = head;
            this.rod = rod;
        }
    }
}
