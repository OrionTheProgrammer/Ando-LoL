package com.andolol.mod.client;

import com.andolol.mod.item.AndololAnvilCosts;
import com.andolol.mod.menu.AndololAnvilMenu;
import com.andolol.mod.network.ApplyAnvilCustomizationPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class AndololAnvilScreen extends AbstractContainerScreen<AndololAnvilMenu> {
    private EditBox nameBox;
    private EditBox loreBox;
    private EditBox framesBox;
    private EditBox intervalBox;
    private Button applyButton;
    private Button clearButton;

    public AndololAnvilScreen(AndololAnvilMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 248, 220);
        inventoryLabelY = 124;
    }

    @Override
    protected void init() {
        super.init();

        int x = leftPos;
        int y = topPos;

        nameBox = new EditBox(font, x + 90, y + 24, 132, 20, Component.translatable("screen.andolol.name"));
        nameBox.setMaxLength(96);
        nameBox.setHint(Component.translatable("screen.andolol.name.hint"));
        addRenderableWidget(nameBox);

        loreBox = new EditBox(font, x + 90, y + 52, 132, 20, Component.translatable("screen.andolol.lore"));
        loreBox.setMaxLength(160);
        loreBox.setHint(Component.translatable("screen.andolol.lore.hint"));
        addRenderableWidget(loreBox);

        framesBox = new EditBox(font, x + 90, y + 80, 132, 20, Component.translatable("screen.andolol.frames"));
        framesBox.setMaxLength(220);
        framesBox.setHint(Component.translatable("screen.andolol.frames.hint"));
        addRenderableWidget(framesBox);

        intervalBox = new EditBox(font, x + 90, y + 108, 38, 20, Component.translatable("screen.andolol.interval"));
        intervalBox.setMaxLength(3);
        intervalBox.setValue("12");
        intervalBox.setHint(Component.literal("12"));
        addRenderableWidget(intervalBox);

        applyButton = addRenderableWidget(Button.builder(Component.translatable("screen.andolol.apply"), button -> apply(false))
                .bounds(x + 146, y + 108, 76, 20)
                .build());
        clearButton = addRenderableWidget(Button.builder(Component.translatable("screen.andolol.clear"), button -> apply(true))
                .bounds(x + 25, y + 70, 48, 20)
                .build());
        setInitialFocus(nameBox);
        updateButtonStates();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateButtonStates();
    }

    private void apply(boolean clear) {
        int intervalTicks = 12;
        String intervalText = intervalBox.getValue();
        try {
            if (!intervalText.isBlank()) {
                intervalTicks = Integer.parseInt(intervalText);
            }
        } catch (NumberFormatException ignored) {
        }
        intervalTicks = Math.max(2, Math.min(200, intervalTicks));

        ClientPlayNetworking.send(new ApplyAnvilCustomizationPacket(
                        nameBox.getValue(),
                        loreBox.getValue(),
                        framesBox.getValue(),
                        intervalTicks,
                        clear
                ));
    }

    private void updateButtonStates() {
        boolean creative = minecraft != null && minecraft.player != null && minecraft.player.getAbilities().instabuild;
        int levels = minecraft == null || minecraft.player == null ? 0 : minecraft.player.experienceLevel;
        AndololAnvilCosts applyCosts = AndololAnvilCosts.forApply(nameBox.getValue(), loreBox.getValue(), framesBox.getValue());
        applyButton.active = menu.hasInputItem()
                && applyCosts.hasChanges()
                && (creative || (menu.getMagicInkCount() >= applyCosts.ink() && levels >= applyCosts.levels()));
        clearButton.active = menu.hasInputItem()
                && menu.hasCustomizations()
                && (creative || levels >= AndololAnvilCosts.CLEAR_LEVEL_COST);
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

        graphics.fill(x + 10, y + 18, x + 82, y + 102, 0xFF9D9D9D);
        graphics.fill(x + 11, y + 19, x + 81, y + 101, 0xFFD8D8D8);
        graphics.fill(x + 86, y + 18, x + 228, y + 134, 0xFF9D9D9D);
        graphics.fill(x + 87, y + 19, x + 227, y + 133, 0xFFD8D8D8);

        renderSlot(graphics, x + 26, y + 42);
        renderSlot(graphics, x + 54, y + 42);
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                renderSlot(graphics, x + 48 + column * 18, y + 139 + row * 18);
            }
        }
        for (int column = 0; column < 9; column++) {
            renderSlot(graphics, x + 48 + column * 18, y + 197);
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
        graphics.text(font, Component.translatable("screen.andolol.item"), 23, 30, 0x404040, false);
        graphics.text(font, Component.translatable("screen.andolol.ink"), 53, 30, 0x404040, false);
        graphics.text(font, Component.translatable("screen.andolol.name"), 90, 14, 0x404040, false);
        graphics.text(font, Component.translatable("screen.andolol.lore"), 90, 42, 0x404040, false);
        graphics.text(font, Component.translatable("screen.andolol.frames"), 90, 70, 0x404040, false);
        graphics.text(font, Component.translatable("screen.andolol.interval"), 90, 99, 0x404040, false);
        graphics.text(font, currentCost(), 90, 130, costColor(), false);
        graphics.text(font, playerInventoryTitle, 8, inventoryLabelY, 0x404040, false);
    }

    private Component currentCost() {
        if (!menu.hasInputItem()) {
            return Component.translatable("screen.andolol.status.no_item");
        }

        AndololAnvilCosts costs = AndololAnvilCosts.forApply(nameBox.getValue(), loreBox.getValue(), framesBox.getValue());
        if (!costs.hasChanges()) {
            return Component.translatable(menu.hasCustomizations() ? "screen.andolol.status.clear_available" : "screen.andolol.cost.none");
        }

        int missingInk = Math.max(0, costs.ink() - menu.getMagicInkCount());
        int levels = minecraft == null || minecraft.player == null ? 0 : minecraft.player.experienceLevel;
        int missingLevels = Math.max(0, costs.levels() - levels);
        boolean creative = minecraft != null && minecraft.player != null && minecraft.player.getAbilities().instabuild;
        if (!creative && (missingInk > 0 || missingLevels > 0)) {
            return Component.translatable("screen.andolol.cost.missing", missingInk, missingLevels);
        }
        return Component.translatable("screen.andolol.cost", costs.ink(), costs.levels());
    }

    private int costColor() {
        if (!menu.hasInputItem()) {
            return 0x606060;
        }

        AndololAnvilCosts costs = AndololAnvilCosts.forApply(nameBox.getValue(), loreBox.getValue(), framesBox.getValue());
        if (!costs.hasChanges()) {
            return menu.hasCustomizations() ? 0x8A6F1E : 0x606060;
        }

        boolean creative = minecraft != null && minecraft.player != null && minecraft.player.getAbilities().instabuild;
        int levels = minecraft == null || minecraft.player == null ? 0 : minecraft.player.experienceLevel;
        return creative || (menu.getMagicInkCount() >= costs.ink() && levels >= costs.levels()) ? 0x3F7F2D : 0xA03A2A;
    }
}
