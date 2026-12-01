package com.tavernquest.dto;

import com.tavernquest.adventurer.AdvClass;

public record AdventurerResponse(
    private long id,
    private String name,
    private AdvClass advClass,
    private int level,
    private int experience,
    private int gold
) {}
