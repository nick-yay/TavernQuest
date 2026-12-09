package com.tavernquest.controller;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.tavernquest.dto.MissionRequest;
import com.tavernquest.dto.MissionResponse;
import com.tavernquest.mission.Mission;
import com.tavernquest.repository.MissionRepository;
import com.tavernquest.service.MissionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/missions")
public class MissionController {
    private final MissionService missionService;

    public MissionController(MissionService missionService) {
        this.missionService = missionService;
    }

    @GetMapping
    public ResponseEntity<List<MissionResponse>> getAllMissions(){
        List<MissionResponse> missions =
                missionService.getMissions()
                .stream()
                .map(
                        mis -> new MissionResponse(
                                mis.getId(),
                                mis.getName(),
                                mis.getDescription(),
                                mis.getExperienceReward(),
                                mis.getGoldReward(),
                                mis.getAdventurer().getId()
                        )
                )
                .collect(Collectors.toList());

        return ResponseEntity.ok(missions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MissionResponse> getMissionById(@PathVariable Long id){
        Mission mission = missionService.getById(id);

        MissionResponse response = new MissionResponse(
                mission.getId(),
                mission.getName(),
                mission.getDescription(),
                mission.getExperienceReward(),
                mission.getGoldReward(), 
                mission.getAdventurer().getId()
        );

        return ResponseEntity.ok(response)
    }

    @PostMapping
    public ResponseEntity<MissionResponse> postMission(
            @RequestBody @Valid MissionRequest missionRequest) {

        Mission createdMission = missionService.createMission(
                missionRequest.name(),
                missionRequest.description(),
                missionRequest.experienceReward(),
                missionRequest.goldReward(),
                missionRequest.adventurerId()
        );

        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdMission.getId())
                .toUri();

        return ResponseEntity.created(uri)
                .body(new MissionResponse(
                        createdMission.getId(),
                        createdMission.getName(),
                        createdMission.getDescription(),
                        createdMission.getExperienceReward(),
                        createdMission.getGoldReward(),
                        createdMission.getAdventurer().getId()
                ));
    }
}
