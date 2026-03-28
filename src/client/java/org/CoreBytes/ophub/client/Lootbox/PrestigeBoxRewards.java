package org.CoreBytes.ophub.client.Lootbox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PrestigeBoxRewards {

    private static final List<RewardDef> REWARDS = new ArrayList<>();

    static {
        // Edit rewards and percentages here. Percent can be any positive value.
        // The total does NOT need to be 100; percentages are normalized automatically.
        addPercent("50 Prestige XP", "Common", 0xFFB8C0FF, 9.0);
        addPercent("60 Prestige XP", "Common", 0xFFB8C0FF, 8.5);
        addPercent("70 Prestige XP", "Common", 0xFFB8C0FF, 8.0);
        addPercent("80 Prestige XP", "Common", 0xFFB8C0FF, 7.6);
        addPercent("90 Prestige XP", "Common", 0xFFB8C0FF, 7.2);
        addPercent("100 Prestige XP", "Common", 0xFFB8C0FF, 6.7);
        addPercent("110 Prestige XP", "Common", 0xFFB8C0FF, 6.4);
        addPercent("120 Prestige XP", "Common", 0xFFB8C0FF, 6.1);
        addPercent("130 Prestige XP", "Common", 0xFFB8C0FF, 5.8);
        addPercent("140 Prestige XP", "Common", 0xFFB8C0FF, 5.5);

        addPercent("160 Prestige XP", "Rare", 0xFF55C1FF, 4.3);
        addPercent("180 Prestige XP", "Rare", 0xFF55C1FF, 4.0);
        addPercent("200 Prestige XP", "Rare", 0xFF55C1FF, 3.7);
        addPercent("220 Prestige XP", "Rare", 0xFF55C1FF, 3.3);
        addPercent("240 Prestige XP", "Rare", 0xFF55C1FF, 3.0);
        addPercent("260 Prestige XP", "Rare", 0xFF55C1FF, 2.9);
        addPercent("280 Prestige XP", "Rare", 0xFF55C1FF, 2.8);
        addPercent("300 Prestige XP", "Rare", 0xFF55C1FF, 2.6);

        addPercent("350 Prestige XP", "Epic", 0xFFB06BFF, 1.9);
        addPercent("400 Prestige XP", "Epic", 0xFFB06BFF, 1.7);
        addPercent("450 Prestige XP", "Epic", 0xFFB06BFF, 1.5);
        addPercent("500 Prestige XP", "Epic", 0xFFB06BFF, 1.3);
        addPercent("550 Prestige XP", "Epic", 0xFFB06BFF, 1.2);
        addPercent("600 Prestige XP", "Epic", 0xFFB06BFF, 1.1);

        addPercent("750 Prestige XP", "Legendary", 0xFFFF9D2E, 0.8);
        addPercent("900 Prestige XP", "Legendary", 0xFFFF9D2E, 0.6);
        addPercent("1050 Prestige XP", "Legendary", 0xFFFF9D2E, 0.5);
        addPercent("1200 Prestige XP", "Legendary", 0xFFFF9D2E, 0.4);

        addPercent("1500 Prestige XP", "Jackpot", 0xFFFF0000, 0.3);
        addPercent("2000 Prestige XP", "Jackpot", 0xFFFF0000, 0.3);
    }

    private PrestigeBoxRewards() {
    }

    public static void addPercent(String name, String rarity, int color, double percentChance) {
        REWARDS.add(new RewardDef(new PrestigeBoxReward(name, rarity, color), percentChance));
    }

    public static List<RewardDef> getRewards() {
        return Collections.unmodifiableList(REWARDS);
    }

    public static final class RewardDef {
        public final PrestigeBoxReward reward;
        public final double percent;

        public RewardDef(PrestigeBoxReward reward, double percent) {
            this.reward = reward;
            this.percent = Math.max(0.0, percent);
        }
    }
}
