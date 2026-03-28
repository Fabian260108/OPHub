package org.CoreBytes.ophub.client.Shop;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.CoreBytes.ophub.client.Config.ConfigManager;
import org.CoreBytes.ophub.client.NameTag.NameSymbolUtil;

public class CosmeticsShopScreen extends Screen {

    private static final int LIME_GOLD_PREFIX_COST = 1500;
    private static final int PINKWHITE_PREFIX_COST = 1500;
    private static final int PURPLERED_PREFIX_COST = 1500;
    private static final int BLUEWHITE_PREFIX_COST = 1500;
    private static final int ROSEVIOLET_PREFIX_COST = 1500;

    private static final int PANEL_WIDTH = 392;
    private static final int PANEL_HEIGHT = 328;
    private static final int UI_SHIFT_Y = -4;

    private static final int BG = 0xFF070A0F;
    private static final int PANEL_BG = 0xFF101827;
    private static final int PANEL_BORDER = 0xFF60A5FA;
    private static final int TITLE_BG = 0xFF172334;
    private static final int INFO_BG = 0xFF0B111B;
    private static final int TEXT_MAIN = 0xFFE5E7EB;
    private static final int TEXT_ACCENT = 0xFFFACC15;
    private static final int TEXT_DIM = 0xFF9CA3AF;

    private final Screen parent;
    private ButtonWidget selectLimeGoldButton;
    private ButtonWidget selectPinkWhiteButton;
    private ButtonWidget selectPurpleRedButton;
    private ButtonWidget selectBlueWhiteButton;
    private ButtonWidget selectRoseVioletButton;
    private ButtonWidget buySelectedButton;
    private String selectedStyle;

    public CosmeticsShopScreen(Screen parent) {
        super(Text.literal("Cosmetics Shop"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Layout layout = getLayout();
        ConfigManager config = org.CoreBytes.ophub.client.OphubClient.shardsConfig;
        selectedStyle = config != null ? config.getShopNamePrefixStyle() : "rainbow";

        int buttonX = layout.panelX1 + 14;
        int buttonW = 192;

        selectLimeGoldButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Lime Goldener Prefix"), b -> selectedStyle = "rainbow")
                .dimensions(buttonX, layout.styleRow1Y, buttonW, 20)
                .build());
        selectPinkWhiteButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Pink Weißer Prefix"), b -> selectedStyle = "pinkwhite")
                .dimensions(buttonX, layout.styleRow2Y, buttonW, 20)
                .build());
        selectPurpleRedButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Lila Roter Prefix"), b -> selectedStyle = "purplered")
                .dimensions(buttonX, layout.styleRow3Y, buttonW, 20)
                .build());
        selectBlueWhiteButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Blue Weißer Prefix -> "), b -> selectedStyle = "bluewhite")
                .dimensions(buttonX, layout.styleRow4Y, buttonW, 20)
                .build());
        selectRoseVioletButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Rosa Violeter Prefix"), b -> selectedStyle = "roseviolet")
                .dimensions(buttonX, layout.styleRow5Y, buttonW, 20)
                .build());

        buySelectedButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Kaufen"), b -> onBuySelectedPressed())
                .dimensions(layout.buyButtonX, layout.buyButtonY, layout.bottomButtonWidth, 20)
                .build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Zurück"), b -> this.close())
                .dimensions(layout.buyButtonX, layout.backButtonY, layout.bottomButtonWidth, 20)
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
        Layout layout = getLayout();
        ConfigManager config = org.CoreBytes.ophub.client.OphubClient.shardsConfig;

        int balance = config != null ? config.getLootboxXpTotal() : 0;
        String activeStyle = config != null ? config.getShopNamePrefixStyle() : "rainbow";
        String previewName = this.client != null && this.client.player != null ? this.client.player.getName().getString() : "Player";

        drawContext.fill(0, 0, this.width, this.height, BG);
        drawContext.fill(layout.panelX1, layout.panelY1, layout.panelX2, layout.panelY2, PANEL_BG);
        drawContext.drawBorder(layout.panelX1, layout.panelY1, layout.panelX2 - layout.panelX1, layout.panelY2 - layout.panelY1, PANEL_BORDER);
        drawContext.drawBorder(layout.panelX1 + 1, layout.panelY1 + 1, layout.panelX2 - layout.panelX1 - 2, layout.panelY2 - layout.panelY1 - 2, 0xFF2B3B4F);

        int titleX1 = layout.panelX1 + 10;
        int titleX2 = layout.panelX2 - 10;
        int titleY1 = layout.panelY1 + 10;
        int titleY2 = titleY1 + 22;
        drawContext.fill(titleX1, titleY1, titleX2, titleY2, TITLE_BG);
        drawContext.drawBorder(titleX1, titleY1, titleX2 - titleX1, titleY2 - titleY1, PANEL_BORDER);

        drawContext.fill(layout.infoX1, layout.infoY1, layout.infoX2, layout.infoY2, INFO_BG);
        drawContext.drawBorder(layout.infoX1, layout.infoY1, layout.infoX2 - layout.infoX1, layout.infoY2 - layout.infoY1, PANEL_BORDER);

        super.render(drawContext, mouseX, mouseY, delta);

        drawContext.getMatrices().push();
        drawContext.getMatrices().translate(0.0f, 0.0f, 320.0f);

        drawCenteredText(drawContext, Text.literal("Cosmetics"), this.width / 2, titleY1 + 7, TEXT_ACCENT);

        int left = layout.infoX1 + 8;
        drawContext.drawText(this.textRenderer, Text.literal("Lootbox XP: " + balance), left, layout.infoY1 + 8, TEXT_ACCENT, false);
        drawContext.drawText(this.textRenderer, Text.literal("Ausgewaehlt: " + getStyleLabel(selectedStyle)), left, layout.infoY1 + 22, TEXT_MAIN, false);
        drawContext.drawText(this.textRenderer, Text.literal("Preis: " + getCost(selectedStyle) + " XP"), left, layout.infoY1 + 36, TEXT_MAIN, false);
        drawContext.drawText(this.textRenderer, Text.literal("Owned: " + (isOwned(selectedStyle, config) ? "Ja" : "Nein")), left, layout.infoY1 + 50, TEXT_MAIN, false);
        drawContext.drawText(this.textRenderer, Text.literal("Aktiv im Wheel: " + getStyleLabel(activeStyle)), left, layout.infoY1 + 64, TEXT_MAIN, false);

        int right = layout.infoX1 + 228;
        drawContext.drawText(this.textRenderer, Text.literal("Preview Label:"), right, layout.infoY1 + 8, TEXT_ACCENT, false);
        drawContext.drawText(this.textRenderer, NameSymbolUtil.createPreviewLabelForStyle(previewName, selectedStyle), right, layout.infoY1 + 22, TEXT_MAIN, false);
        drawContext.drawText(this.textRenderer, Text.literal("Anwenden nur im Prefix-Wheel"), right, layout.infoY1 + 64, TEXT_DIM, false);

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
        ConfigManager config = org.CoreBytes.ophub.client.OphubClient.shardsConfig;
        if (config == null) {
            disableAll();
            return;
        }

        updateSelectButton(selectLimeGoldButton, "rainbow", config.isShopNamePrefixRainbowOwned());
        updateSelectButton(selectPinkWhiteButton, "pinkwhite", config.isShopNamePrefixPinkWhiteOwned());
        updateSelectButton(selectPurpleRedButton, "purplered", config.isShopNamePrefixPurpleRedOwned());
        updateSelectButton(selectBlueWhiteButton, "bluewhite", config.isShopNamePrefixBlueWhiteOwned());
        updateSelectButton(selectRoseVioletButton, "roseviolet", config.isShopNamePrefixRoseVioletOwned());

        boolean owned = isOwned(selectedStyle, config);
        int cost = getCost(selectedStyle);
        int xp = config.getLootboxXpTotal();

        if (buySelectedButton != null) {
            buySelectedButton.active = !owned;
            if (owned) {
                buySelectedButton.setMessage(Text.literal("Bereits gekauft"));
            } else if (xp < cost) {
                buySelectedButton.setMessage(Text.literal("Kaufen (" + cost + " XP) - Fehlen: " + (cost - xp)));
            } else {
                buySelectedButton.setMessage(Text.literal("Kaufen: " + getStyleLabel(selectedStyle) + " (" + cost + " XP)"));
            }
        }
    }

    private void updateSelectButton(ButtonWidget button, String style, boolean owned) {
        if (button == null) {
            return;
        }
        String marker = style.equals(selectedStyle) ? "> " : "  ";
        String state = owned ? " (Owned)" : " (Locked)";
        button.setMessage(Text.literal(marker + getStyleLabel(style) + state));
        button.active = true;
    }

    private void disableAll() {
        if (selectLimeGoldButton != null) selectLimeGoldButton.active = false;
        if (selectPinkWhiteButton != null) selectPinkWhiteButton.active = false;
        if (selectPurpleRedButton != null) selectPurpleRedButton.active = false;
        if (selectBlueWhiteButton != null) selectBlueWhiteButton.active = false;
        if (selectRoseVioletButton != null) selectRoseVioletButton.active = false;
        if (buySelectedButton != null) buySelectedButton.active = false;
    }

    private boolean isOwned(String style, ConfigManager config) {
        if (config == null) {
            return false;
        }
        return switch (style) {
            case "pinkwhite" -> config.isShopNamePrefixPinkWhiteOwned();
            case "purplered" -> config.isShopNamePrefixPurpleRedOwned();
            case "bluewhite" -> config.isShopNamePrefixBlueWhiteOwned();
            case "roseviolet" -> config.isShopNamePrefixRoseVioletOwned();
            default -> config.isShopNamePrefixRainbowOwned();
        };
    }

    private int getCost(String style) {
        return switch (style) {
            case "pinkwhite" -> PINKWHITE_PREFIX_COST;
            case "purplered" -> PURPLERED_PREFIX_COST;
            case "bluewhite" -> BLUEWHITE_PREFIX_COST;
            case "roseviolet" -> ROSEVIOLET_PREFIX_COST;
            default -> LIME_GOLD_PREFIX_COST;
        };
    }

    private void onBuySelectedPressed() {
        ConfigManager config = org.CoreBytes.ophub.client.OphubClient.shardsConfig;
        if (config == null || isOwned(selectedStyle, config)) {
            return;
        }

        int cost = getCost(selectedStyle);
        if (!config.spendLootboxXp(cost)) {
            if (this.client != null && this.client.player != null) {
                this.client.player.sendMessage(Text.literal("Nicht genug Lootbox XP fuer " + getStyleLabel(selectedStyle) + "."), true);
            }
            return;
        }

        switch (selectedStyle) {
            case "pinkwhite" -> config.setShopNamePrefixPinkWhiteOwned(true);
            case "purplered" -> config.setShopNamePrefixPurpleRedOwned(true);
            case "bluewhite" -> config.setShopNamePrefixBlueWhiteOwned(true);
            case "roseviolet" -> config.setShopNamePrefixRoseVioletOwned(true);
            default -> config.setShopNamePrefixRainbowOwned(true);
        }

        refreshButtons();
        if (this.client != null && this.client.player != null) {
            this.client.player.sendMessage(Text.literal("Prefix gekauft. Auswaehlen nur im Prefix-Wheel."), true);
        }
    }

    private String getStyleLabel(String style) {
        return switch (style) {
            case "pinkwhite" -> "Pink -> White";
            case "purplered" -> "Purple -> Red";
            case "bluewhite" -> "Blue -> White";
            case "roseviolet" -> "Rose -> Violet";
            default -> "Lime -> Gold";
        };
    }

    private Layout getLayout() {
        int panelWidth = Math.min(PANEL_WIDTH, this.width - 20);
        int panelHeight = Math.min(PANEL_HEIGHT, this.height - 40);
        int panelX1 = (this.width - panelWidth) / 2;
        int panelY1 = Math.max(10, ((this.height - panelHeight) / 2) + UI_SHIFT_Y);
        int panelX2 = panelX1 + panelWidth;
        int panelY2 = panelY1 + panelHeight;

        int infoX1 = panelX1 + 10;
        int infoX2 = panelX2 - 10;
        int infoY1 = panelY1 + 40;
        int infoY2 = infoY1 + 84;

        int styleRow1Y = infoY2 + 10;
        int styleRow2Y = styleRow1Y + 24;
        int styleRow3Y = styleRow2Y + 24;
        int styleRow4Y = styleRow3Y + 24;
        int styleRow5Y = styleRow4Y + 24;

        int bottomButtonWidth = Math.min(236, panelWidth - 28);
        int buyButtonX = panelX1 + ((panelWidth - bottomButtonWidth) / 2);
        int buyButtonY = styleRow5Y + 30;
        int backButtonY = buyButtonY + 24;

        return new Layout(
                panelX1, panelY1, panelX2, panelY2,
                infoX1, infoY1, infoX2, infoY2,
                styleRow1Y, styleRow2Y, styleRow3Y, styleRow4Y, styleRow5Y,
                buyButtonX, buyButtonY, backButtonY, bottomButtonWidth
        );
    }

    private void drawCenteredText(DrawContext drawContext, Text text, int centerX, int y, int color) {
        int x = centerX - (this.textRenderer.getWidth(text) / 2);
        drawContext.drawText(this.textRenderer, text, x, y, color, false);
    }

    private record Layout(
            int panelX1,
            int panelY1,
            int panelX2,
            int panelY2,
            int infoX1,
            int infoY1,
            int infoX2,
            int infoY2,
            int styleRow1Y,
            int styleRow2Y,
            int styleRow3Y,
            int styleRow4Y,
            int styleRow5Y,
            int buyButtonX,
            int buyButtonY,
            int backButtonY,
            int bottomButtonWidth
    ) {
    }
}
