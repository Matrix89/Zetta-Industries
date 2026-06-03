package com.bymarcin.zettaindustries.battery.client.screen;

import com.bymarcin.zettaindustries.ZettaIndustries;
import com.bymarcin.zettaindustries.battery.menu.BatteryControllerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class BatteryControllerScreen extends AbstractContainerScreen<BatteryControllerMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            ZettaIndustries.MOD_ID,
            "textures/gui/battery/bb_gui.png"
    );

    public BatteryControllerScreen(BatteryControllerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 256;
        imageHeight = 170;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        long capacity = menu.getCapacity();
        long stored = menu.getStoredEnergy();
        int filled = capacity <= 0L ? 0 : (int) Math.round((stored / (double) capacity) * 141.0D);
        graphics.blit(TEXTURE, leftPos + 50, topPos + 14, 0, 175, Math.min(filled, 141), 71);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        long capacity = menu.getCapacity();
        long stored = menu.getStoredEnergy();
        int percent = capacity <= 0L ? 0 : (int) Math.round((stored / (double) capacity) * 100.0D);
        graphics.drawString(font, "Stored: " + formatEnergy(stored) + " (" + percent + "%)", 50, 118, 0x000000, false);
        graphics.drawString(font, "Capacity: " + formatEnergy(capacity), 50, 128, 0x000000, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    private static String formatEnergy(long energy) {
        if (energy >= 1_000_000_000L) {
            return String.format("%.1f GFE", energy / 1_000_000_000.0D);
        }
        if (energy >= 1_000_000L) {
            return String.format("%.1f MFE", energy / 1_000_000.0D);
        }
        if (energy >= 1_000L) {
            return String.format("%.1f kFE", energy / 1_000.0D);
        }
        return energy + " FE";
    }
}
