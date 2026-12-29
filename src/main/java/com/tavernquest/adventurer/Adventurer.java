package com.tavernquest.adventurer;

import com.tavernquest.mission.Mission;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "adventurers")
public class Adventurer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @NotBlank(message = "Adventurer name cannot be null")
    private String name;

    @Setter
    @NotNull(message = "Adventurer class cannot be null")
    @Enumerated(EnumType.STRING)
    private AdvClass advClass;

    private int level = 1;
    private int experience = 0;
    private int gold = 100;

    @OneToMany(mappedBy = "adventurer", cascade=CascadeType.REMOVE)
    private List<Mission> missions = new ArrayList<>();

    public Adventurer(String name, AdvClass advClass) {
        this.name = name;
        this.advClass = advClass;
    }

    public void earnGold(int amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Gold amount must be positive"
            );
        }

        gold += amount;
    }

    public void gainExperience(int amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Experience amount must be positive"
            );
        }

        experience += amount;

        while (experience >= level * 100 && level < 100) {
            experience -= level * 100;
            level++;
        }
    }

    public int requiredExperience() {
        return level * 100 - experience;
    }

    public void startAMission(Mission mission) {
        mission.assignAdventurer(this);
    }

    public void addMissionReference(Mission mission){
        if(!missions.contains(mission)){
            missions.add(mission);
        }
    }

    public void removeMissionReference(Mission mission) {
    missions.remove(mission);
    }
}