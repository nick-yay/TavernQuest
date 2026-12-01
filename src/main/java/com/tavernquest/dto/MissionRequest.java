package com.tavernquest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record MissionRequest(
    @NotBlank(message = "Mission name cannot be null")
    String name,
    @NotBlank(message = "Mission description cannot be null")
    String description,
    @Positive(message = "Mission rewards must be positive")
    int experienceReward,
    @Positive(message = "Mission rewards must be positive")
    int goldReward,
    Long adventurerId
) {}
