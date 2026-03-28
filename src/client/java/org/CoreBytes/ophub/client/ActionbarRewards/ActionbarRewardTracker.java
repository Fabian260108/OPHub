package org.CoreBytes.ophub.client.ActionbarRewards;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.util.math.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RotationAxis;
import org.CoreBytes.ophub.client.OPDashHUD.OPDashHUD;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ActionbarRewardTracker {
    private static final Pattern XP_PATTERN = Pattern.compile("([+\\-]?\\s*[\\d.,]+)\\s*XP", Pattern.CASE_INSENSITIVE);
    private static final Pattern MONEY_PATTERN = Pattern.compile("([+\\-]?\\s*[\\d.,]+)\\s*\\$", Pattern.CASE_INSENSITIVE);
    private static final int DISPLAY_TICKS = 40;
    private static final int ACTION_WINDOW_TICKS = 60;
    private static final int RECENT_BLOCK_TICKS = 80;
    private static final int COLOR_XP = 0xFFF2E96B;
    private static final int COLOR_MONEY = 0xFF4DD76E;

    private int xpAmount = 0;
    private double moneyAmount = 0.0;
    private int ticksRemaining = 0;
    private BlockPos lastBlockPos = null;
    private int lastBlockAgeTicks = RECENT_BLOCK_TICKS + 1;
    private int actionWindowTicks = 0;
    private int pendingTicks = 0;
    private int pendingXp = 0;
    private double pendingMoney = 0.0;

    public String filterActionbarMessage(String rawMessage, MinecraftClient client) {
        if (rawMessage == null) {
            return null;
        }

        String cleaned = stripFormatting(rawMessage);
        Matcher xpMatcher = XP_PATTERN.matcher(cleaned);
        Matcher moneyMatcher = MONEY_PATTERN.matcher(cleaned);

        boolean found = false;
        int parsedXp = 0;
        double parsedMoney = 0.0;

        if (xpMatcher.find()) {
            parsedXp = (int) Math.round(parseNumber(xpMatcher.group(1)));
            found = true;
        }

        if (moneyMatcher.find()) {
            parsedMoney = parseNumber(moneyMatcher.group(1));
            found = true;
        }

        if (!found) {
            return null;
        }

        if (actionWindowTicks > 0 || lastBlockAgeTicks <= RECENT_BLOCK_TICKS) {
            addReward(parsedXp, parsedMoney, client);
        } else {
            pendingXp += parsedXp;
            pendingMoney += parsedMoney;
            pendingTicks = ACTION_WINDOW_TICKS;
        }

        String filtered = XP_PATTERN.matcher(cleaned).replaceAll("");
        filtered = MONEY_PATTERN.matcher(filtered).replaceAll("");
        filtered = filtered.replaceAll("\\s{2,}", " ").trim();

        return filtered;
    }

    public void tick() {
        if (ticksRemaining > 0) {
            ticksRemaining--;
        }
        if (actionWindowTicks > 0) {
            actionWindowTicks--;
        }
        if (pendingTicks > 0) {
            pendingTicks--;
        }
        if (lastBlockPos != null && lastBlockAgeTicks <= RECENT_BLOCK_TICKS + 20) {
            lastBlockAgeTicks++;
        }
    }

    public void onBlockAction(BlockPos pos) {
        if (pos != null) {
            lastBlockPos = pos.toImmutable();
            lastBlockAgeTicks = 0;
        }
        actionWindowTicks = ACTION_WINDOW_TICKS;
        if (pendingTicks > 0) {
            addReward(pendingXp, pendingMoney, MinecraftClient.getInstance());
            pendingTicks = 0;
            pendingXp = 0;
            pendingMoney = 0.0;
        }
    }

    public void renderWorld(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (ticksRemaining <= 0 || lastBlockPos == null) {
            return;
        }

        if (xpAmount == 0 && Math.abs(moneyAmount) < 0.0001) {
            return;
        }

        if (client.world == null) {
            return;
        }

        String xpText = xpAmount != 0 ? formatSignedInt(xpAmount) + " XP" : null;
        String moneyText = Math.abs(moneyAmount) >= 0.0001 ? formatSignedMoney(moneyAmount) + "$" : null;

        if (xpText == null && moneyText == null) {
            return;
        }

        TextRenderer textRenderer = client.textRenderer;
        int xpWidth = xpText != null ? textRenderer.getWidth(xpText) : 0;
        int moneyWidth = moneyText != null ? textRenderer.getWidth(moneyText) : 0;
        int spacing = (xpText != null && moneyText != null) ? 6 : 0;
        int totalWidth = xpWidth + moneyWidth + spacing;

        Vec3d camPos = context.camera().getPos();
        double baseX = lastBlockPos.getX() + 0.5;
        double baseY = lastBlockPos.getY() + 1.3 + (float) (DISPLAY_TICKS - ticksRemaining) * 0.012f;
        double baseZ = lastBlockPos.getZ() + 0.5;

        double dx = baseX - camPos.x;
        double dy = baseY - camPos.y;
        double dz = baseZ - camPos.z;
        MatrixStack matrices = context.matrixStack();
        matrices.push();
        matrices.translate(dx, dy, dz);
        float yaw = context.camera().getYaw();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));

        float scale = 0.025f;
        matrices.scale(-scale, -scale, scale);

        float x = -totalWidth / 2.0f;
        int alpha = Math.min(255, 140 + ticksRemaining * 3);
        int xpColor = (alpha << 24) | (COLOR_XP & 0x00FFFFFF);
        int moneyColor = (alpha << 24) | (COLOR_MONEY & 0x00FFFFFF);

        VertexConsumerProvider consumers = context.consumers();
        int light = 0xF000F0;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();

        if (xpText != null) {
            textRenderer.draw(Text.literal(xpText), x, 0.0f, xpColor, true,
                    matrices.peek().getPositionMatrix(), consumers, TextRenderer.TextLayerType.SEE_THROUGH, 0, light);
            x += xpWidth + spacing;
        }

        if (moneyText != null) {
            textRenderer.draw(Text.literal(moneyText), x, 0.0f, moneyColor, true,
                    matrices.peek().getPositionMatrix(), consumers, TextRenderer.TextLayerType.SEE_THROUGH, 0, light);
        }
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        matrices.pop();
    }

    private void addReward(int parsedXp, double parsedMoney, MinecraftClient client) {
        if (lastBlockPos == null) {
            return;
        }
        if (ticksRemaining > 0) {
            xpAmount += parsedXp;
            moneyAmount += parsedMoney;
        } else {
            xpAmount = parsedXp;
            moneyAmount = parsedMoney;
        }
        ticksRemaining = DISPLAY_TICKS;
    }

    private static String formatSignedInt(int value) {
        return value >= 0 ? "+" + value : Integer.toString(value);
    }

    private static String formatSignedMoney(double value) {
        String formatted = OPDashHUD.formatMoney(Math.abs(value));
        return value >= 0 ? "+" + formatted : "-" + formatted;
    }

    private static double parseNumber(String input) {
        if (input == null || input.isEmpty()) {
            return 0.0;
        }
        String normalized = input.replace(".", "").replace(",", ".");
        try {
            return Double.parseDouble(normalized);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private static String stripFormatting(String text) {
        String cleaned = text;
        cleaned = cleaned.replaceAll("§.", "");
        cleaned = cleaned.replaceAll("§.", "");
        cleaned = cleaned.replaceAll("§.", "");
        cleaned = cleaned.replaceAll("Â§.", "");
        cleaned = cleaned.replaceAll("Ã‚Â§.", "");
        return cleaned;
    }

}
