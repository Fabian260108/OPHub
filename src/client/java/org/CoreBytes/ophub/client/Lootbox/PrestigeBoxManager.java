package org.CoreBytes.ophub.client.Lootbox;

import net.minecraft.util.math.random.Random;

public final class PrestigeBoxManager {

    // Name can be changed centrally and will show up in the screen title.
    public static String BOX_DISPLAY_NAME = "Cosmetic Box";

    private PrestigeBoxManager() {
    }

    public static PrestigeBoxReward rollReward(Random random) {
        var rewards = PrestigeBoxRewards.getRewards();
        double totalPercent = 0.0;
        for (PrestigeBoxRewards.RewardDef reward : rewards) {
            totalPercent += reward.percent;
        }

        if (totalPercent <= 0.0) {
            return new PrestigeBoxReward("Fallback Reward", "Common", 0xFFFFFFFF);
        }

        double roll = random.nextDouble() * totalPercent;
        double running = 0.0;
        for (PrestigeBoxRewards.RewardDef reward : rewards) {
            running += reward.percent;
            if (roll < running) {
                return reward.reward;
            }
        }

        return rewards.get(rewards.size() - 1).reward;
    }
}
