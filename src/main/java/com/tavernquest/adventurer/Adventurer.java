package com.tavernquest.adventurer;

import java.util.ArrayList;
import java.util.List;

import com.tavernquest.mission.Mission;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor 
@Getter
@Entity 
@Table(name = "adventurers")
public class Adventurer {
    @NotBlank(message = "Adventurer name cannot be null")
    private String name;
    @NotNull(message = "Adventurer class cannot be null")
    @Enumerated(EnumType.STRING)
    private AdvClass advClass;
    private int level;
    private int experience;
    private int gold;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToMany(mappedBy = "adventurer")
    private List<Mission> missions = new ArrayList<>();

    public Adventurer(String name, AdvClass advClass) {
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

    public void setName(String name) {
        this.name = name;
    }

    public void setAdvClass(AdvClass advClass) {
        this.advClass = advClass;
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

    public void startAMission(Mission mission){
        if (missions.contains(mission)) {
            throw new IllegalStateException("Mission already assigned");
        }
        missions.add(mission);
        mission.assignAdventurer(this);
    }
}