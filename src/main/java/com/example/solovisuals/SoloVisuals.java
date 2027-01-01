package com.example.solovisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;

public class SoloVisuals implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register(this::onHudRender);
    }

    private void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        TextRenderer tr = client.textRenderer;

        // 1. Watermark (как в Pulse Visuals)
        int fps = client.getCurrentFps();
        int x = (int) client.player.getX();
        int y = (int) client.player.getY();
        int z = (int) client.player.getZ();
        String watermark = "SoloVisuals §7| §f" + fps + " FPS §7| §f" + x + ", " + y + ", " + z;

        int wmWidth = tr.getWidth(watermark) + 12;
        int wmHeight = 18;
        int wmX = 8;
        int wmY = 8;

        context.fill(wmX, wmY, wmX + wmWidth, wmY + wmHeight, 0xB0101018);
        context.fill(wmX, wmY, wmX + wmWidth, wmY + 2, 0xFF9D4EDD);
        context.drawTextWithShadow(tr, watermark, wmX + 6, wmY + 5, 0xFFE0AAFF);

        // 2. Target HUD при наведении на игрока или моба
        if (client.crosshairTarget instanceof EntityHitResult entityHit
                && entityHit.getEntity() instanceof LivingEntity target) {

            int screenWidth = client.getWindow().getScaledWidth();
            int screenHeight = client.getWindow().getScaledHeight();

            int hudW = 120;
            int hudH = 34;
            int hudX = screenWidth / 2 + 12;
            int hudY = screenHeight / 2 + 12;

            float hp = target.getHealth();
            float maxHp = Math.max(target.getMaxHealth(), 1.0f);
            float ratio = Math.min(Math.max(hp / maxHp, 0.0f), 1.0f);

            String name = target.getName().getString();
            String hpText = String.format("%.1f HP", hp);

            context.fill(hudX, hudY, hudX + hudW, hudY + hudH, 0xB0101018);
            context.fill(hudX, hudY, hudX + hudW, hudY + 2, 0xFFFF4D8D);

            context.drawTextWithShadow(tr, name, hudX + 6, hudY + 6, 0xFFFFFFFF);
            context.drawTextWithShadow(tr, hpText, hudX + 6, hudY + 17, 0xFFFF85B3);

            int barX = hudX + 6;
            int barY = hudY + 27;
            int barW = hudW - 12;
            context.fill(barX, barY, barX + barW, barY + 3, 0xFF2A2A35);
            context.fill(barX, barY, barX + (int) (barW * ratio), barY + 3, 0xFF9D4EDD);
        }
    }
}
