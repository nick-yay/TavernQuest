package com.tavernquest.dto;

public record MissionResponse(
    long id,
    String name,
    String description,
    int experienceReward,
    int goldReward,
    Long adventurerId,
    boolean completed
) {}
