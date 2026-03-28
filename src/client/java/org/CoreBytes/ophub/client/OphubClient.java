package org.CoreBytes.ophub.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.CoreBytes.ophub.client.BlockOverlay.DarkOakHighlighter;
import org.CoreBytes.ophub.client.Command.OPDashCommand;
import org.CoreBytes.ophub.client.Config.ConfigManager;
import org.CoreBytes.ophub.client.OPDashHUD.OPDashAPI;
import org.CoreBytes.ophub.client.OPDashHUD.OPDashHUD;
import org.CoreBytes.ophub.client.CommandsOverlay.CommandButtonScreen;
import org.CoreBytes.ophub.client.Shop.ActionWheelScreen;
import org.CoreBytes.ophub.client.ActionbarRewards.ActionbarRewardTracker;
import org.lwjgl.glfw.GLFW;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OphubClient implements ClientModInitializer {

    public static ConfigManager shardsConfig;
    public static OPDashHUD hud;
    private static ActionbarRewardTracker actionbarRewardTracker;
    private static KeyBinding openActionWheelKey;
    private static KeyBinding openCommandButtonsKey;

    public static boolean overlayEnabled = false;
    public static float headScale = 1.0f; // Global head scale variable
    public static float headOffsetX = 0.0f;
    public static float headOffsetY = 0.0f;
    public static float headOffsetZ = 0.0f;
    public static boolean headScaleAllPlayers = false;
    public static boolean headTransformEnabled = true;
    private static int sessionPlayTimeSeconds = 0;
    private static int playtimeTickCounter = 0;
    private static int sessionBoxSeconds = 0;

    private static final Pattern EXCHANGE_PATTERN = Pattern.compile(
            ".*Du hast\\s+([\\d.,]+)\\s*[xX]\\s+(.+?)\\s+in\\s+([\\d.,]+)\\s+OPShards umgetauscht.*",
            Pattern.CASE_INSENSITIVE
    );

    @Override
    public void onInitializeClient() {
        openActionWheelKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Open OPDash Action Wheel",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                "OPDash"
        ));
        openCommandButtonsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Open Command Buttons",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                "OPDash"
        ));

        shardsConfig = new ConfigManager();
        // Load persisted head scale into global variable
        try {
            headScale = shardsConfig.getHeadScale();
            headOffsetX = shardsConfig.getHeadOffsetX();
            headOffsetY = shardsConfig.getHeadOffsetY();
            headOffsetZ = shardsConfig.getHeadOffsetZ();
            headScaleAllPlayers = shardsConfig.isHeadScaleAllPlayers();
            headTransformEnabled = shardsConfig.isHeadTransformEnabled();
        } catch (Exception ignored) {
            headScale = 1.0f;
            headOffsetX = 0.0f;
            headOffsetY = 0.0f;
            headOffsetZ = 0.0f;
            headScaleAllPlayers = false;
            headTransformEnabled = true;
        }
        DarkOakHighlighter.loadFromConfig(shardsConfig);
        hud = new OPDashHUD(shardsConfig);
        actionbarRewardTracker = new ActionbarRewardTracker();
        OPDashCommand.registerCommands(shardsConfig, hud);

        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> {
            if (overlayEnabled) {
                DarkOakHighlighter.renderOverlay(context.matrixStack(), 0.0f);
            }
            actionbarRewardTracker.renderWorld(context);
        });
        HudRenderCallback.EVENT.register((context, tickDelta) -> hud.render(context));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openActionWheelKey.wasPressed()) {
                client.setScreen(new ActionWheelScreen(client.currentScreen));
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openCommandButtonsKey.wasPressed()) {
                client.setScreen(new CommandButtonScreen(shardsConfig));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> hud.tick(client));
        ClientTickEvents.END_CLIENT_TICK.register(client -> actionbarRewardTracker.tick());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || shardsConfig == null) {
                return;
            }
            playtimeTickCounter++;
            if (playtimeTickCounter >= 20) {
                playtimeTickCounter = 0;
                sessionPlayTimeSeconds++;
                shardsConfig.addModPlaySeconds(1);
                sessionBoxSeconds++;
                if (sessionBoxSeconds >= 3600) {
                    sessionBoxSeconds = 0;
                    shardsConfig.addCosmeticBoxes(1);
                }
            }
        });

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            actionbarRewardTracker.filterActionbarMessage(message.getString(), MinecraftClient.getInstance());
            handleMessage(message.getString());
        });
    }

    private void handleMessage(String rawMsg) {
        if (rawMsg == null) return;

        String msg = rawMsg.replaceAll("Â§.", "").trim();
        Matcher matcher = EXCHANGE_PATTERN.matcher(msg);
        if (!matcher.find()) return;

        int amount = (int) parseNumber(matcher.group(1));
        String item = matcher.group(2).toLowerCase();
        double shards = parseNumber(matcher.group(3));

        shardsConfig.addShards(shards);
        shardsConfig.addTrade(item, amount, shards);

        if (item.contains("diamant")) {
            OPDashAPI.updateConfigFromAPI(shardsConfig, "diamond_block", amount);
        } else if (item.contains("netherite")) {
            OPDashAPI.updateConfigFromAPI(shardsConfig, "netherite_ingot", amount);
        }
    }

    private static double parseNumber(String input) {
        if (input == null || input.isEmpty()) return 0.0;
        input = input.replace(".", "");
        input = input.replace(",", ".");
        try {
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    public static int getSessionPlayTimeSeconds() {
        return sessionPlayTimeSeconds;
    }

    public static void notifyActionbar(String rawMessage) {
        if (actionbarRewardTracker != null) {
            actionbarRewardTracker.filterActionbarMessage(rawMessage, MinecraftClient.getInstance());
        }
    }

    public static void notifyBlockAction(net.minecraft.util.math.BlockPos pos) {
        if (actionbarRewardTracker != null) {
            actionbarRewardTracker.onBlockAction(pos);
        }
    }
}
