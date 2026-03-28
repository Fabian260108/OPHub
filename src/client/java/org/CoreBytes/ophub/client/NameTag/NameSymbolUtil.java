package org.CoreBytes.ophub.client.NameTag;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;

import java.util.Optional;

public final class NameSymbolUtil {

    private static final int LIME_GOLD_START_RGB = 0x7DBB44;
    private static final int LIME_GOLD_END_RGB = 0xFCD05C;
    private static final int PINK_WHITE_START_RGB = 0xFF00C5;
    private static final int PINK_WHITE_END_RGB = 0xFFFFFF;
    private static final int PURPLE_RED_START_RGB = 0xB400FF;
    private static final int PURPLE_RED_END_RGB = 0xFF1600;
    private static final int BLUE_WHITE_START_RGB = 0x006EFF;
    private static final int BLUE_WHITE_MID_RGB = 0x00D6FF;
    private static final int BLUE_WHITE_END_RGB = 0xFFFFFF;
    private static final int ROSE_VIOLET_START_RGB = 0xF2C6DE;
    private static final int ROSE_VIOLET_END_RGB = 0x99A3FC;

    private static final String STYLE_RAINBOW = "rainbow";
    private static final String STYLE_PINKWHITE = "pinkwhite";
    private static final String STYLE_PURPLERED = "purplered";
    private static final String STYLE_BLUEWHITE = "bluewhite";
    private static final String STYLE_ROSEVIOLET = "roseviolet";
    private static final String[] KNOWN_RANKS = {
            "supreme", "platin", "op", "premium", "ultra", "diamond", "legende"
    };

    private NameSymbolUtil() {
    }

    public static boolean isSymbolEnabled() {
        return org.CoreBytes.ophub.client.OphubClient.shardsConfig != null
                && org.CoreBytes.ophub.client.OphubClient.shardsConfig.isShopNamePrefixOwned()
                && org.CoreBytes.ophub.client.OphubClient.shardsConfig.isShopNamePrefixEquipped();
    }

    public static boolean shouldShowPrefixForProfile(GameProfile profile) {
        if (profile == null || profile.getId() == null || !isSymbolEnabled()) {
            return false;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        return client != null
                && client.player != null
                && profile.getId().equals(client.player.getUuid());
    }

    public static boolean shouldShowPrefixForPlayer(PlayerEntity player) {
        if (player == null || !isSymbolEnabled()) {
            return false;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        return client != null
                && client.player != null
                && player.getUuid().equals(client.player.getUuid());
    }

    public static Text prependIfMissing(Text original) {
        if (original == null) {
            return null;
        }
        String plain = original.getString();
        if (plain == null || plain.isBlank()) {
            return original;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        String playerName = client != null && client.player != null ? client.player.getName().getString() : null;
        if (playerName == null || playerName.isBlank()) {
            return createStyledName(plain, false);
        }

        int nameIndex = plain.indexOf(playerName);
        if (nameIndex < 0) {
            return createStyledName(plain, false);
        }

        int start = detectRankNameStart(plain, nameIndex);
        int end = plain.length();
        return applyGradientRange(original, plain, start, end);
    }

    public static Text appendIfMissing(Text original) {
        return prependIfMissing(original);
    }

    public static Text createPreviewLabel(String playerName) {
        String safeName = playerName == null || playerName.isBlank() ? "Player" : playerName;
        return createStyledName(safeName, false);
    }

    public static Text createPreviewLabelForStyle(String playerName, String style) {
        String safeName = playerName == null || playerName.isBlank() ? "Player" : playerName;
        return createStyledNameForStyle(safeName, false, style);
    }

    public static Text createCommandPreview(String nameOrText) {
        String safe = nameOrText == null || nameOrText.isBlank() ? "Player" : nameOrText;
        return createStyledName(safe, false);
    }

    public static Text styleOwnNameInChat(Text original) {
        if (original == null || !isSymbolEnabled()) {
            return original;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) {
            return original;
        }

        String playerName = client.player.getName().getString();
        if (playerName == null || playerName.isBlank()) {
            return original;
        }

        String raw = original.getString();
        if (raw == null || raw.isBlank()) {
            return original;
        }

        int nameIndex = raw.indexOf(playerName);
        if (nameIndex < 0) {
            return original;
        }

        int headerEnd = detectHeaderEnd(raw);
        if (headerEnd <= nameIndex) {
            headerEnd = Math.min(raw.length(), nameIndex + playerName.length());
        }
        int start = detectRankNameStart(raw, nameIndex);
        return applyGradientRange(original, raw, start, headerEnd);
    }

    private static int detectHeaderEnd(String raw) {
        int end = raw.length();
        end = minPositive(end, raw.indexOf(" \u00BB "));
        end = minPositive(end, raw.indexOf("\u00BB "));
        end = minPositive(end, raw.indexOf(" -> "));
        end = minPositive(end, raw.indexOf(" <- "));
        end = minPositive(end, raw.indexOf(": "));
        end = minPositive(end, raw.indexOf(" > "));
        end = minPositive(end, raw.indexOf(" | "));
        end = minPositive(end, raw.indexOf(" :: "));
        return Math.min(end, 96);
    }

    private static int minPositive(int current, int candidate) {
        if (candidate < 0) {
            return current;
        }
        return Math.min(current, candidate);
    }

    private static int detectRankNameStart(String raw, int nameIndex) {
        int start = nameIndex;
        String lower = raw.toLowerCase();

        int bracketOpen = raw.lastIndexOf('[', nameIndex);
        int bracketClose = bracketOpen >= 0 ? raw.indexOf(']', bracketOpen + 1) : -1;
        if (bracketOpen >= 0 && bracketClose > bracketOpen && bracketClose < nameIndex) {
            String inside = raw.substring(bracketOpen + 1, bracketClose).toLowerCase();
            for (String rank : KNOWN_RANKS) {
                if (inside.contains(rank)) {
                    start = bracketOpen;
                    break;
                }
            }
        }

        int searchLimit = Math.max(0, nameIndex - 28);
        for (String rank : KNOWN_RANKS) {
            int idx = lower.lastIndexOf(rank, nameIndex);
            if (idx < searchLimit) {
                continue;
            }
            if (!isTokenBoundary(lower, idx, rank.length())) {
                continue;
            }
            if (idx < start) {
                start = idx;
            }
        }

        while (start > 0 && raw.charAt(start - 1) == ' ') {
            start--;
        }
        return Math.max(0, Math.min(start, nameIndex));
    }

    private static boolean isTokenBoundary(String text, int index, int length) {
        int before = index - 1;
        int after = index + length;
        boolean leftOk = before < 0 || !Character.isLetterOrDigit(text.charAt(before));
        boolean rightOk = after >= text.length() || !Character.isLetterOrDigit(text.charAt(after));
        return leftOk && rightOk;
    }

    private static Text applyGradientRange(Text original, String raw, int start, int end) {
        int clampedStart = Math.max(0, Math.min(start, raw.length()));
        int clampedEnd = Math.max(clampedStart, Math.min(end, raw.length()));
        if (clampedStart >= clampedEnd) {
            return original;
        }

        MutableText result = Text.empty();
        Text prefix = sliceStyledRange(original, 0, clampedStart);
        if (prefix != null) {
            result.append(prefix);
        }
        result.append(createStyledName(raw.substring(clampedStart, clampedEnd), false));
        Text suffix = sliceStyledRange(original, clampedEnd, Integer.MAX_VALUE);
        if (suffix != null) {
            result.append(suffix);
        }
        return result;
    }

    private static Text sliceStyledRange(Text original, int startInclusive, int endExclusive) {
        MutableText rebuilt = Text.empty();
        int[] globalPos = new int[]{0};
        boolean[] appended = new boolean[]{false};

        original.visit((Style style, String segment) -> {
            if (segment == null || segment.isEmpty()) {
                return Optional.empty();
            }

            int segmentStart = globalPos[0];
            int segmentEnd = segmentStart + segment.length();
            if (segmentEnd <= startInclusive || segmentStart >= endExclusive) {
                globalPos[0] = segmentEnd;
                return Optional.empty();
            }

            int from = Math.max(0, startInclusive - segmentStart);
            int to = Math.min(segment.length(), endExclusive - segmentStart);
            if (from < to) {
                rebuilt.append(Text.literal(segment.substring(from, to)).setStyle(style));
                appended[0] = true;
            }

            globalPos[0] = segmentEnd;
            return Optional.empty();
        }, Style.EMPTY);

        return appended[0] ? rebuilt : null;
    }

    private static MutableText createStyledName(String name, boolean bold) {
        if (org.CoreBytes.ophub.client.OphubClient.shardsConfig == null) {
            return createLimeGoldName(name, bold);
        }

        String style = org.CoreBytes.ophub.client.OphubClient.shardsConfig.getShopNamePrefixStyle();
        if (STYLE_PINKWHITE.equals(style) && org.CoreBytes.ophub.client.OphubClient.shardsConfig.isShopNamePrefixPinkWhiteOwned()) {
            return createPinkWhiteName(name, bold);
        }
        if (STYLE_PURPLERED.equals(style) && org.CoreBytes.ophub.client.OphubClient.shardsConfig.isShopNamePrefixPurpleRedOwned()) {
            return createPurpleRedName(name, bold);
        }
        if (STYLE_BLUEWHITE.equals(style) && org.CoreBytes.ophub.client.OphubClient.shardsConfig.isShopNamePrefixBlueWhiteOwned()) {
            return createBlueWhiteName(name, bold);
        }
        if (STYLE_ROSEVIOLET.equals(style) && org.CoreBytes.ophub.client.OphubClient.shardsConfig.isShopNamePrefixRoseVioletOwned()) {
            return createRoseVioletName(name, bold);
        }
        if (org.CoreBytes.ophub.client.OphubClient.shardsConfig.isShopNamePrefixRainbowOwned()) {
            return createLimeGoldName(name, bold);
        }
        if (org.CoreBytes.ophub.client.OphubClient.shardsConfig.isShopNamePrefixPinkWhiteOwned()) {
            return createPinkWhiteName(name, bold);
        }
        if (org.CoreBytes.ophub.client.OphubClient.shardsConfig.isShopNamePrefixPurpleRedOwned()) {
            return createPurpleRedName(name, bold);
        }
        if (org.CoreBytes.ophub.client.OphubClient.shardsConfig.isShopNamePrefixBlueWhiteOwned()) {
            return createBlueWhiteName(name, bold);
        }
        if (org.CoreBytes.ophub.client.OphubClient.shardsConfig.isShopNamePrefixRoseVioletOwned()) {
            return createRoseVioletName(name, bold);
        }
        return createLimeGoldName(name, bold);
    }

    private static MutableText createStyledNameForStyle(String name, boolean bold, String style) {
        String normalized = style == null ? STYLE_RAINBOW : style.trim().toLowerCase();
        return switch (normalized) {
            case STYLE_PINKWHITE -> createPinkWhiteName(name, bold);
            case STYLE_PURPLERED -> createPurpleRedName(name, bold);
            case STYLE_BLUEWHITE -> createBlueWhiteName(name, bold);
            case STYLE_ROSEVIOLET -> createRoseVioletName(name, bold);
            default -> createLimeGoldName(name, bold);
        };
    }

    private static MutableText createLimeGoldName(String name, boolean bold) {
        return createTwoColorGradient(name, bold, LIME_GOLD_START_RGB, LIME_GOLD_END_RGB);
    }

    private static MutableText createPinkWhiteName(String name, boolean bold) {
        return createTwoColorGradient(name, bold, PINK_WHITE_START_RGB, PINK_WHITE_END_RGB);
    }

    private static MutableText createPurpleRedName(String name, boolean bold) {
        return createTwoColorGradient(name, bold, PURPLE_RED_START_RGB, PURPLE_RED_END_RGB);
    }

    private static MutableText createBlueWhiteName(String name, boolean bold) {
        return createThreeColorGradient(name, bold, BLUE_WHITE_START_RGB, BLUE_WHITE_MID_RGB, BLUE_WHITE_END_RGB);
    }

    private static MutableText createRoseVioletName(String name, boolean bold) {
        return createTwoColorGradient(name, bold, ROSE_VIOLET_START_RGB, ROSE_VIOLET_END_RGB);
    }

    private static MutableText createTwoColorGradient(String name, boolean bold, int startRgb, int endRgb) {
        MutableText result = Text.empty();
        int len = name.length();
        for (int i = 0; i < len; i++) {
            float t = len <= 1 ? 1.0f : (float) i / (float) (len - 1);
            int rgb = lerpColor(startRgb, endRgb, t);
            result.append(colored(String.valueOf(name.charAt(i)), rgb, bold));
        }
        return result;
    }

    private static MutableText createThreeColorGradient(String name, boolean bold, int startRgb, int midRgb, int endRgb) {
        MutableText result = Text.empty();
        int len = name.length();
        for (int i = 0; i < len; i++) {
            float t = len <= 1 ? 1.0f : (float) i / (float) (len - 1);
            int rgb;
            if (t <= 0.5f) {
                rgb = lerpColor(startRgb, midRgb, t * 2.0f);
            } else {
                rgb = lerpColor(midRgb, endRgb, (t - 0.5f) * 2.0f);
            }
            result.append(colored(String.valueOf(name.charAt(i)), rgb, bold));
        }
        return result;
    }

    private static MutableText colored(String value, int rgb, boolean bold) {
        return Text.literal(value).styled(style -> style.withColor(TextColor.fromRgb(rgb)).withBold(bold));
    }

    private static int lerpColor(int startRgb, int endRgb, float t) {
        int sr = (startRgb >> 16) & 0xFF;
        int sg = (startRgb >> 8) & 0xFF;
        int sb = startRgb & 0xFF;
        int er = (endRgb >> 16) & 0xFF;
        int eg = (endRgb >> 8) & 0xFF;
        int eb = endRgb & 0xFF;

        int r = Math.round(sr + ((er - sr) * t));
        int g = Math.round(sg + ((eg - sg) * t));
        int b = Math.round(sb + ((eb - sb) * t));
        return (r << 16) | (g << 8) | b;
    }
}
