package com.andolol.mod.item;

public record AndololAnvilCosts(int ink, int levels, boolean hasChanges) {
    public static final int CLEAR_LEVEL_COST = 1;

    public static AndololAnvilCosts forApply(String name, String lore, String frames) {
        int ink = 0;
        int levels = 0;
        boolean hasChanges = false;

        if (AndololItemData.parseFrames(frames).size() > 1) {
            ink += 2;
            levels += 3;
            hasChanges = true;
        } else if (!name.isBlank()) {
            ink += 1;
            levels += 1;
            hasChanges = true;
        }

        int loreLines = AndololItemData.parseLore(lore).size();
        if (loreLines > 0) {
            ink += loreLines;
            levels += loreLines;
            hasChanges = true;
        }

        return new AndololAnvilCosts(ink, levels, hasChanges);
    }

    public static AndololAnvilCosts forClear() {
        return new AndololAnvilCosts(0, CLEAR_LEVEL_COST, true);
    }
}
