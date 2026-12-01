package com.tavernquest.adventurer;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class Adventurer {
    @NotBlank(message = "Adventurer name cannot be null")
    private String name;
    @NotNull(message = "Adventurer class cannot be null")
    private AdvClass advClass;
    private int level;
    private int experience;
    private int gold;
    private long id;

    @JsonCreator
    public Adventurer(@JsonProperty("name") String name, @JsonProperty("advClass") AdvClass advClass) {
        this.name = name;
        this.advClass = advClass;
        level = 1;
        experience = 0;
        gold = 100;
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

    public void setId(long id){
        this.id = id;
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
