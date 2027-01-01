package com.example.solovisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

public class SoloVisuals implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register(this::onHudRender);
    }

    private void onHudRender(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        Font font = mc.font;

        // 1. Watermark (как в Pulse Visuals)
        int fps = mc.getFps();
        int x = (int) mc.player.getX();
        int y = (int) mc.player.getY();
        int z = (int) mc.player.getZ();
        String watermark = "SoloVisuals §7| §f" + fps + " FPS §7| §f" + x + ", " + y + ", " + z;

        int wmWidth = font.width(watermark) + 12;
        int wmHeight = 18;
        int wmX = 8;
        int wmY = 8;

        graphics.fill(wmX, wmY, wmX + wmWidth, wmY + wmHeight, 0xB0101018);
        graphics.fill(wmX, wmY, wmX + wmWidth, wmY + 2, 0xFF9D4EDD);
        graphics.drawString(font, watermark, wmX + 6, wmY + 5, 0xFFE0AAFF, true);

        // 2. Target HUD при наведении прицела на игрока или моба
        if (mc.hitResult instanceof EntityHitResult entityHit
                && entityHit.getEntity() instanceof LivingEntity target) {

            int screenWidth = graphics.guiWidth();
            int screenHeight = graphics.guiHeight();

            int hudW = 120;
            int hudH = 34;
            int hudX = screenWidth / 2 + 12;
            int hudY = screenHeight / 2 + 12;

            float hp = target.getHealth();
            float maxHp = Math.max(target.getMaxHealth(), 1.0f);
            float ratio = Math.min(Math.max(hp / maxHp, 0.0f), 1.0f);

            String name = target.getName().getString();
            String hpText = String.format("%.1f HP", hp);

            graphics.fill(hudX, hudY, hudX + hudW, hudY + hudH, 0xB0101018);
            graphics.fill(hudX, hudY, hudX + hudW, hudY + 2, 0xFFFF4D8D);

            graphics.drawString(font, name, hudX + 6, hudY + 6, 0xFFFFFFFF, true);
            graphics.drawString(font, hpText, hudX + 6, hudY + 17, 0xFFFF85B3, true);

            int barX = hudX + 6;
            int barY = hudY + 27;
            int barW = hudW - 12;
            graphics.fill(barX, barY, barX + barW, barY + 3, 0xFF2A2A35);
            graphics.fill(barX, barY, barX + (int) (barW * ratio), barY + 3, 0xFF9D4EDD);
        }
    }
}
