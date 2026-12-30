package com.tavernquest.mapper;

import com.tavernquest.dto.MissionSummaryResponse;

public class MissionSummaryMapper {
    private MissionSummaryMapper(){}

    public static MissionSummaryResponse toResponse(int[] summary){
        if (summary.length != 3){
            throw new IllegalArgumentException("Summary must have three arguments");
        }

        return new MissionSummaryResponse(summary[2], summary[0], summary[1]);
    }
}
