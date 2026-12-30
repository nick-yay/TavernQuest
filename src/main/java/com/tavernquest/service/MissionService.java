package com.tavernquest.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.tavernquest.adventurer.Adventurer;
import com.tavernquest.exception.AdventurerNotFoundException;
import com.tavernquest.exception.MissionAlreadyCompletedException;
import com.tavernquest.exception.MissionNotFoundException;
import com.tavernquest.mission.Mission;
import com.tavernquest.repository.AdventurerRepository;
import com.tavernquest.repository.MissionRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import jakarta.transaction.Transactional;

@Service
public class MissionService {
    private final MissionRepository missionRepository;
    private final AdventurerRepository adventurerRepository;

    public MissionService(MissionRepository missionRepository, AdventurerRepository adventurerRepository) {
        this.missionRepository = missionRepository;
        this.adventurerRepository = adventurerRepository;
    }
    
    public Page<Mission> getMissions(Boolean completed, Pageable pageable){
        if (completed==null) {
            return missionRepository.findAll(pageable);
        }
        return missionRepository.findByCompleted(completed, pageable);
    }


    public Mission getById(long id) {
        return missionRepository.findById(id)
                .orElseThrow(() -> new MissionNotFoundException(
                        "Mission not found with id: " + id
                ));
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

    @Transactional
    public Mission completeMission(Long id){
        Mission mission = getById(id);

        mission.complete();

        return mission;
    }

    public Page<Mission> getMissionsByAdventurerId(Long id, Pageable pageable, Boolean completed){
        if (!adventurerRepository.existsById(id)){
            throw new AdventurerNotFoundException("Adventurer not found with id:" + id);
        }
        if (completed == null){
            return missionRepository.findByAdventurer_Id(id, pageable);
        }
        return missionRepository.findByCompletedAndAdventurer_Id(id, pageable, completed);
    }

    @Transactional
    public Mission updateMission(Long id, String name, String description, int experienceReward, int goldReward, Long adventurerId){
        Mission mis = getById(id);

        if(mis.isCompleted()){
            throw new MissionAlreadyCompletedException("Cannot update a mission that's already completed");
        }

        Adventurer newAdventurer = adventurerRepository.findById(adventurerId).orElseThrow(() -> 
            new AdventurerNotFoundException("Adventurer not found with id: " + adventurerId
            ));

        mis.setName(name);
        mis.setDescription(description);
        mis.setExperienceReward(experienceReward);
        mis.setGoldReward(goldReward);
        mis.assignAdventurer(newAdventurer);

        return mis;
    }

    @Transactional
    public void cancelMission(Long id){
        Mission mission = getById(id);
        if(mission.isCompleted()){
            throw new MissionAlreadyCompletedException("Cannot cancel a mission that's already completed");
        }
        missionRepository.delete(mission);
    }
    
    public int[] missionSummary (Long adventurerId){
        int[] summary = new int[3];

        if (!adventurerRepository.existsById(adventurerId)){
            throw new AdventurerNotFoundException("Adventurer not found with id: " + adventurerId);
        }

        List<Mission> missions = missionRepository.findByAdventurer_Id(adventurerId);

        for (Mission m : missions){
            summary[m.isCompleted() ? 0 : 1]++;
            summary[2]++;
        }
        return summary;
    }
}
