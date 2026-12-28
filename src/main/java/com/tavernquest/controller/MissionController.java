package com.tavernquest.controller;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.tavernquest.dto.MissionRequest;
import com.tavernquest.dto.MissionResponse;
import com.tavernquest.mission.Mission;
import com.tavernquest.service.MissionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/missions")
public class MissionController {
    private final MissionService missionService;

    public MissionController(MissionService missionService) {
        this.missionService = missionService;
    }

    private MissionResponse toResponse(Mission mis){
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

    @GetMapping
    public ResponseEntity<List<MissionResponse>> getAllMissions(){
        List<MissionResponse> missions =
                missionService.getMissions()
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(missions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MissionResponse> getMissionById(@PathVariable Long id){
        Mission mission = missionService.getById(id);

        return ResponseEntity.ok(toResponse(mission));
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
                .body(toResponse(createdMission));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<MissionResponse> completeMission(@PathVariable Long id){

        return ResponseEntity.ok(toResponse(missionService.completeMission(id)));
    }

}
