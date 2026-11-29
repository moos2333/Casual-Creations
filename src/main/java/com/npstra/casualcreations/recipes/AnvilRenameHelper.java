package com.npstra.casualcreations.recipes;

import net.minecraft.item.ItemStack;

public final class AnvilRenameHelper {

    private AnvilRenameHelper() {
    }

    public static int applyRename(ItemStack source, ItemStack output, String name) {
        if (name == null) return 0;

        if (name.trim().isEmpty()) {
            if (!source.hasDisplayName()) return 0;
            output.clearCustomName();
            return 1;
        }

        if (name.equals(source.getDisplayName())) return 0;
        output.setStackDisplayName(name);
        return 1;
    }
}
