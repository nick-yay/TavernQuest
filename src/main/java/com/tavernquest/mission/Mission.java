package com.tavernquest.mission;

import java.util.Objects;

import com.tavernquest.adventurer.Adventurer;
import com.tavernquest.exception.MissionAlreadyCompletedException;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table(name = "missions")
public class Mission {

    @NotBlank(message = "Mission name cannot be null")
    private String name;

    @NotBlank(message = "Mission description cannot be null")
    private String description;

    @Positive(message = "Mission rewards must be positive")
    private int experienceReward;

    @Positive(message = "Mission rewards must be positive")
    private int goldReward;

    private boolean completed = false;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "adventurer_id", nullable = false)
    @NotNull
    private Adventurer adventurer;

    public Mission(
            String name,
            String description,
            int experienceReward,
            int goldReward,
            Adventurer adventurer) {

        if (experienceReward <= 0 || goldReward <= 0) {
            throw new IllegalArgumentException(
                    "Rewards must be positive"
            );
        }

        this.name = name;
        this.description = description;
        this.experienceReward = experienceReward;
        this.goldReward = goldReward;
        this.adventurer = adventurer;
    }

    public void assignAdventurer(Adventurer newAdventurer) {
        Objects.requireNonNull(newAdventurer, "Adventurer cannot be null");
        if (this.adventurer == newAdventurer){
            newAdventurer.addMissionReference(this);
            return;
        }

        if (this.adventurer != null){
            this.adventurer.removeMissionReference(this);
        }

        this.adventurer = newAdventurer;
        newAdventurer.addMissionReference(this);
    }

    public void complete() {

        if (adventurer == null) {
            throw new IllegalStateException(
                    "Mission has no assigned adventurer"
            );
        }

        if (completed) {
            throw new MissionAlreadyCompletedException(
                    "Mission already completed"
            );
        }

        adventurer.gainExperience(experienceReward);
        adventurer.earnGold(goldReward);

        completed = true;
    }
}