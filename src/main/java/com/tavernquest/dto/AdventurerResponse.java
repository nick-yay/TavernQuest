package com.tavernquest.dto;

import com.tavernquest.adventurer.AdvClass;

public record AdventurerResponse(
    long id,
    String name,
    AdvClass advClass,
    int level,
    int experience,
    int gold
) {}
