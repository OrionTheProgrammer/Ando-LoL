package com.andolol.mod.client;

import com.andolol.mod.forge.ForgeMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ForgeScreen extends AbstractContainerScreen<ForgeMenu> {
    public ForgeScreen(ForgeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 248, 203);
        inventoryLabelY = 108;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);

        int x = leftPos;
        int y = topPos;

        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFFC6C6C6);
        graphics.fill(x, y, x + imageWidth, y + 1, 0xFFFFFFFF);
        graphics.fill(x, y, x + 1, y + imageHeight, 0xFFFFFFFF);
        graphics.fill(x + imageWidth - 1, y, x + imageWidth, y + imageHeight, 0xFF555555);
        graphics.fill(x, y + imageHeight - 1, x + imageWidth, y + imageHeight, 0xFF555555);

        graphics.fill(x + 10, y + 18, x + 168, y + 60, 0xFF9D9D9D);
        graphics.fill(x + 11, y + 19, x + 167, y + 59, 0xFFD8D8D8);

        renderSlot(graphics, x + 26, y + 35);

        graphics.text(font, Component.literal("+"), x + 48, y + 39, 0x404040, false);

        renderSlot(graphics, x + 54, y + 42);

        graphics.text(font, Component.literal("="), x + 76, y + 39, 0x404040, false);

        renderSlot(graphics, x + 116, y + 35);

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                renderSlot(graphics, x + 48 + column * 18, y + 121 + row * 18);
            }
        }
        for (int column = 0; column < 9; column++) {
            renderSlot(graphics, x + 48 + column * 18, y + 179);
        }
    }

    private void renderSlot(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xFF373737);
        graphics.fill(x, y, x + 17, y + 17, 0xFFFFFFFF);
        graphics.fill(x, y, x + 16, y + 16, 0xFF8B8B8B);
        graphics.fill(x + 1, y + 1, x + 16, y + 16, 0xFFB8B8B8);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title, 8, 7, 0x404040, false);
        graphics.text(font, Component.translatable("screen.andolol.item"), 23, 23, 0x404040, false);
        graphics.text(font, Component.translatable("screen.andolol.catalyst"), 53, 23, 0x404040, false);
        graphics.text(font, Component.translatable("screen.andolol.result"), 116, 23, 0x404040, false);

        Component opName = menu.getOperationName();
        if (!opName.getString().isEmpty()) {
            graphics.text(font, opName, 10, 78, 0x404040, false);
            int cost = menu.getOperationCost();
            if (cost > 0) {
                graphics.text(font, Component.translatable("screen.andolol.level_cost", cost), 10, 90, costColor(cost), false);
            }
        }

        graphics.text(font, playerInventoryTitle, 8, inventoryLabelY, 0x404040, false);
    }

    private int costColor(int cost) {
        boolean creative = minecraft != null && minecraft.player != null && minecraft.player.getAbilities().instabuild;
        int levels = minecraft == null || minecraft.player == null ? 0 : minecraft.player.experienceLevel;
        return creative || levels >= cost ? 0x3F7F2D : 0xA03A2A;
    }
}
