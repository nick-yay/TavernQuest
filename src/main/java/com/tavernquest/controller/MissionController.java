package com.tavernquest.controller;

import com.tavernquest.mapper.MissionMapper;
import java.net.URI;
import java.util.List;

import org.springframework.data.domain.AbstractPageRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.tavernquest.dto.MissionRequest;
import com.tavernquest.dto.MissionResponse;
import com.tavernquest.mapper.MissionMapper;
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

    @GetMapping
    public ResponseEntity<Page<MissionResponse>> getAllMissions(
            @RequestParam(value = "completed", required = false) Boolean completed,
            @PageableDefault(size = 10) Pageable pageable
        ) {
            Page<MissionResponse> missions = missionService
                .getMissions(completed, pageable)
                .map(MissionMapper::toResponse);


        return ResponseEntity.ok(missions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MissionResponse> getMissionById(@PathVariable Long id) {
        Mission mission = missionService.getById(id);

        return ResponseEntity.ok(MissionMapper.toResponse(mission));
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
                .body(MissionMapper.toResponse(createdMission));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<MissionResponse> completeMission(@PathVariable Long id) {

        return ResponseEntity.ok(MissionMapper.toResponse(missionService.completeMission(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelMission(@PathVariable Long id) {
        missionService.cancelMission(id);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<MissionResponse> updateMission(@PathVariable Long id,
            @Valid @RequestBody MissionRequest mis) {

        Mission updatedMission = missionService.updateMission(
                id,
                mis.name(),
                mis.description(),
                mis.experienceReward(),
                mis.goldReward(),
                mis.adventurerId()
        );

        return ResponseEntity.ok(MissionMapper.toResponse(updatedMission));
    }

}
