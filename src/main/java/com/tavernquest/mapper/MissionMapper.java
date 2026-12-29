package com.tavernquest.mapper;

import com.tavernquest.dto.MissionResponse;
import com.tavernquest.mission.Mission;

public class MissionMapper {
    private MissionMapper (){}
    public static MissionResponse toResponse(Mission mis){
        return new MissionResponse(
                mis.getId(),
                mis.getName(),
                mis.getDescription(),
                mis.getExperienceReward(),
                mis.getGoldReward(),
                mis.getAdventurer().getId(),
                mis.isCompleted()
        );
    }
}
