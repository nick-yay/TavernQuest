package com.tavernquest.adventurer;

import lombok.Getter;

@Getter
public class Adventurer {
    private String name;
    private AdvClass advClass;
    private int level = 1;
    private int experience = 0;
    private int gold = 100;

    public Adventurer(String name, AdvClass advClass) {
        this.name = name;
        this.advClass = advClass;
    }

    @Override
    public String toString() {
        return "Adventurer{" +
                "name='" + name + '\'' +
                ", advClass=" + advClass +
                ", level=" + level +
                ", experience=" + experience +
                ", gold=" + gold +
                '}';
    }

    public void earnGold(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Gold amount must be positive");
        }
        gold += amount;
    }

    public int requiredExperience() {
        return (level * 100) - experience;
    }

    public void gainExperience(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Experience amount must be positive");
        }
        experience += amount;

        while (experience >= level * 100 && level < 100) {
            experience -= level * 100;
            level++;
        }
    }
}
