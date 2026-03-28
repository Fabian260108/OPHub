package org.CoreBytes.ophub.client.Shop;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.CoreBytes.ophub.client.Config.ConfigManager;
import org.CoreBytes.ophub.client.NameTag.NameSymbolUtil;

public class PrefixWheelScreen extends Screen {

    private static final int BG_TOP = 0xFF040913;
    private static final int BG_MID = 0xFF0A1425;
    private static final int BG_BOTTOM = 0xFF05080F;

    private static final String[] STYLES = {
            "rainbow", "pinkwhite", "purplered", "bluewhite", "roseviolet"
    };

    private static final String[] LABELS = {
            "Lime -> Gold", "Pink -> White", "Purple -> Red", "Blue -> White", "Rose -> Violet"
    };

    private static final int[] STYLE_COLORS = {
            0xFF9ED34D,
            0xFFF1A8D3,
            0xFFDD5BE0,
            0xFF42C8FF,
            0xFFB5A7FF
    };

    private final Screen parent;
    private final ButtonWidget[] styleButtons = new ButtonWidget[STYLES.length];

    private ButtonWidget closeButton;
    private ButtonWidget unequipButton;

    public PrefixWheelScreen(Screen parent) {
        super(Text.literal("Prefix Wheel"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;

        int buttonW = 158;
        int buttonH = 20;
        int radius = 142;

        for (int i = 0; i < STYLES.length; i++) {
            double angle = Math.toRadians((-90) + (i * 72));
            int bx = cx + (int) Math.round(Math.cos(angle) * radius) - (buttonW / 2);
            int by = cy + (int) Math.round(Math.sin(angle) * radius) - (buttonH / 2);

            int index = i;
            styleButtons[i] = this.addDrawableChild(ButtonWidget.builder(Text.literal(LABELS[i]), b -> applyStyle(STYLES[index]))
                    .dimensions(bx, by, buttonW, buttonH)
                    .build());
        }

        closeButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
                .dimensions(cx - 50, cy - 10, 100, 20)
                .build());
        unequipButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Unequip"), b -> unequipStyle())
                .dimensions(cx - 50, cy + 16, 100, 20)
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
        long now = System.currentTimeMillis();
        float t = (now % 8000L) / 8000.0f;

        drawContext.fillGradient(0, 0, this.width, this.height, BG_TOP, BG_MID);
        drawContext.fillGradient(0, this.height / 2, this.width, this.height, BG_MID, BG_BOTTOM);

        drawContext.fill(0, 0, this.width, 26, 0x55162B46);
        drawContext.fill(0, this.height - 24, this.width, this.height, 0x33162B46);

        drawAuraRing(drawContext, cx, cy, 188, 0x222A6BB4);
        drawAuraRing(drawContext, cx, cy, 166, 0x332C8AF0);
        drawAuraRing(drawContext, cx, cy, 146, 0x443CC8FF);

        int pulse = (int) (Math.sin(t * Math.PI * 2.0) * 8.0);
        drawFilledCircle(drawContext, cx, cy, 74 + pulse, 0x181F5C92);
        drawFilledCircle(drawContext, cx, cy, 64, 0xCC12243A);
        drawFilledCircle(drawContext, cx, cy, 49, 0xEE1E3857);

        for (int i = 0; i < styleButtons.length; i++) {
            ButtonWidget button = styleButtons[i];
            if (button == null) {
                continue;
            }

            int bx1 = button.getX() - 4;
            int by1 = button.getY() - 4;
            int bx2 = button.getX() + button.getWidth() + 4;
            int by2 = button.getY() + 24;

            boolean hovered = mouseX >= bx1 && mouseX <= bx2 && mouseY >= by1 && mouseY <= by2;
            int accent = STYLE_COLORS[i];
            int panel = hovered ? withAlpha(accent, 74) : withAlpha(accent, 42);
            int border = hovered ? withAlpha(accent, 220) : withAlpha(accent, 130);

            drawContext.fill(bx1, by1, bx2, by2, 0xC70B1422);
            drawContext.fill(bx1 + 1, by1 + 1, bx2 - 1, by2 - 1, panel);
            drawContext.drawBorder(bx1, by1, bx2 - bx1, by2 - by1, border);

            int tx = button.getX() + (button.getWidth() / 2);
            int ty = button.getY() + (button.getHeight() / 2);
            drawConnector(drawContext, cx, cy, tx, ty, withAlpha(accent, hovered ? 170 : 110));
        }

        drawOrbitDots(drawContext, cx, cy, 108, t, 0xAA7DD3FF);
        drawOrbitDots(drawContext, cx, cy, 128, (t + 0.22f) % 1.0f, 0x88FFD28C);

        super.render(drawContext, mouseX, mouseY, delta);

        drawContext.getMatrices().push();
        drawContext.getMatrices().translate(0.0f, 0.0f, 350.0f);

        drawCenteredText(drawContext, Text.literal("Prefix Wheel"), cx, cy - 212, 0xFFE8F1FF);
        drawCenteredText(drawContext, Text.literal("Wähle einen gekauften Style"), cx, cy - 197, 0xFF9EC5EA);

        String playerName = this.client != null && this.client.player != null
                ? this.client.player.getName().getString()
                : "Player";
        String style = org.CoreBytes.ophub.client.OphubClient.shardsConfig != null ? org.CoreBytes.ophub.client.OphubClient.shardsConfig.getShopNamePrefixStyle() : "rainbow";

        drawCenteredText(drawContext, NameSymbolUtil.createPreviewLabelForStyle(playerName, style), cx, cy - 175, 0xFFFFFFFF);
        drawCenteredText(drawContext, Text.literal("Aktiv: " + getCurrentStyleLabel()), cx, cy + 68, 0xFFD5E4F4);

        drawContext.fill(cx - 126, cy + 82, cx + 126, cy + 106, 0x9923344D);
        drawContext.drawBorder(cx - 126, cy + 82, 252, 24, 0xAA4B90D4);
        drawCenteredText(drawContext, Text.literal("Klick auf einen Style zum Anwenden"), cx, cy + 89, 0xFFDDEBFA);

        drawContext.getMatrices().pop();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    private void refreshButtons() {
        ConfigManager config = org.CoreBytes.ophub.client.OphubClient.shardsConfig;
        if (config == null) {
            for (ButtonWidget b : styleButtons) {
                if (b != null) {
                    b.active = false;
                }
            }
            return;
        }

        boolean equipped = config.isShopNamePrefixEquipped();
        String style = config.getShopNamePrefixStyle();

        for (int i = 0; i < STYLES.length; i++) {
            ButtonWidget button = styleButtons[i];
            if (button == null) {
                continue;
            }

            boolean owned = isOwned(STYLES[i], config);
            boolean activeStyle = STYLES[i].equals(style);

            button.active = owned;
            if (!owned) {
                button.setMessage(Text.literal(LABELS[i] + " (Locked)"));
            } else {
                String suffix = activeStyle ? (equipped ? " (Active)" : " (Selected)") : "";
                button.setMessage(Text.literal(LABELS[i] + suffix));
            }
        }

        if (closeButton != null) {
            closeButton.setMessage(Text.literal("Close"));
        }
        if (unequipButton != null) {
            boolean hasAnyOwned = config.isShopNamePrefixOwned();
            unequipButton.active = hasAnyOwned && config.isShopNamePrefixEquipped();
            unequipButton.setMessage(Text.literal(config.isShopNamePrefixEquipped() ? "Unequip" : "Unequipped"));
        }
    }

    private boolean isOwned(String style, ConfigManager config) {
        return switch (style) {
            case "pinkwhite" -> config.isShopNamePrefixPinkWhiteOwned();
            case "purplered" -> config.isShopNamePrefixPurpleRedOwned();
            case "bluewhite" -> config.isShopNamePrefixBlueWhiteOwned();
            case "roseviolet" -> config.isShopNamePrefixRoseVioletOwned();
            default -> config.isShopNamePrefixRainbowOwned();
        };
    }

    private void applyStyle(String style) {
        ConfigManager config = org.CoreBytes.ophub.client.OphubClient.shardsConfig;
        if (config == null || !isOwned(style, config)) {
            return;
        }

        config.setShopNamePrefixStyle(style);
        config.setShopNamePrefixEquipped(true);
        refreshButtons();
    }

    private void unequipStyle() {
        ConfigManager config = org.CoreBytes.ophub.client.OphubClient.shardsConfig;
        if (config == null || !config.isShopNamePrefixOwned()) {
            return;
        }
        config.setShopNamePrefixEquipped(false);
        refreshButtons();
    }

    private String getCurrentStyleLabel() {
        ConfigManager config = org.CoreBytes.ophub.client.OphubClient.shardsConfig;
        if (config == null) {
            return "None";
        }
        return switch (config.getShopNamePrefixStyle()) {
            case "pinkwhite" -> "Pink -> White";
            case "purplered" -> "Purple -> Red";
            case "bluewhite" -> "Blue -> White";
            case "roseviolet" -> "Rose -> Violet";
            default -> "Lime -> Gold";
        };
    }

    private void drawCenteredText(DrawContext drawContext, Text text, int centerX, int y, int color) {
        int x = centerX - (this.textRenderer.getWidth(text) / 2);
        drawContext.drawText(this.textRenderer, text, x, y, color, false);
    }

    private void drawFilledCircle(DrawContext drawContext, int cx, int cy, int radius, int color) {
        for (int y = -radius; y <= radius; y++) {
            int rowWidth = (int) Math.sqrt((radius * radius) - (y * y));
            drawContext.fill(cx - rowWidth, cy + y, cx + rowWidth + 1, cy + y + 1, color);
        }
    }

    private void drawAuraRing(DrawContext drawContext, int cx, int cy, int radius, int color) {
        int thickness = 2;
        for (int r = radius - thickness; r <= radius + thickness; r++) {
            for (int deg = 0; deg < 360; deg += 2) {
                double a = Math.toRadians(deg);
                int x = cx + (int) Math.round(Math.cos(a) * r);
                int y = cy + (int) Math.round(Math.sin(a) * r);
                drawContext.fill(x, y, x + 1, y + 1, color);
            }
        }
    }

    private void drawOrbitDots(DrawContext drawContext, int cx, int cy, int radius, float progress, int color) {
        for (int i = 0; i < 8; i++) {
            float step = (i / 8.0f);
            double a = Math.toRadians((progress + step) * 360.0f);
            int x = cx + (int) Math.round(Math.cos(a) * radius);
            int y = cy + (int) Math.round(Math.sin(a) * radius);
            drawContext.fill(x - 1, y - 1, x + 2, y + 2, color);
        }
    }

    private void drawConnector(DrawContext drawContext, int x1, int y1, int x2, int y2, int color) {
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        int sx = x1 < x2 ? 1 : -1;
        int sy = y1 < y2 ? 1 : -1;
        int err = dx - dy;

        int x = x1;
        int y = y1;
        while (true) {
            drawContext.fill(x, y, x + 1, y + 1, color);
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

    private int withAlpha(int rgb, int alpha) {
        return ((alpha & 0xFF) << 24) | (rgb & 0x00FFFFFF);
    }
}
