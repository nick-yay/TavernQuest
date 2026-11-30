package com.tavernquest.mission;

import com.tavernquest.adventurer.Adventurer;
import lombok.Getter;

@Getter
public class Mission {
    private String name;
    private String description;
    private int experienceReward;
    private int goldReward;
    private boolean completed = false;

    public Mission(String name, String description, int experienceReward, int goldReward) {
        if(experienceReward <= 0 || goldReward <=0 ){
            throw new IllegalArgumentException("Rewards must be positive");
        }
        this.name = name;
        this.description = description;
        this.experienceReward = experienceReward;
        this.goldReward = goldReward;
    }

    public void complete(Adventurer adventurer){
        if (completed) {
            throw new IllegalStateException("Mission already completed");
        }
        adventurer.gainExperience(experienceReward);
        adventurer.earnGold(goldReward);
        completed = true;
    }
}
