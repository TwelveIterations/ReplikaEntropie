package net.blay09.mods.replikaentropie.client.gui.components;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.replikaentropie.network.protocol.MakeshiftPowerMessage;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.util.function.BooleanSupplier;

import static net.blay09.mods.replikaentropie.ReplikaEntropie.id;

public class MakeshiftPowerButton extends ImageButton {
    private static final WidgetSprites SPRITES = new WidgetSprites(id("makeshift_psu_button"), id("makeshift_psu_button_highlighted"));
    private static final WidgetSprites OVERHEATED_SPRITES = new WidgetSprites(id("makeshift_psu_button_overheated"));
    private static final Component MESSAGE = Component.translatable("gui.replikaentropie.makeshift_psu");

    public static final int WIDTH = 20;
    public static final int HEIGHT = 20;

    private final int containerId;
    private final BooleanSupplier overheated;
    private int soundCounter;

    public MakeshiftPowerButton(int x, int y, int containerId, BooleanSupplier overheated) {
        super(x, y, WIDTH, HEIGHT, SPRITES, _ -> {
        }, MESSAGE);
        this.containerId = containerId;
        this.overheated = overheated;
        setTooltip(Tooltip.create(MESSAGE));
    }

    @Override
    public void onPress(InputWithModifiers input) {
        if (!isOverheated()) {
            Balm.networking().sendToServer(new MakeshiftPowerMessage(containerId));
        }
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
        if (isOverheated()) {
            soundManager.play(SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.get(SoundEvents.FIRE_EXTINGUISH.location()).orElseThrow(), 0.9f + (float) (Math.random() * 0.2f), 0.35f));
            return;
        }

        soundManager.play(SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.get((soundCounter % 2 == 0 ? SoundEvents.PISTON_EXTEND : SoundEvents.PISTON_CONTRACT).location()).orElseThrow(), (float) (0.8f + Math.random() * 0.4f), 0.25f));
        soundManager.play(SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.get(SoundEvents.FLINTANDSTEEL_USE.location()).orElseThrow(), (float) (0.8f + Math.random() * 0.4f), 0.25f));
        soundManager.play(SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.get(SoundEvents.REDSTONE_TORCH_BURNOUT.location()).orElseThrow(), 1f + (float) (0.8f + Math.random() * 0.4f), 0.25f));
        soundCounter++;
    }

    @Override
    public void extractContents(GuiGraphicsExtractor guiGraphics) {
        final var sprites = isOverheated() ? OVERHEATED_SPRITES : SPRITES;
        guiGraphics.blitSprite(GuiPipeline.TEXTURED, sprites.get(isActive(), isHighlighted()), getX(), getY(), width, height);
    }

    private boolean isOverheated() {
        return overheated.getAsBoolean();
    }
}
