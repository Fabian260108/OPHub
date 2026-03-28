package org.CoreBytes.ophub.client.HeadTransformer;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class HeadTransformerScreen extends Screen {

    private final Screen parent;
    private float scale;
    private float offsetX;
    private float offsetY;
    private float offsetZ;

    public HeadTransformerScreen(Screen parent) {
        super(Text.literal("Head Transformer"));
        this.parent = parent;
        this.scale = org.CoreBytes.ophub.client.OphubClient.headScale;
        this.offsetX = org.CoreBytes.ophub.client.OphubClient.headOffsetX;
        this.offsetY = org.CoreBytes.ophub.client.OphubClient.headOffsetY;
        this.offsetZ = org.CoreBytes.ophub.client.OphubClient.headOffsetZ;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;

        // Slider for scale (0.1 to 4.0)
        final float min = 0.1f;
        final float max = 4.0f;
        float initialNorm = (scale - min) / (max - min);
        if (initialNorm < 0f) initialNorm = 0f;
        if (initialNorm > 1f) initialNorm = 1f;
        this.addDrawableChild(new SliderWidget(cx - 100, cy - 40, 200, 20, Text.literal("Scale: " + String.format("%.2f", scale)), initialNorm) {
            @Override
            protected void updateMessage() {
                float current = (float) (this.value * (max - min) + min);
                this.setMessage(Text.literal("Scale: " + String.format("%.2f", current)));
            }

            @Override
            protected void applyValue() {
                // Called on release - ensure final apply and persist
                float newScale = (float) (this.value * (max - min) + min);
                scale = newScale;
                org.CoreBytes.ophub.client.OphubClient.headScale = scale;
                if (org.CoreBytes.ophub.client.OphubClient.shardsConfig != null) org.CoreBytes.ophub.client.OphubClient.shardsConfig.setHeadScale(scale);
            }

            @Override
            public void onClick(double mouseX, double mouseY) {
                super.onClick(mouseX, mouseY);
                // ensure message updated on click
                this.updateMessage();
            }
        });

        // Slider for X offset (-4.0 to 4.0)
        final float minX = -4.0f;
        final float maxX = 4.0f;
        float initialX = (offsetX - minX) / (maxX - minX);
        if (initialX < 0f) initialX = 0f;
        if (initialX > 1f) initialX = 1f;
        this.addDrawableChild(new SliderWidget(cx - 100, cy - 10, 200, 20, Text.literal("Offset X: " + String.format("%.2f", offsetX)), initialX) {
            @Override
            protected void updateMessage() {
                float current = (float) (this.value * (maxX - minX) + minX);
                this.setMessage(Text.literal("Offset X: " + String.format("%.2f", current)));
            }

            @Override
            protected void applyValue() {
                float newOffset = (float) (this.value * (maxX - minX) + minX);
                offsetX = newOffset;
                org.CoreBytes.ophub.client.OphubClient.headOffsetX = offsetX;
                if (org.CoreBytes.ophub.client.OphubClient.shardsConfig != null) org.CoreBytes.ophub.client.OphubClient.shardsConfig.setHeadOffsetX(offsetX);
            }
        });


        final float minY = -4.0f;
        final float maxY = 4.0f;
        float initialY = (offsetY - minY) / (maxY - minY);
        if (initialY < 0f) initialY = 0f;
        if (initialY > 1f) initialY = 1f;
        this.addDrawableChild(new SliderWidget(cx - 100, cy + 20, 200, 20, Text.literal("Offset Y: " + String.format("%.2f", offsetY)), initialY) {
            @Override
            protected void updateMessage() {
                float current = (float) (this.value * (maxY - minY) + minY);
                this.setMessage(Text.literal("Offset Y: " + String.format("%.2f", current)));
            }

            @Override
            protected void applyValue() {
                float newOffset = (float) (this.value * (maxY - minY) + minY);
                offsetY = newOffset;
                org.CoreBytes.ophub.client.OphubClient.headOffsetY = offsetY;
                if (org.CoreBytes.ophub.client.OphubClient.shardsConfig != null) org.CoreBytes.ophub.client.OphubClient.shardsConfig.setHeadOffsetY(offsetY);
            }
        });

        final float minZ = -4.0f;
        final float maxZ = 4.0f;
        float initialZ = (offsetZ - minZ) / (maxZ - minZ);
        if (initialZ < 0f) initialZ = 0f;
        if (initialZ > 1f) initialZ = 1f;
        this.addDrawableChild(new SliderWidget(cx - 100, cy + 50, 200, 20, Text.literal("Offset Z: " + String.format("%.2f", offsetZ)), initialZ) {
            @Override
            protected void updateMessage() {
                float current = (float) (this.value * (maxZ - minZ) + minZ);
                this.setMessage(Text.literal("Offset Z: " + String.format("%.2f", current)));
            }

            @Override
            protected void applyValue() {
                float newOffset = (float) (this.value * (maxZ - minZ) + minZ);
                offsetZ = newOffset;
                org.CoreBytes.ophub.client.OphubClient.headOffsetZ = offsetZ;
                if (org.CoreBytes.ophub.client.OphubClient.shardsConfig != null) org.CoreBytes.ophub.client.OphubClient.shardsConfig.setHeadOffsetZ(offsetZ);
            }
        });

        // Close Button
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back"), button -> close())
                .dimensions(cx - 100, cy + 80, 200, 20)
                .build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 40, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // call custom background draw
        renderCustomBackground(context);
    }

    private void renderBackground(DrawContext context) {
        renderCustomBackground(context);
    }

    private void renderCustomBackground(DrawContext context) {
        context.fillGradient(0, 0, this.width, this.height, 0xFF02050A, 0xFF0E162B);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }
}
