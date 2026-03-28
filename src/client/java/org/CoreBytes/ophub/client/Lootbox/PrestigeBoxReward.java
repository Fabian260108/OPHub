package org.CoreBytes.ophub.client.Lootbox;

public record PrestigeBoxReward(String name, String rariTOPPty, int color) {

    public String rarity() {
        return rariTOPPty;
    }

}
