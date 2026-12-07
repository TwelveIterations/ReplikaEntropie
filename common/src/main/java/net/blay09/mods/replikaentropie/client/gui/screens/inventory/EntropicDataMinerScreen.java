package net.blay09.mods.replikaentropie.client.gui.screens.inventory;

import net.blay09.mods.replikaentropie.client.gui.components.EnergyBar;
import net.blay09.mods.replikaentropie.client.gui.components.MakeshiftPowerButton;
import net.blay09.mods.replikaentropie.menu.EntropicDataMinerMenu;
import net.blay09.mods.replikaentropie.menu.slot.ReadonlySlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

import static net.blay09.mods.replikaentropie.ReplikaEntropie.id;

public class EntropicDataMinerScreen extends AbstractContainerScreen<EntropicDataMinerMenu> {

    private static final Identifier TEXTURE = id("textures/gui/container/entropic_data_miner.png");
    private static final Identifier LEFT_WING = id("left_wing");
    private final EnergyBar energyBar = new EnergyBar(-23, 5);

    public EntropicDataMinerScreen(EntropicDataMinerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, DEFAULT_IMAGE_WIDTH, 166);
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new MakeshiftPowerButton(leftPos - 25, topPos + 96, menu.containerId, menu::isMakeshiftPsuOverheated));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);

        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
        graphics.blitSprite(GuiPipeline.TEXTURED, LEFT_WING, leftPos - 27, topPos + 1, 24, 90);
        graphics.blitSprite(GuiPipeline.TEXTURED, LEFT_WING, leftPos - 29, topPos + 92, 28, 28);
        energyBar.render(graphics, leftPos, topPos, menu.getPowerProgress());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        final var hoveredSlotWidget = getHoveredSlot();
        final var hoveredSlot = hoveredSlotWidget != null ? hoveredSlotWidget.slot() : null;
        if (energyBar.extractTooltip(graphics, font, leftPos, topPos, menu.getCurrentPower(), menu.getMaxPower())) {
            return;
        }

        if (hoveredSlot instanceof ReadonlySlot && hoveredSlot.hasItem()) {
            final var itemStack = hoveredSlot.getItem();
            graphics.setTooltipForNextFrame(font, List.of(itemStack.getHoverName()), itemStack.getTooltipImage(), graphics.mouseX(), graphics.mouseY());
            return;
        }

    }

}
