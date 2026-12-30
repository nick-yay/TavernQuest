package com.tavernquest.dto;

public record MissionSummaryResponse(
    int total,
    int completed,
    int pending
) {}
