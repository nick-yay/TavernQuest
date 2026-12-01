package com.tavernquest.dto;

import com.tavernquest.adventurer.AdvClass;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AdventurerRequest(
    @NotBlank(message = "Adventurer name cannot be null")
    private String name,
    @NotNull (message = "Adventurer class cannot be null")
    private AdvClass advClass
){}
