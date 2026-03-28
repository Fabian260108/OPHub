package org.CoreBytes.ophub.client.Shop;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.CoreBytes.ophub.client.Config.ConfigManager;

public class ItemShopScreen extends Screen {

    private static final String CATEGORY_COSMETICS_LABEL = "Cosmetics";
    private static final String CATEGORY_SECOND_LABEL = "Utilities";
    private static final int PANEL_WIDTH = 320;
    private static final int PANEL_HEIGHT = 170;
    private static final int UI_SHIFT_Y = -20;
    private static final int BG = 0xFF070A0F;
    private static final int PANEL_BG = 0xFF101827;
    private static final int PANEL_BORDER = 0xFF60A5FA;
    private static final int TITLE_BG = 0xFF172334;
    private static final int INFO_BG = 0xFF0B111B;
    private static final int TEXT_MAIN = 0xFFE5E7EB;
    private static final int TEXT_ACCENT = 0xFFFACC15;

    private final Screen parent;
    private ButtonWidget playerCardLabelButton;

    public ItemShopScreen(Screen parent) {
        super(Text.literal("Item Shop"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Layout layout = getLayout();
        int mainButtonWidth = Math.min(210, this.width - 20);
        int mainButtonX = (this.width - mainButtonWidth) / 2;

        this.addDrawableChild(ButtonWidget.builder(Text.literal(CATEGORY_COSMETICS_LABEL), b -> this.client.setScreen(new CosmeticsShopScreen(this)))
                .dimensions(mainButtonX, layout.categoryButtonY, mainButtonWidth, 20)
                .build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal(CATEGORY_SECOND_LABEL), b -> this.client.setScreen(new UtilityShopScreen(this, CATEGORY_SECOND_LABEL)))
                .dimensions(mainButtonX, layout.categoryButtonY + 24, mainButtonWidth, 20)
                .build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> this.close())
                .dimensions(mainButtonX, layout.backButtonY, mainButtonWidth, 20)
                .build());

        playerCardLabelButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("PlayerCard"), b -> this.client.setScreen(new PlayerCardScreen(this)))
                .dimensions(10, layout.playerCardButtonY, 110, 20)
                .build());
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
        drawCenteredText(drawContext, Text.literal("ITEM SHOP"), this.width / 2, titleY1 + 7, TEXT_ACCENT);

        int infoX1 = layout.panelX1 + 10;
        int infoY1 = titleY2 + 8;
        int infoX2 = layout.panelX2 - 10;
        int infoY2 = infoY1 + 66;
        drawContext.fill(infoX1, infoY1, infoX2, infoY2, INFO_BG);
        drawContext.drawBorder(infoX1, infoY1, infoX2 - infoX1, infoY2 - infoY1, PANEL_BORDER);

        drawContext.drawText(
                this.textRenderer,
                Text.empty()
                        .append(Text.literal("Categorie ").formatted(net.minecraft.util.Formatting.YELLOW))
                        .append(Text.literal("1: " + CATEGORY_COSMETICS_LABEL).formatted(net.minecraft.util.Formatting.WHITE)),
                infoX1 + 8,
                infoY1 + 26,
                TEXT_MAIN,
                false
        );
        drawContext.drawText(
                this.textRenderer,
                Text.empty()
                        .append(Text.literal("Categorie ").formatted(net.minecraft.util.Formatting.YELLOW))
                        .append(Text.literal("2: " + CATEGORY_SECOND_LABEL).formatted(net.minecraft.util.Formatting.WHITE)),
                infoX1 + 8,
                infoY1 + 42,
                TEXT_MAIN,
                false
        );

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

    private void refreshButtons() {
        ConfigManager config = org.CoreBytes.ophub.client.OphubClient.shardsConfig;
        if (config == null) {
            return;
        }
        if (playerCardLabelButton != null) {
            playerCardLabelButton.active = config.isShopPlayerCardOwned();
        }
    }

    private Layout getLayout() {
        int panelWidth = Math.min(PANEL_WIDTH, this.width - 20);
        int panelHeight = Math.min(PANEL_HEIGHT, this.height - 70);
        int panelX1 = (this.width - panelWidth) / 2;
        int panelY1 = Math.max(10, ((this.height - panelHeight - 48) / 2) + UI_SHIFT_Y);
        int panelX2 = panelX1 + panelWidth;
        int panelY2 = panelY1 + panelHeight;

        int categoryButtonY = Math.min(this.height - 76, panelY2 + 8);
        int backButtonY = categoryButtonY + 48;
        int playerCardButtonY = this.height - 28;
        return new Layout(panelX1, panelY1, panelX2, panelY2, categoryButtonY, playerCardButtonY, backButtonY);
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
            int categoryButtonY,
            int playerCardButtonY,
            int backButtonY
    ) {
    }
}
