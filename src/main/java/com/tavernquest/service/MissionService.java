package com.tavernquest.service;

import org.springframework.stereotype.Service;

import com.tavernquest.adventurer.Adventurer;
import com.tavernquest.exception.AdventurerNotFoundException;
import com.tavernquest.mission.Mission;
import com.tavernquest.repository.AdventurerRepository;
import com.tavernquest.repository.MissionRepository;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

@Service
public class MissionService {
    private final MissionRepository missionRepository;
    private final AdventurerRepository adventurerRepository;

    public MissionService(MissionRepository missionRepository, AdventurerRepository adventurerRepository) {
        this.missionRepository = missionRepository;
        this.adventurerRepository = adventurerRepository;
    }
    @Transactional
    public Mission createMission(
            String name,
            String description,
            int experienceReward,
            int goldReward,
            Long adventurerId) {

        Adventurer adventurer = adventurerRepository.findById(adventurerId)
                .orElseThrow(() -> new AdventurerNotFoundException(
                        "Adventurer not found with id: " + adventurerId));

        Mission mission = new Mission(
                name,
                description,
                experienceReward,
                goldReward,
                adventurer
        );

        adventurer.startAMission(mission);

        return missionRepository.save(mission);
    }
}
