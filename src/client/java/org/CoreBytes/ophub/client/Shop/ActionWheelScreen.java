package org.CoreBytes.ophub.client.Shop;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.CoreBytes.ophub.client.BlockOverlay.OverlaySettingsScreen;
import org.CoreBytes.ophub.client.CommandsOverlay.CommandButtonScreen;
import org.CoreBytes.ophub.client.HeadTransformer.HeadTransformerScreen;
import org.CoreBytes.ophub.client.Lootbox.PrestigeBoxScreen;
import org.CoreBytes.ophub.client.Shard.ShardCalculatorScreen;

public class ActionWheelScreen extends Screen {

    // Krassere Hintergrundfarben (tieferes Blau/Lila)
    private static final int BG_TOP = 0xFF02050A;
    private static final int BG_MID = 0xFF0E162B;
    private static final int BG_BOTTOM = 0xFF02050A;

    private static final int[] ACTION_COLORS = {
        0xFF22C55E,
        0xFF60A5FA,
        0xFFF59E0B,
        0xFFF472B6,
        0xFF818CF8,
        0xFF06B6D4,
        0xFFA855F7, // Lila für Head Transformer
        0xFFF472B6, // Pink für Toggle
        0xFFF97316, // Orange für Head Scale Scope
        0xFF14B8A6  // Teal für HUD Toggle
};

    private static final String[] ACTION_LABELS = {
        "Overlay Toggle",
        "Overlay Settings",
        "Shard Calculator",
        "Cosmetic Box",
        "Schnell Texte",
        "Prefix Wheel",
        "Head Transformer",
        "Head Transform Toggle",
        "Head Scaler",
        "HUD Toggle"
    };

    private static final String[] ACTION_SUBTEXT = {
            "Block-Overlay sofort aktivieren oder deaktivieren",
            "Overlay-Farben und -Radius feinjustieren",
            "Bildschirm für den Shard-Werte-Rechner öffnen",
            "Dein Cosmetic-Box-Panel öffnen",
            "Benutzerdefinierte Befehls-Quick-Buttons öffnen",
            "Rad zur Prefix-Auswahl öffnen",
            "Deine Kopfgröße verändern",
            "Head Transformer aktivieren oder deaktivieren",
            "Head Transformer-Größe für alle Spieler umschalten",
            "OPDash HUD ein- oder ausschalten"
    };

    private final Screen parent;
    private final ButtonWidget[] actionButtons = new ButtonWidget[ACTION_LABELS.length];
    private ButtonWidget closeButton;
    private int hoveredIndex = -1;

    public ActionWheelScreen(Screen parent) {
        super(Text.literal("OPHub Action Wheel"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;
        int total = ACTION_LABELS.length;
        int minDim = Math.min(this.width, this.height);
        int radius = Math.max(120, (minDim / 2) - (total >= 10 ? 70 : 80));
        int bw = total >= 10 ? Math.max(170, minDim / 4) : Math.max(180, minDim / 4);
        int bh = 18;

        for (int i = 0; i < ACTION_LABELS.length; i++) {
            double angle = Math.toRadians(-90 + (i * (360.0 / ACTION_LABELS.length)));
            if (i == 4) {
                angle -= Math.toRadians(4.0);
            } else if (i == 5) {
                angle += Math.toRadians(4.0);
            }
            int radial = radius;
            int buttonWidth = bw;
            if (i == 4 || i == 5) {
                buttonWidth = Math.max(120, bw - 12);
            }
            int bx = cx + (int) Math.round(Math.cos(angle) * radial) - (buttonWidth / 2);
            int by = cy + (int) Math.round(Math.sin(angle) * radial) - (bh / 2);
            int idx = i;
            actionButtons[i] = this.addDrawableChild(ButtonWidget.builder(Text.literal(ACTION_LABELS[i]), b -> runAction(idx))
                    .dimensions(bx, by, buttonWidth, bh)
                    .build());
        }

        closeButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> this.close())
                .dimensions(this.width - 112, 12, 96, 20)
                .build());

        refreshButtons();
    }

    @Override
    public void tick() {
        refreshButtons();
        super.tick();
    }

    @Override
    public void render(DrawContext drawContext, int mouseX, int mouseY, float delta) {
        int cx = this.width / 2;
        int cy = this.height / 2;
        int minDim = Math.min(this.width, this.height);
        float scale = Math.max(0.7f, Math.min(1.1f, minDim / 720.0f));
        int topBar = Math.round(36 * scale);
        int bottomBar = Math.round(26 * scale);

        long now = System.currentTimeMillis();
        float spinSlow = (now % 14000L) / 14000.0f;
        float spinFast = (now % 6500L) / 6500.0f;
        float pulse = 0.5f + (0.5f * (float) Math.sin((now % 3000L) / 3000.0f * (Math.PI * 2.0)));
        float flowPhase = (now % 7000L) / 7000.0f;

        // Hintergrund
        drawContext.fillGradient(0, 0, this.width, this.height, BG_TOP, BG_MID);
        drawContext.fillGradient(0, this.height / 2, this.width, this.height, BG_MID, BG_BOTTOM);

        // Header/Footer Balken - etwas transparenter und dunkler
        drawContext.fill(0, 0, this.width, topBar, 0x50000000);
        drawContext.fill(0, this.height - bottomBar, this.width, this.height, 0x50000000);
        drawContext.drawBorder(0, 0, this.width, topBar, 0x664B8CD6);
        drawContext.drawBorder(0, this.height - bottomBar, this.width, bottomBar, 0x554B8CD6);

        // Ringe - Heller und dicker für "krasseren" Look
        drawRing(drawContext, cx, cy, Math.round(224 * scale), 0x402D4E7A, Math.max(1, Math.round(3 * scale)));
        drawRing(drawContext, cx, cy, Math.round(198 * scale), 0x60427FBF, Math.max(1, Math.round(3 * scale)));
        drawRing(drawContext, cx, cy, Math.round(172 * scale), 0x8068D3F7, Math.max(1, Math.round(2 * scale)));

        // Arcs - Mehr Deckkraft
        drawSweepArc(drawContext, cx, cy, Math.round(210 * scale), spinSlow, 0.20f, 0xAA76C9FF);
        drawSweepArc(drawContext, cx, cy, Math.round(186 * scale), 1.0f - spinFast, 0.16f, 0x88B8FFD6);
        drawSweepArc(drawContext, cx, cy, Math.round(160 * scale), spinFast, 0.12f, 0x77F9BAFF);

        drawOrbitDots(drawContext, cx, cy, Math.round(196 * scale), spinSlow, 0xAAA6E3FF);
        drawOrbitDots(drawContext, cx, cy, Math.round(174 * scale), spinFast, 0x99CBFFC3);

        // Zentrum - Dunkler und definierter
        drawFilledCircle(drawContext, cx, cy, Math.round(76 * scale), 0x990F233D);
        drawFilledCircle(drawContext, cx, cy, Math.round(62 * scale), 0xCC173152);
        drawFilledCircle(drawContext, cx, cy, Math.round(46 * scale), 0xFF1E446B);
        drawRing(drawContext, cx, cy, Math.round(49 * scale), 0xCC7AC7FF, Math.max(1, Math.round(2 * scale)));

        hoveredIndex = -1;
        for (int i = 0; i < actionButtons.length; i++) {
            ButtonWidget button = actionButtons[i];
            if (button == null) {
                continue;
            }

            int accent = ACTION_COLORS[i];
            int padX = 6;
            int padY = 5;
            if (i == 4 || i == 5) {
                padX = 2;
            }
            int x1 = button.getX() - padX;
            int y1 = button.getY() - padY;
            int x2 = button.getX() + button.getWidth() + padX;
            int y2 = button.getY() + button.getHeight() + padY;

            boolean hovered = mouseX >= x1 && mouseX <= x2 && mouseY >= y1 && mouseY <= y2;
            if (hovered) {
                hoveredIndex = i;
            }

            // Button Styling - Schärfer, weniger "glassy"
            int glass = hovered ? withAlpha(accent, 120) : withAlpha(accent, 60);
            int border = hovered ? withAlpha(accent, 255) : withAlpha(accent, 180);
            int shadow = hovered ? 0xFF101E30 : 0xCC0B1624;

            drawContext.fill(x1 + 2, y1 + 2, x2 + 2, y2 + 2, shadow);
            drawContext.fill(x1, y1, x2, y2, 0xE60A1422); // Fast undurchsichtig
            drawContext.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, glass);
            drawContext.drawBorder(x1, y1, x2 - x1, y2 - y1, border);

            int tx = button.getX() + (button.getWidth() / 2);
            int ty = button.getY() + (button.getHeight() / 2);
            drawLine(drawContext, cx, cy, tx, ty, withAlpha(accent, hovered ? 255 : 140));

            if (hovered) {
                drawRing(drawContext, tx, ty, 4, withAlpha(accent, 255), 2);
            }
        }

        super.render(drawContext, mouseX, mouseY, delta);

        drawContext.getMatrices().push();
        drawContext.getMatrices().translate(0.0f, 0.0f, 360.0f);

        drawCentered(drawContext, Text.literal("OPHub Action Wheel"), cx, topBar + 6, 0xFFFFFFFF);

        drawCentered(drawContext, Text.literal("Overlay: " + (org.CoreBytes.ophub.client.OphubClient.overlayEnabled ? "ON" : "OFF")), cx, cy + Math.round(70 * scale), 0xFFE2EEFC);
        drawCentered(drawContext, Text.literal("HUD: " + (org.CoreBytes.ophub.client.OphubClient.hud != null && org.CoreBytes.ophub.client.OphubClient.hud.isHudEnabled() ? "ON" : "OFF")), cx, cy + Math.round(83 * scale), 0xFFCFF7FF);

        if (hoveredIndex >= 0) {
            drawHoverTooltip(drawContext, actionButtons[hoveredIndex], ACTION_SUBTEXT[hoveredIndex]);
        }

        int pulseAlpha = 160 + (int) Math.round(pulse * 95.0f);
        drawCentered(drawContext, Text.literal(" "), cx, cy - Math.round(12 * scale), withAlpha(0xB8E7FF, pulseAlpha));

        // Labels ohne Glow
        for (int i = 0; i < actionButtons.length; i++) {
            ButtonWidget b = actionButtons[i];
            if (b == null) {
                continue;
            }
            int accent = ACTION_COLORS[i];
            int core = mixRgb(accent, 0xFFFFFF, i == hoveredIndex ? 0.45f : 0.32f);
            float intensity = i == hoveredIndex ? 1.0f : 0.8f; // Heller
            int labelY = b.getY() + Math.max(0, (b.getHeight() - this.textRenderer.fontHeight) / 2);
            drawNeonLabel(
                    drawContext,
                    getActionLabel(i),
                    b.getX() + (b.getWidth() / 2),
                    labelY,
                    accent,
                    core,
                    intensity,
                    flowPhase
            );
        }

        if (closeButton != null) {
            int labelY = closeButton.getY() + Math.max(0, (closeButton.getHeight() - this.textRenderer.fontHeight) / 2);
            drawNeonLabel(
                    drawContext,
                    "Close",
                    closeButton.getX() + (closeButton.getWidth() / 2),
                    labelY,
                    0x8BC9FF,
                    0xE9F6FF,
                    0.9f,
                    flowPhase
            );
        }

        drawContext.getMatrices().pop();
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private void refreshButtons() {
        for (ButtonWidget button : actionButtons) {
            if (button != null) {
                button.setMessage(Text.literal(""));
            }
        }
        if (closeButton != null) {
            closeButton.setMessage(Text.literal(""));
        }
    }

    private String getActionLabel(int index) {
        if (index == 0) {
            return "Overlay Toggle (" + (org.CoreBytes.ophub.client.OphubClient.overlayEnabled ? "ON" : "OFF") + ")";
        }
        if (index == 7) {
            return "Head Transform Toggle (" + (org.CoreBytes.ophub.client.OphubClient.headTransformEnabled ? "ON" : "OFF") + ")";
        }
        if (index == 8) {
            return "Head Scale Ziel (" + (org.CoreBytes.ophub.client.OphubClient.headScaleAllPlayers ? "ALL" : "ME") + ")";
        }
        if (index == 9) {
            return "HUD Toggle (" + (org.CoreBytes.ophub.client.OphubClient.hud != null && org.CoreBytes.ophub.client.OphubClient.hud.isHudEnabled() ? "ON" : "OFF") + ")";
        }
        if (index < 0 || index >= ACTION_LABELS.length) {
            return "";
        }
        return ACTION_LABELS[index];
    }

    private void runAction(int index) {
        if (this.client == null) {
            return;
        }

        switch (index) {
            case 0 -> org.CoreBytes.ophub.client.OphubClient.overlayEnabled = !org.CoreBytes.ophub.client.OphubClient.overlayEnabled;
            case 1 -> this.client.setScreen(new OverlaySettingsScreen(this, org.CoreBytes.ophub.client.OphubClient.shardsConfig));
            case 2 -> this.client.setScreen(new ShardCalculatorScreen());
            case 3 -> this.client.setScreen(new PrestigeBoxScreen());
            case 4 -> this.client.setScreen(new CommandButtonScreen(org.CoreBytes.ophub.client.OphubClient.shardsConfig));
            case 5 -> {
                if (org.CoreBytes.ophub.client.OphubClient.shardsConfig != null && org.CoreBytes.ophub.client.OphubClient.shardsConfig.isShopNamePrefixOwned()) {
                    this.client.setScreen(new PrefixWheelScreen(this));
                } else if (this.client.player != null) {
                    this.client.player.sendMessage(Text.literal("Du musst zuerst einen Prefix kaufen."), true);
                }
            }
            case 6 -> this.client.setScreen(new HeadTransformerScreen(this));
            case 7 -> {
                org.CoreBytes.ophub.client.OphubClient.headTransformEnabled = !org.CoreBytes.ophub.client.OphubClient.headTransformEnabled;
                if (org.CoreBytes.ophub.client.OphubClient.shardsConfig != null) {
                    org.CoreBytes.ophub.client.OphubClient.shardsConfig.setHeadTransformEnabled(org.CoreBytes.ophub.client.OphubClient.headTransformEnabled);
                }
            }
            case 8 -> {
                org.CoreBytes.ophub.client.OphubClient.headScaleAllPlayers = !org.CoreBytes.ophub.client.OphubClient.headScaleAllPlayers;
                if (org.CoreBytes.ophub.client.OphubClient.shardsConfig != null) {
                    org.CoreBytes.ophub.client.OphubClient.shardsConfig.setHeadScaleAllPlayers(org.CoreBytes.ophub.client.OphubClient.headScaleAllPlayers);
                }
            }
            case 9 -> {
                if (org.CoreBytes.ophub.client.OphubClient.hud != null) {
                    org.CoreBytes.ophub.client.OphubClient.hud.toggleHUD();
                }
            }
            default -> {
            }
        }

        refreshButtons();
    }

    private void drawCentered(DrawContext ctx, Text text, int cx, int y, int color) {
        int x = cx - (this.textRenderer.getWidth(text) / 2);
        ctx.drawText(this.textRenderer, text, x, y, color, false);
    }

    private void drawFilledCircle(DrawContext ctx, int cx, int cy, int radius, int color) {
        for (int y = -radius; y <= radius; y++) {
            int width = (int) Math.sqrt((radius * radius) - (y * y));
            ctx.fill(cx - width, cy + y, cx + width + 1, cy + y + 1, color);
        }
    }

    private void drawRing(DrawContext ctx, int cx, int cy, int radius, int color, int thickness) {
        for (int r = radius - thickness; r <= radius + thickness; r++) {
            for (int deg = 0; deg < 360; deg += 2) {
                double a = Math.toRadians(deg);
                int x = cx + (int) Math.round(Math.cos(a) * r);
                int y = cy + (int) Math.round(Math.sin(a) * r);
                ctx.fill(x, y, x + 1, y + 1, color);
            }
        }
    }

    private void drawSweepArc(DrawContext ctx, int cx, int cy, int radius, float progress, float width, int color) {
        int startDeg = (int) Math.round((progress * 360.0f) % 360.0f);
        int arcDeg = Math.max(4, (int) Math.round(width * 360.0f));
        for (int d = 0; d < arcDeg; d++) {
            int deg = (startDeg + d) % 360;
            double a = Math.toRadians(deg);
            int x = cx + (int) Math.round(Math.cos(a) * radius);
            int y = cy + (int) Math.round(Math.sin(a) * radius);
            ctx.fill(x - 1, y - 1, x + 2, y + 2, color);
        }
    }

    private void drawOrbitDots(DrawContext ctx, int cx, int cy, int radius, float progress, int color) {
        for (int i = 0; i < 12; i++) {
            float step = i / 12.0f;
            double a = Math.toRadians((progress + step) * 360.0f);
            int x = cx + (int) Math.round(Math.cos(a) * radius);
            int y = cy + (int) Math.round(Math.sin(a) * radius);
            ctx.fill(x - 1, y - 1, x + 2, y + 2, color);
        }
    }

    private void drawLine(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        int sx = x1 < x2 ? 1 : -1;
        int sy = y1 < y2 ? 1 : -1;
        int err = dx - dy;

        int x = x1;
        int y = y1;
        while (true) {
            ctx.fill(x, y, x + 1, y + 1, color);
            if (x == x2 && y == y2) {
                break;
            }
            int e2 = err * 2;
            if (e2 > -dy) {
                err -= dy;
                x += sx;
            }
            if (e2 < dx) {
                err += dx;
                y += sy;
            }
        }
    }

    private void drawHoverTooltip(DrawContext ctx, ButtonWidget anchor, String hint) {
        if (anchor == null || hint == null || hint.isBlank()) {
            return;
        }
        int padding = 6;
        int textWidth = this.textRenderer.getWidth(hint);
        int w = textWidth + (padding * 2);
        int h = 18;
        int x = anchor.getX() + (anchor.getWidth() / 2) - (w / 2);
        int y = anchor.getY() - h - 8;

        if (x < 8) x = 8;
        if (x + w > this.width - 8) x = this.width - 8 - w;
        if (y < 40) y = anchor.getY() + anchor.getHeight() + 8;

        ctx.fill(x, y, x + w, y + h, 0xCC0E1A2A);
        ctx.drawBorder(x, y, w, h, 0xAA63A4DE);
        ctx.drawText(this.textRenderer, Text.literal(hint), x + padding, y + 5, 0xFFD9E9FA, false);
    }

    private void drawNeonLabel(DrawContext ctx, String text, int centerX, int y, int glowRgb, int coreRgb, float intensity, float flowPhase) {
        if (text == null || text.isBlank()) {
            return;
        }
        // Glow entfernt, stattdessen scharfer Text mit Schatten
        int x = centerX - (this.textRenderer.getWidth(text) / 2);
        int color = withAlpha(coreRgb, (int)(255 * intensity));
        
        // Einfacher Schatten für Lesbarkeit
        ctx.drawText(this.textRenderer, Text.literal(text), x + 1, y + 1, 0xFF000000, false);
        ctx.drawText(this.textRenderer, Text.literal(text), x, y, color, false);
    }

    private String fitLabel(String text, int maxWidth) {
        if (text == null) {
            return "";
        }
        if (maxWidth <= 0) {
            return "";
        }
        if (this.textRenderer.getWidth(text) <= maxWidth) {
            return text;
        }
        String suffix = "";
        int suffixWidth = this.textRenderer.getWidth(suffix);
        if (suffixWidth >= maxWidth) {
            return "";
        }
        int end = text.length();
        while (end > 0) {
            String candidate = text.substring(0, end).trim() + suffix;
            if (this.textRenderer.getWidth(candidate) <= maxWidth) {
                return candidate;
            }
            end--;
        }
        return "";
    }

    private int mixRgb(int from, int to, float t) {
        float clamped = Math.max(0.0f, Math.min(1.0f, t));
        int fr = (from >> 16) & 0xFF;
        int fg = (from >> 8) & 0xFF;
        int fb = from & 0xFF;
        int tr = (to >> 16) & 0xFF;
        int tg = (to >> 8) & 0xFF;
        int tb = to & 0xFF;

        int r = Math.round(fr + ((tr - fr) * clamped));
        int g = Math.round(fg + ((tg - fg) * clamped));
        int b = Math.round(fb + ((tb - fb) * clamped));
        return (r << 16) | (g << 8) | b;
    }

    private int withAlpha(int rgb, int alpha) {
        return ((alpha & 0xFF) << 24) | (rgb & 0x00FFFFFF);
    }
}
