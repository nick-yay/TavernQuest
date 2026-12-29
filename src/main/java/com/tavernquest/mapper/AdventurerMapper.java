package com.tavernquest.mapper;

import com.tavernquest.adventurer.Adventurer;
import com.tavernquest.dto.AdventurerResponse;

public class AdventurerMapper {

    private AdventurerMapper(){}

    public static AdventurerResponse toResponse(Adventurer adv) {
        return new AdventurerResponse(
                adv.getId(),
                adv.getName(),
                adv.getAdvClass(),
                adv.getLevel(),
                adv.getExperience(),
                adv.getGold()
        );
    }
}
