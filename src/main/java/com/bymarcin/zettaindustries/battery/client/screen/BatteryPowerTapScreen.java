package com.bymarcin.zettaindustries.battery.client.screen;

import com.bymarcin.zettaindustries.ZettaIndustries;
import com.bymarcin.zettaindustries.battery.menu.BatteryPowerTapMenu;
import com.bymarcin.zettaindustries.battery.network.SetPowerTapPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public class BatteryPowerTapScreen extends AbstractContainerScreen<BatteryPowerTapMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            ZettaIndustries.MOD_ID,
            "textures/gui/battery/guicube.png"
    );
    private static final int[] STEPS = {1, 10, 100, 1_000, 10_000, 100_000};
    private EditBox label;

    public BatteryPowerTapScreen(BatteryPowerTapMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 236;
        imageHeight = 118;
    }

    @Override
    protected void init() {
        super.init();
        label = new EditBox(font, leftPos + 51, topPos + 7, imageWidth - 61, 14, Component.literal("Name"));
        label.setMaxLength(64);
        label.setValue(menu.getLabel());
        addRenderableWidget(label);

        for (int i = 0; i < STEPS.length; i++) {
            int x = leftPos + 5 + i * 38;
            int width = 36;
            addTransferButton(x, topPos + 30, width, "+" + stepLabel(STEPS[i]), STEPS[i]);
            addTransferButton(x, topPos + 84, width, "-" + stepLabel(STEPS[i]), -STEPS[i]);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (label != null && label.isFocused()) {
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                sendUpdate(menu.getTransferCurrent());
                label.setFocused(false);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                sendUpdate(menu.getTransferCurrent());
                onClose();
                return true;
            }
            return label.keyPressed(keyCode, scanCode, modifiers) || keyCode != GLFW.GLFW_KEY_ESCAPE;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (label != null && label.isFocused()) {
            return label.charTyped(codePoint, modifiers);
        }
        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public void removed() {
        sendUpdate(menu.getTransferCurrent());
        super.removed();
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF555555);
        graphics.fill(leftPos + 4, topPos + 4, leftPos + imageWidth - 4, topPos + imageHeight - 4, 0xFFC6C6C6);
        graphics.fill(leftPos + 4, topPos + 4, leftPos + imageWidth - 4, topPos + 5, 0xFFFFFFFF);
        graphics.fill(leftPos + 4, topPos + 4, leftPos + 5, topPos + imageHeight - 4, 0xFFFFFFFF);
        graphics.fill(leftPos + 4, topPos + imageHeight - 5, leftPos + imageWidth - 4, topPos + imageHeight - 4, 0xFF555555);
        graphics.fill(leftPos + imageWidth - 5, topPos + 4, leftPos + imageWidth - 4, topPos + imageHeight - 4, 0xFF555555);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, "Name:", 10, 10, 0x000000, false);
        graphics.drawString(font, "Current transfer: " + menu.getTransferCurrent() + " FE/t", 10, 58, 0x000000, false);
        graphics.drawString(font, "Max: " + menu.getTransferMax() + " FE/t", 10, 70, 0x000000, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    private void addTransferButton(int x, int y, int width, String text, int delta) {
        addRenderableWidget(Button.builder(Component.literal(text), button -> sendUpdate(menu.getTransferCurrent() + delta))
                .bounds(x, y, width, 20)
                .build());
    }

    private void sendUpdate(int transfer) {
        String newLabel = label == null ? menu.getLabel() : label.getValue();
        menu.setLabel(newLabel);
        int clampedTransfer = Math.max(0, Math.min(transfer, menu.getTransferMax()));
        menu.setTransferCurrent(clampedTransfer);
        PacketDistributor.sendToServer(new SetPowerTapPayload(menu.getPowerTapPos(), clampedTransfer, newLabel));
    }

    private static String stepLabel(int step) {
        return step >= 1_000 ? (step / 1_000) + "K" : Integer.toString(step);
    }
}
