package org.CoreBytes.ophub.client.Shop;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.CoreBytes.ophub.client.Config.ConfigManager;

public class UtilityShopScreen extends Screen {

    private static final int PLAYER_CARD_COST = 40;
    private static final int PANEL_WIDTH = 320;
    private static final int PANEL_HEIGHT = 170;
    private static final int UI_SHIFT_Y = -18;
    private static final int BG = 0xFF070A0F;
    private static final int PANEL_BG = 0xFF101827;
    private static final int PANEL_BORDER = 0xFF60A5FA;
    private static final int TITLE_BG = 0xFF172334;
    private static final int INFO_BG = 0xFF0B111B;
    private static final int TEXT_MAIN = 0xFFE5E7EB;
    private static final int TEXT_ACCENT = 0xFFFACC15;

    private final Screen parent;
    private final String titleLabel;
    private ButtonWidget buyButton;
    private ButtonWidget openCardButton;

    public UtilityShopScreen(Screen parent, String titleLabel) {
        super(Text.literal(titleLabel));
        this.parent = parent;
        this.titleLabel = titleLabel;
    }

    @Override
    protected void init() {
        Layout layout = getLayout();
        int buttonWidth = Math.min(190, this.width - 20);
        int buttonX = (this.width - buttonWidth) / 2;

        buyButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Buy PlayerCard"), b -> onBuyPressed())
                .dimensions(buttonX, layout.buyButtonY, buttonWidth, 20)
                .build());
        openCardButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Open PlayerCard"), b -> this.client.setScreen(new PlayerCardScreen(this)))
                .dimensions(buttonX, layout.openCardButtonY, buttonWidth, 20)
                .build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> this.close())
                .dimensions(buttonX, layout.backButtonY, buttonWidth, 20)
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
        drawContext.fill(0, 0, this.width, this.height, BG);
        super.render(drawContext, mouseX, mouseY, delta);

        RenderSystem.disableDepthTest();
        drawContext.getMatrices().push();
        drawContext.getMatrices().translate(0.0f, 0.0f, 200.0f);
        drawContext.fill(layout.panelX1, layout.panelY1, layout.panelX2, layout.panelY2, PANEL_BG);
        drawContext.drawBorder(layout.panelX1, layout.panelY1, layout.panelX2 - layout.panelX1, layout.panelY2 - layout.panelY1, PANEL_BORDER);
        drawContext.drawBorder(layout.panelX1 + 1, layout.panelY1 + 1, layout.panelX2 - layout.panelX1 - 2, layout.panelY2 - layout.panelY1 - 2, 0xFF2B3B4F);

        int titleX1 = layout.panelX1 + 10;
        int titleX2 = layout.panelX2 - 10;
        int titleY1 = layout.panelY1 + 10;
        int titleY2 = titleY1 + 22;
        drawContext.fill(titleX1, titleY1, titleX2, titleY2, TITLE_BG);
        drawContext.drawBorder(titleX1, titleY1, titleX2 - titleX1, titleY2 - titleY1, PANEL_BORDER);
        drawCenteredText(drawContext, Text.literal(titleLabel.toUpperCase()), this.width / 2, titleY1 + 7, TEXT_ACCENT);

        int infoX1 = layout.panelX1 + 10;
        int infoY1 = titleY2 + 8;
        int infoX2 = layout.panelX2 - 10;
        int infoY2 = infoY1 + 52;
        drawContext.fill(infoX1, infoY1, infoX2, infoY2, INFO_BG);
        drawContext.drawBorder(infoX1, infoY1, infoX2 - infoX1, infoY2 - infoY1, PANEL_BORDER);

        ConfigManager config = org.CoreBytes.ophub.client.OphubClient.shardsConfig;
        int balance = config != null ? config.getLootboxXpTotal() : 0;
        boolean owned = config != null && config.isShopPlayerCardOwned();
        drawContext.drawText(this.textRenderer, Text.literal("Lootbox XP: " + balance), infoX1 + 8, infoY1 + 10, TEXT_ACCENT, false);
        drawContext.drawText(this.textRenderer, Text.literal("PlayerCard Access - " + PLAYER_CARD_COST + " XP"), infoX1 + 8, infoY1 + 26, TEXT_MAIN, false);
        drawContext.drawText(this.textRenderer, Text.literal("Status: " + (owned ? "Owned" : "Locked")), infoX1 + 8, infoY1 + 40, TEXT_MAIN, false);

        drawContext.getMatrices().pop();
        RenderSystem.enableDepthTest();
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

    private void onBuyPressed() {
        ConfigManager config = org.CoreBytes.ophub.client.OphubClient.shardsConfig;
        if (config == null || config.isShopPlayerCardOwned()) {
            return;
        }
        if (!config.spendLootboxXp(PLAYER_CARD_COST)) {
            return;
        }
        config.setShopPlayerCardOwned(true);
        refreshButtons();
    }

    private void refreshButtons() {
        ConfigManager config = org.CoreBytes.ophub.client.OphubClient.shardsConfig;
        if (config == null) {
            if (buyButton != null) {
                buyButton.active = false;
                buyButton.setMessage(Text.literal("Config Missing"));
            }
            if (openCardButton != null) {
                openCardButton.active = false;
            }
            return;
        }

        boolean owned = config.isShopPlayerCardOwned();
        if (buyButton != null) {
            buyButton.active = !owned && config.getLootboxXpTotal() >= PLAYER_CARD_COST;
            buyButton.setMessage(Text.literal(owned ? "PlayerCard Owned" : "Buy PlayerCard (" + PLAYER_CARD_COST + " XP)"));
        }
        if (openCardButton != null) {
            openCardButton.active = owned;
        }
    }

    private Layout getLayout() {
        int panelWidth = Math.min(PANEL_WIDTH, this.width - 20);
        int panelHeight = Math.min(PANEL_HEIGHT, this.height - 70);
        int panelX1 = (this.width - panelWidth) / 2;
        int panelY1 = Math.max(10, ((this.height - panelHeight - 48) / 2) + UI_SHIFT_Y);
        int panelX2 = panelX1 + panelWidth;
        int panelY2 = panelY1 + panelHeight;

        int buyButtonY = Math.min(this.height - 76, panelY2 + 8);
        int openCardButtonY = buyButtonY + 24;
        int backButtonY = openCardButtonY + 24;
        return new Layout(panelX1, panelY1, panelX2, panelY2, buyButtonY, openCardButtonY, backButtonY);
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
            int buyButtonY,
            int openCardButtonY,
            int backButtonY
    ) {
    }
}
