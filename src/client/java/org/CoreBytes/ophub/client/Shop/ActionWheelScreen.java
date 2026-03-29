package org.CoreBytes.ophub.client.Shop;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.CoreBytes.ophub.client.BlockOverlay.OverlaySettingsScreen;
import org.CoreBytes.ophub.client.CommandsOverlay.CommandButtonScreen;
import org.CoreBytes.ophub.client.Config.ConfigManager;
import org.CoreBytes.ophub.client.HeadTransformer.HeadTransformerScreen;
import org.CoreBytes.ophub.client.Lootbox.PrestigeBoxScreen;
import org.CoreBytes.ophub.client.OPDashHUD.OPDashMoveHudScreen;
import org.CoreBytes.ophub.client.Shard.ShardCalculatorScreen;

import java.util.ArrayList;
import java.util.List;

public class ActionWheelScreen extends Screen {

    private enum Tab {
        DASHBOARD,
        OVERLAY,
        HUD,
        HEAD,
        SHOP,
        TOOLS
    }

    private static final int BG_TOP = 0xFF05060C;
    private static final int BG_BOTTOM = 0xFF0D0E16;
    private static final int PANEL = 0xC8141626;
    private static final int PANEL_ACCENT = 0xFF2C3A5E;
    private static final int PANEL_GLOW = 0x664A2CFF;
    private static final int NEON = 0xFF4BD7FF;
    private static final int NEON_SOFT = 0x8042C6FF;
    private static final int TEXT_MAIN = 0xFFFFFFFF;
    private static final int TEXT_DIM = 0xFFCAD4E8;
    private static final int HEADER_HEIGHT = 46;
    private static final int MIN_CARD_H = 96;
    private static final int MAX_CARD_H = 122;
    private static final int SECTION_GAP = 12;
    private static final int BUTTON_H = 24;
    private static final int NAV_BG = 0xFF171B2A;
    private static final int NAV_BG_HOVER = 0xFF1F2740;
    private static final int NAV_BG_ACTIVE = 0xFF2A3558;
    private static final int NAV_BORDER = 0xFF47C7FF;
    private static final int BTN_BG = 0xFF1A2238;
    private static final int BTN_BG_HOVER = 0xFF232D48;
    private static final int BTN_BORDER = 0xFF2C4C7A;
    private static final int BTN_ACCENT = 0xFF4BD7FF;
    private static final int BTN_GOOD = 0xFF6AE27C;
    private static final int BTN_BAD = 0xFFFF6B7A;
    private static final int BTN_NEUTRAL = 0xFFFFA642;

    private final Screen parent;
    private final List<ButtonWidget> navButtons = new ArrayList<>();
    private final List<ButtonWidget> contentButtons = new ArrayList<>();
    private Tab activeTab = Tab.DASHBOARD;

    public ActionWheelScreen(Screen parent) {
        super(Text.literal("OPHub Kontrollzentrum"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        rebuild();
    }

    private void rebuild() {
        clearChildren();
        navButtons.clear();
        contentButtons.clear();

        int navWidth = Math.max(170, Math.min(230, this.width / 4));
        int navX = 18;
        int navY = 70;
        int navButtonH = 26;
        int navGap = 7;

        addNavButton("Start", Tab.DASHBOARD, navX, navY);
        addNavButton("Overlay", Tab.OVERLAY, navX, navY + (navButtonH + navGap));
        addNavButton("HUD", Tab.HUD, navX, navY + 2 * (navButtonH + navGap));
        addNavButton("Kopf", Tab.HEAD, navX, navY + 3 * (navButtonH + navGap));
        addNavButton("Shop", Tab.SHOP, navX, navY + 4 * (navButtonH + navGap));
        addNavButton("Werkzeuge", Tab.TOOLS, navX, navY + 5 * (navButtonH + navGap));

        int contentX = navWidth + 36;
        int contentY = 70;
        int contentW = this.width - contentX - 20;
        int contentH = this.height - contentY - 30;

        buildTab(contentX, contentY, contentW, contentH);
    }

    private void addNavButton(String label, Tab tab, int x, int y) {
        int width = Math.max(170, Math.min(220, this.width / 4));
        int height = 22;
        ButtonWidget button = new NavButtonWidget(x, y, width, height, label, tab);
        navButtons.add(this.addDrawableChild(button));
    }

    private void buildTab(int x, int y, int w, int h) {
        int columns = w >= 520 ? 2 : 1;
        int cardW = columns == 2 ? (w - SECTION_GAP) / 2 : w;
        int rowsForStandard = columns == 2 ? 2 : 4;
        int cardH = clamp((h - SECTION_GAP * (rowsForStandard - 1)) / rowsForStandard, MIN_CARD_H, MAX_CARD_H);
        int cx1 = x;
        int cx2 = columns == 2 ? x + cardW + SECTION_GAP : x;
        int row1 = y;
        int row2 = y + cardH + SECTION_GAP;
        int row1Right = columns == 2 ? row1 : row2;
        int row2Right = columns == 2 ? row2 : row2 + cardH + SECTION_GAP;

        switch (activeTab) {
            case DASHBOARD -> {
                int wideH = clamp((int) (h * 0.26), 92, 118);
                int line1Y = row1 + 50;
                int line2Y = line1Y + 18;
                addCard(x, row1, w, wideH, "Systemstatus",
                        "Live-Status und Schnellinfo", NEON);
                ConfigManager status = org.CoreBytes.ophub.client.OphubClient.shardsConfig;
                boolean twoCols = w >= 580;
                int col1X = x + 12;
                int col2X = twoCols ? x + (w / 2) + 10 : col1X;
                addLabel(col1X, line1Y, "Overlay: " + (org.CoreBytes.ophub.client.OphubClient.overlayEnabled ? "AN" : "AUS"), w / (twoCols ? 2 : 1) - 24);
                addLabel(col2X, twoCols ? line1Y : (line1Y + 18), "HUD: " + (org.CoreBytes.ophub.client.OphubClient.hud != null && org.CoreBytes.ophub.client.OphubClient.hud.isHudEnabled() ? "AN" : "AUS"), w / (twoCols ? 2 : 1) - 24);
                if (status != null) {
                    addLabel(col1X, twoCols ? line2Y : (line1Y + 36), "Shards: " + org.CoreBytes.ophub.client.OPDashHUD.OPDashHUD.formatMoney(status.getTotalShards()), w / (twoCols ? 2 : 1) - 24);
                    addLabel(col2X, twoCols ? line2Y : (line1Y + 54), "Ziel: " + org.CoreBytes.ophub.client.OPDashHUD.OPDashHUD.formatMoney(status.getShardsGoal()), w / (twoCols ? 2 : 1) - 24);
                }

                int nextRow = row1 + wideH + SECTION_GAP;
                int nextRow2 = nextRow + cardH + SECTION_GAP;
                int[] cardButtons1 = buttonYs(nextRow, cardH);
                int[] cardButtons2 = buttonYs(nextRow2, cardH);

                addCard(cx1, nextRow, cardW, cardH, "Schnellzugriff",
                        "Wichtige Schalter & Tools", NEON);
                addToggleButton(cx1 + 12, cardButtons1[0], cardW - 24, "Overlay",
                        () -> org.CoreBytes.ophub.client.OphubClient.overlayEnabled,
                        () -> org.CoreBytes.ophub.client.OphubClient.overlayEnabled = !org.CoreBytes.ophub.client.OphubClient.overlayEnabled);
                addToggleButton(cx1 + 12, cardButtons1[1], cardW - 24, "HUD",
                        () -> org.CoreBytes.ophub.client.OphubClient.hud != null && org.CoreBytes.ophub.client.OphubClient.hud.isHudEnabled(),
                        () -> {
                            if (org.CoreBytes.ophub.client.OphubClient.hud != null) {
                                org.CoreBytes.ophub.client.OphubClient.hud.toggleHUD();
                            }
                        });

                addCard(cx2, nextRow, cardW, cardH, "Schnellmenues",
                        "Direkte Öffnungen", 0xFF66F2A5);
                addActionButton(cx2 + 12, cardButtons1[0], cardW - 24, "Overlay Einstellungen",
                        () -> openScreen(new OverlaySettingsScreen(this, org.CoreBytes.ophub.client.OphubClient.shardsConfig)));
                addActionButton(cx2 + 12, cardButtons1[1], cardW - 24, "Kopf Transform",
                        () -> openScreen(new HeadTransformerScreen(this)));

                addCard(cx1, nextRow2, cardW, cardH, "Wirtschaft",
                        "Shards, Box, Rechner", 0xFFFFA94D);
                addActionButton(cx1 + 12, cardButtons2[0], cardW - 24, "Shard Rechner",
                        () -> openScreen(new ShardCalculatorScreen()));
                addActionButton(cx1 + 12, cardButtons2[1], cardW - 24, "Kosmetik Box",
                        () -> openScreen(new PrestigeBoxScreen()));

                addCard(cx2, nextRow2, cardW, cardH, "Befehle",
                        "Schnellaktionen", 0xFFB98CFF);
                addActionButton(cx2 + 12, cardButtons2[0], cardW - 24, "Befehlsbuttons",
                        () -> openScreen(new CommandButtonScreen(org.CoreBytes.ophub.client.OphubClient.shardsConfig)));
                addActionButton(cx2 + 12, cardButtons2[1], cardW - 24, "HUD verschieben",
                        () -> {
                            if (org.CoreBytes.ophub.client.OphubClient.hud != null) {
                                openScreen(new OPDashMoveHudScreen(org.CoreBytes.ophub.client.OphubClient.hud));
                            }
                        });
            }
            case OVERLAY -> {
                addCard(cx1, row1, cardW, cardH, "Overlay Steuerung",
                        "Blöcke, Radius, Farbe", NEON);
                int[] buttons = buttonYs(row1, cardH);
                addToggleButton(cx1 + 12, buttons[0], cardW - 24, "Overlay Aktiv",
                        () -> org.CoreBytes.ophub.client.OphubClient.overlayEnabled,
                        () -> org.CoreBytes.ophub.client.OphubClient.overlayEnabled = !org.CoreBytes.ophub.client.OphubClient.overlayEnabled);
                addActionButton(cx1 + 12, buttons[1], cardW - 24, "Overlay Einstellungen",
                        () -> openScreen(new OverlaySettingsScreen(this, org.CoreBytes.ophub.client.OphubClient.shardsConfig)));

                addCard(cx2, row1Right, cardW, cardH, "Schnellwerte",
                        "Aktueller Stand", 0xFF66F2A5);
                ConfigManager config = org.CoreBytes.ophub.client.OphubClient.shardsConfig;
                String radius = config != null ? String.valueOf(config.getOverlayRadius()) : "-";
                addLabel(cx2 + 12, row1Right + 36, "Radius: " + radius, cardW - 24);
                addLabel(cx2 + 12, row1Right + 56, "Blöcke: " + (config != null ? config.getOverlayBlocks().size() : 0), cardW - 24);
            }
            case HUD -> {
                addCard(cx1, row1, cardW, cardH, "HUD Steuerung",
                        "Sichtbarkeit und Position", NEON);
                int[] buttons = buttonYs(row1, cardH);
                addToggleButton(cx1 + 12, buttons[0], cardW - 24, "HUD Aktiv",
                        () -> org.CoreBytes.ophub.client.OphubClient.hud != null && org.CoreBytes.ophub.client.OphubClient.hud.isHudEnabled(),
                        () -> {
                            if (org.CoreBytes.ophub.client.OphubClient.hud != null) {
                                org.CoreBytes.ophub.client.OphubClient.hud.toggleHUD();
                            }
                        });
                addActionButton(cx1 + 12, buttons[1], cardW - 24, "HUD verschieben",
                        () -> {
                            if (org.CoreBytes.ophub.client.OphubClient.hud != null) {
                                openScreen(new OPDashMoveHudScreen(org.CoreBytes.ophub.client.OphubClient.hud));
                            }
                        });

                addCard(cx2, row1Right, cardW, cardH, "Werte",
                        "Shards und Ziel", 0xFF66F2A5);
                ConfigManager config = org.CoreBytes.ophub.client.OphubClient.shardsConfig;
                if (config != null) {
                    addLabel(cx2 + 12, row1Right + 36, "Shards: " + org.CoreBytes.ophub.client.OPDashHUD.OPDashHUD.formatMoney(config.getTotalShards()), cardW - 24);
                    addLabel(cx2 + 12, row1Right + 56, "Ziel: " + org.CoreBytes.ophub.client.OPDashHUD.OPDashHUD.formatMoney(config.getShardsGoal()), cardW - 24);
                }
            }
            case HEAD -> {
                addCard(cx1, row1, cardW, cardH, "Kopf Transform",
                        "Skalierung und Offset", NEON);
                int[] buttons = buttonYs(row1, cardH);
                addToggleButton(cx1 + 12, buttons[0], cardW - 24, "Transform Aktiv",
                        () -> org.CoreBytes.ophub.client.OphubClient.headTransformEnabled,
                        () -> {
                            org.CoreBytes.ophub.client.OphubClient.headTransformEnabled = !org.CoreBytes.ophub.client.OphubClient.headTransformEnabled;
                            if (org.CoreBytes.ophub.client.OphubClient.shardsConfig != null) {
                                org.CoreBytes.ophub.client.OphubClient.shardsConfig.setHeadTransformEnabled(org.CoreBytes.ophub.client.OphubClient.headTransformEnabled);
                            }
                        });
                addActionButton(cx1 + 12, buttons[1], cardW - 24, "Kopf Editor",
                        () -> openScreen(new HeadTransformerScreen(this)));

                addCard(cx2, row1Right, cardW, cardH, "Bereich",
                        "Wer betroffen ist", 0xFF66F2A5);
                int[] buttonsRight = buttonYs(row1Right, cardH);
                addToggleButton(cx2 + 12, buttonsRight[0], cardW - 24, "Alle Spieler",
                        () -> org.CoreBytes.ophub.client.OphubClient.headScaleAllPlayers,
                        () -> {
                            org.CoreBytes.ophub.client.OphubClient.headScaleAllPlayers = !org.CoreBytes.ophub.client.OphubClient.headScaleAllPlayers;
                            if (org.CoreBytes.ophub.client.OphubClient.shardsConfig != null) {
                                org.CoreBytes.ophub.client.OphubClient.shardsConfig.setHeadScaleAllPlayers(org.CoreBytes.ophub.client.OphubClient.headScaleAllPlayers);
                            }
                        });
            }
            case SHOP -> {
                addCard(cx1, row1, cardW, cardH, "Kosmetik",
                        "Präfixe und Styles", NEON);
                int[] buttons = buttonYs(row1, cardH);
                addActionButton(cx1 + 12, buttons[0], cardW - 24, "Kosmetik-Shop",
                        () -> openScreen(new CosmeticsShopScreen(this)));
                addActionButton(cx1 + 12, buttons[1], cardW - 24, "Präfix Rad",
                        () -> openScreen(new PrefixWheelScreen(this)));

                addCard(cx2, row1Right, cardW, cardH, "Hilfen",
                        "Player Card und Tools", 0xFF66F2A5);
                int[] buttonsRight = buttonYs(row1Right, cardH);
                addActionButton(cx2 + 12, buttonsRight[0], cardW - 24, "Hilfen Shop",
                        () -> openScreen(new UtilityShopScreen(this, "Hilfen")));
                addActionButton(cx2 + 12, buttonsRight[1], cardW - 24, "Spielerkarte",
                        () -> openScreen(new PlayerCardScreen(this)));

                addCard(cx1, row2Right, cardW, cardH, "Items",
                        "Item Shop und Boxen", 0xFFFFA94D);
                int[] buttonsRow2 = buttonYs(row2Right, cardH);
                addActionButton(cx1 + 12, buttonsRow2[0], cardW - 24, "Item-Shop",
                        () -> openScreen(new ItemShopScreen(this)));
                addActionButton(cx1 + 12, buttonsRow2[1], cardW - 24, "Kosmetik Box",
                        () -> openScreen(new PrestigeBoxScreen()));
            }
            case TOOLS -> {
                addCard(cx1, row1, cardW, cardH, "Befehle",
                        "Makro Buttons", NEON);
                int[] buttons = buttonYs(row1, cardH);
                addActionButton(cx1 + 12, buttons[0], cardW - 24, "Befehlsbuttons",
                        () -> openScreen(new CommandButtonScreen(org.CoreBytes.ophub.client.OphubClient.shardsConfig)));
                addActionButton(cx1 + 12, buttons[1], cardW - 24, "Shard Rechner",
                        () -> openScreen(new ShardCalculatorScreen()));

                addCard(cx2, row1Right, cardW, cardH, "Info",
                        "Status Übersicht", 0xFF66F2A5);
                ConfigManager config = org.CoreBytes.ophub.client.OphubClient.shardsConfig;
                if (config != null) {
                    addLabel(cx2 + 12, row1Right + 36, "Boxen: " + config.getCosmeticBoxes(), cardW - 24);
                    addLabel(cx2 + 12, row1Right + 56, "Lootbox XP: " + config.getLootboxXpTotal(), cardW - 24);
                }
            }
        }

        int closeW = 120;
        int closeY = 20 + (HEADER_HEIGHT - BUTTON_H) / 2;
        ButtonWidget close = new ContentButtonWidget(this.width - closeW - 20, closeY, closeW, BUTTON_H, "Schließen", BTN_NEUTRAL, () -> close());
        this.addDrawableChild(close);
    }

    private void addCard(int x, int y, int w, int h, String title, String subtitle, int accent) {
        CardWidget card = new CardWidget(x, y, w, h, title, subtitle, accent);
        this.addDrawableChild(card);
    }

    private void addActionButton(int x, int y, int w, String label, Runnable action) {
        String trimmed = ellipsize(label, w - 10);
        ButtonWidget button = new ContentButtonWidget(x, y, w, BUTTON_H, trimmed, BTN_ACCENT, action);
        contentButtons.add(this.addDrawableChild(button));
    }

    private void addToggleButton(int x, int y, int w, String label, ToggleState state, Runnable action) {
        String text = label + ": " + (state.get() ? "ON" : "OFF");
        String trimmed = ellipsize(text, w - 10);
        ButtonWidget button = new ToggleButtonWidget(x, y, w, BUTTON_H, trimmed, state, action);
        contentButtons.add(this.addDrawableChild(button));
    }

    private void addLabel(int x, int y, String text) {
        LabelWidget label = new LabelWidget(x, y, text, 9999);
        this.addDrawableChild(label);
    }

    private void addLabel(int x, int y, String text, int maxWidth) {
        LabelWidget label = new LabelWidget(x, y, text, maxWidth);
        this.addDrawableChild(label);
    }

    private void openScreen(Screen screen) {
        if (this.client != null) {
            this.client.setScreen(screen);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int bgTop = 20;
        int bgBottom = this.height - 20;
        drawGrid(context, 36, 0x2A14254A, bgTop, bgBottom);
        drawGrid(context, 72, 0x2E64B5FF, bgTop, bgBottom);
        drawAmbientGlow(context, bgTop, bgBottom);

        int navWidth = Math.max(170, Math.min(220, this.width / 4));
        context.fill(12, 20, navWidth + 22, this.height - 20, PANEL);
        context.fillGradient(12, 20, navWidth + 22, 20 + HEADER_HEIGHT, PANEL_ACCENT, 0xFF1A2036);
        context.drawBorder(12, 20, navWidth + 10, this.height - 40, PANEL_ACCENT);
        context.fill(10, 18, navWidth + 24, this.height - 18, PANEL_GLOW);

        context.fill(navWidth + 30, 20, this.width - 12, this.height - 20, PANEL);
        context.fillGradient(navWidth + 30, 20, this.width - 12, 20 + HEADER_HEIGHT, PANEL_ACCENT, 0xFF1A2036);
        context.drawBorder(navWidth + 30, 20, this.width - navWidth - 42, this.height - 40, PANEL_ACCENT);
        context.fill(navWidth + 28, 18, this.width - 10, this.height - 18, PANEL_GLOW);

        int titleX = 24;
        int titleY = 40;
        String title = "OPHub Kontrollzentrum";
        String subtitle = "Neon Tech Einstellungen";
        context.fill(titleX - 6, titleY - 4, titleX + navWidth - 10, titleY + 30, 0xC0111C33);
        context.drawText(this.textRenderer, Text.literal(ellipsize(title, navWidth - 32)), titleX, titleY, TEXT_MAIN, true);
        context.drawText(this.textRenderer, Text.literal(ellipsize(subtitle, navWidth - 32)), titleX, titleY + 14, TEXT_DIM, true);

        String hint = "V: Schnellzugriff";
        int hintWidth = this.textRenderer.getWidth(hint);
        int hintX = this.width - hintWidth - 20;
        if (hintX > navWidth + 60) {
            context.drawText(this.textRenderer, Text.literal(hint), hintX, 28, TEXT_DIM, false);
        }

        renderNavButtonBackdrop(context, navWidth, mouseX, mouseY);
        renderNavHighlights(context, navWidth);

        super.render(context, mouseX, mouseY, delta);
    }

    private void renderNavHighlights(DrawContext context, int navWidth) {
        int navX = 18;
        int navY = 70;
        int navButtonH = 22;
        int navGap = 6;
        int idx = activeTab.ordinal();
        int y = navY + idx * (navButtonH + navGap);
        context.fill(navX - 6, y - 3, navX + navWidth - 4, y + navButtonH + 3, NEON_SOFT);
        context.fill(navX - 2, y, navX + navWidth - 8, y + navButtonH, 0x9916243D);
        context.drawBorder(navX - 6, y - 3, navWidth + 2, navButtonH + 6, NEON);
    }

    private void renderNavButtonBackdrop(DrawContext context, int navWidth, int mouseX, int mouseY) {
        for (ButtonWidget button : navButtons) {
            if (button == null) {
                continue;
            }
            int x = button.getX();
            int y = button.getY();
            int w = button.getWidth();
            int h = button.getHeight();
            boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
            int shadow = hovered ? 0x88000000 : 0x66000000;
            context.fill(x - 3, y + 2, x + w + 3, y + h + 4, shadow);
        }
    }

    private void drawAmbientGlow(DrawContext context, int top, int bottom) {
        int mid = top + (bottom - top) / 2;
        context.fillGradient(0, top, this.width, mid, 0x80230A6E, 0x12000000);
        context.fillGradient(0, mid, this.width, bottom, 0x12000000, 0x803D0AA3);
        int bandWidth = 18;
        for (int i = -this.height; i < this.width; i += 96) {
            int x1 = i;
            int x2 = i + bandWidth;
            context.fill(x1, top, x2, bottom, 0x1A4BD7FF);
        }
        context.fillGradient(0, top + 10, this.width, top + 140, 0x1AFF9C1A, 0x00000000);
        context.fillGradient(0, bottom - 160, this.width, bottom - 10, 0x1A44E4FF, 0x00000000);
    }

    private void drawGrid(DrawContext context, int step, int color, int top, int bottom) {
        for (int x = 0; x < this.width; x += step) {
            context.fill(x, top, x + 1, bottom, color);
        }
        for (int y = top; y < bottom; y += step) {
            context.fill(0, y, this.width, y + 1, color);
        }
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

    private interface ToggleState {
        boolean get();
    }

    private int[] buttonYs(int cardY, int cardH) {
        int innerTop = cardY + 38;
        int innerBottom = cardY + cardH - 12;
        int available = innerBottom - innerTop;
        int gap = Math.min(22, Math.max(10, available - (BUTTON_H * 2)));
        int first = innerTop;
        int second = innerTop + BUTTON_H + gap;
        if (second + BUTTON_H > innerBottom) {
            second = innerBottom - BUTTON_H;
            first = Math.max(innerTop, second - BUTTON_H - gap);
        }
        return new int[]{first, second};
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private String ellipsize(String text, int maxWidth) {
        if (text == null || maxWidth <= 0) {
            return "";
        }
        if (this.textRenderer.getWidth(text) <= maxWidth) {
            return text;
        }
        String suffix = "...";
        int target = Math.max(0, maxWidth - this.textRenderer.getWidth(suffix));
        String trimmed = text;
        while (!trimmed.isEmpty() && this.textRenderer.getWidth(trimmed) > target) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed + suffix;
    }

    private final class CardWidget extends ButtonWidget {
        private final String title;
        private final String subtitle;
        private final int accent;

        private CardWidget(int x, int y, int w, int h, String title, String subtitle, int accent) {
            super(x, y, w, h, Text.literal(title), b -> {
            }, DEFAULT_NARRATION_SUPPLIER);
            this.title = title;
            this.subtitle = subtitle;
            this.accent = accent;
            this.active = false;
        }

        @Override
        protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            boolean hovered = mouseX >= this.getX() && mouseX <= this.getX() + this.getWidth()
                    && mouseY >= this.getY() && mouseY <= this.getY() + this.getHeight();
            int base = hovered ? 0xF2172238 : 0xF20B152A;
            context.fill(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + this.getHeight(), base);
            context.drawBorder(this.getX(), this.getY(), this.getWidth(), this.getHeight(), accent);
            context.fill(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + 2, accent);
            context.fill(this.getX(), this.getY() + 2, this.getX() + this.getWidth(), this.getY() + 6, 0x331E335C);
            int maxText = this.getWidth() - 20;
            context.drawText(ActionWheelScreen.this.textRenderer, Text.literal(ActionWheelScreen.this.ellipsize(title, maxText)), this.getX() + 10, this.getY() + 10, TEXT_MAIN, false);
            context.drawText(ActionWheelScreen.this.textRenderer, Text.literal(ActionWheelScreen.this.ellipsize(subtitle, maxText)), this.getX() + 10, this.getY() + 28, TEXT_DIM, false);
        }
    }

    private final class NavButtonWidget extends ButtonWidget {
        private final Tab tab;
        private final String label;

        private NavButtonWidget(int x, int y, int w, int h, String label, Tab tab) {
            super(x, y, w, h, Text.literal(label), b -> {
                activeTab = tab;
                rebuild();
            }, DEFAULT_NARRATION_SUPPLIER);
            this.tab = tab;
            this.label = label;
        }

        @Override
        protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            boolean hovered = mouseX >= this.getX() && mouseX <= this.getX() + this.getWidth()
                    && mouseY >= this.getY() && mouseY <= this.getY() + this.getHeight();
            boolean active = tab == activeTab;
            int bg = active ? NAV_BG_ACTIVE : (hovered ? NAV_BG_HOVER : NAV_BG);
            int border = active ? NAV_BORDER : BTN_BORDER;
            context.fill(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + this.getHeight(), bg);
            context.drawBorder(this.getX(), this.getY(), this.getWidth(), this.getHeight(), border);
            int textWidth = ActionWheelScreen.this.textRenderer.getWidth(label);
            int textX = this.getX() + (this.getWidth() - textWidth) / 2;
            int textY = this.getY() + (this.getHeight() - ActionWheelScreen.this.textRenderer.fontHeight) / 2;
            context.drawText(ActionWheelScreen.this.textRenderer, Text.literal(label), textX, textY, TEXT_MAIN, false);
        }
    }

    private final class ContentButtonWidget extends ButtonWidget {
        private final String label;
        private final int accent;
        private final Runnable onPress;

        private ContentButtonWidget(int x, int y, int w, int h, String label, int accent, Runnable onPress) {
            super(x, y, w, h, Text.literal(label), b -> {
            }, DEFAULT_NARRATION_SUPPLIER);
            this.label = label;
            this.accent = accent;
            this.onPress = onPress;
        }

        @Override
        public void onPress() {
            onPress.run();
        }

        @Override
        protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            boolean hovered = mouseX >= this.getX() && mouseX <= this.getX() + this.getWidth()
                    && mouseY >= this.getY() && mouseY <= this.getY() + this.getHeight();
            int bg = hovered ? BTN_BG_HOVER : BTN_BG;
            context.fill(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + this.getHeight(), bg);
            context.drawBorder(this.getX(), this.getY(), this.getWidth(), this.getHeight(), BTN_BORDER);
            context.fill(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + 1, accent);
            int textWidth = ActionWheelScreen.this.textRenderer.getWidth(label);
            int textX = this.getX() + (this.getWidth() - textWidth) / 2;
            int textY = this.getY() + (this.getHeight() - ActionWheelScreen.this.textRenderer.fontHeight) / 2;
            context.drawText(ActionWheelScreen.this.textRenderer, Text.literal(label), textX, textY, TEXT_MAIN, false);
        }
    }

    private final class ToggleButtonWidget extends ButtonWidget {
        private final String label;
        private final ToggleState state;
        private final Runnable action;

        private ToggleButtonWidget(int x, int y, int w, int h, String label, ToggleState state, Runnable action) {
            super(x, y, w, h, Text.literal(label), b -> {
            }, DEFAULT_NARRATION_SUPPLIER);
            this.label = label;
            this.state = state;
            this.action = action;
        }

        @Override
        public void onPress() {
            action.run();
            rebuild();
        }

        @Override
        protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            boolean hovered = mouseX >= this.getX() && mouseX <= this.getX() + this.getWidth()
                    && mouseY >= this.getY() && mouseY <= this.getY() + this.getHeight();
            int bg = hovered ? BTN_BG_HOVER : BTN_BG;
            int accent = state.get() ? BTN_GOOD : BTN_BAD;
            context.fill(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + this.getHeight(), bg);
            context.drawBorder(this.getX(), this.getY(), this.getWidth(), this.getHeight(), BTN_BORDER);
            context.fill(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + 1, accent);
            int textWidth = ActionWheelScreen.this.textRenderer.getWidth(label);
            int textX = this.getX() + (this.getWidth() - textWidth) / 2;
            int textY = this.getY() + (this.getHeight() - ActionWheelScreen.this.textRenderer.fontHeight) / 2;
            context.drawText(ActionWheelScreen.this.textRenderer, Text.literal(label), textX, textY, TEXT_MAIN, false);
        }
    }

    private final class LabelWidget extends ButtonWidget {
        private final String label;
        private final int maxWidth;

        private LabelWidget(int x, int y, String label, int maxWidth) {
            super(x, y, Math.max(0, maxWidth), 10, Text.literal(label), b -> {
            }, DEFAULT_NARRATION_SUPPLIER);
            this.label = label;
            this.maxWidth = maxWidth;
            this.active = false;
        }

        @Override
        protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            String trimmed = ActionWheelScreen.this.ellipsize(label, maxWidth);
            context.drawText(ActionWheelScreen.this.textRenderer, Text.literal(trimmed), this.getX(), this.getY(), TEXT_DIM, false);
        }
    }
}
