package com.tavernquest.controller;

import com.tavernquest.adventurer.Adventurer;
import com.tavernquest.dto.AdventurerRequest;
import com.tavernquest.dto.AdventurerResponse;
import com.tavernquest.dto.MissionResponse;
import com.tavernquest.mapper.AdventurerMapper;
import com.tavernquest.mapper.MissionMapper;
import com.tavernquest.service.AdventurerService;
import com.tavernquest.service.MissionService;

import jakarta.validation.Valid;

import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@RestController
@RequestMapping("/api/adventurers")
public class AdventurerController {

    private final AdventurerService adventurerService;
    private final MissionService missionService;

    public AdventurerController(
            AdventurerService adventurerService,
            MissionService missionService) {

        this.adventurerService = adventurerService;
        this.missionService = missionService;
    }

    @GetMapping
    public ResponseEntity<Page<AdventurerResponse>> getAllAdventurers(@PageableDefault(size = 10) Pageable pageable) {

        Page<AdventurerResponse> adventurers = adventurerService
                .getAdventurers(pageable)
                .map(AdventurerMapper::toResponse);

        return ResponseEntity.ok(adventurers);
    }

    @GetMapping("/{id}/missions")
    public ResponseEntity<List<MissionResponse>> getMissions(
            @PathVariable Long id) {

        List<MissionResponse> missions = missionService
                .getMissionsByAdventurerId(id)
                .stream()
                .map(mis -> new MissionResponse(
                        mis.getId(),
                        mis.getName(),
                        mis.getDescription(),
                        mis.getExperienceReward(),
                        mis.getGoldReward(),
                        mis.getAdventurer().getId(),
                        mis.isCompleted()
                ))
                .toList();

        return ResponseEntity.ok(missions);
    }

    @PostMapping
    public ResponseEntity<AdventurerResponse> postAdventurer(
            @RequestBody @Valid AdventurerRequest adventurerRequest) {

        Adventurer adventurer = new Adventurer(
                adventurerRequest.name(),
                adventurerRequest.advClass()
        );

        Adventurer createdAdventurer = adventurerService
                .createAdventurer(adventurer);

        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdAdventurer.getId())
                .toUri();

        return ResponseEntity.created(uri)
                .body(AdventurerMapper.toResponse(createdAdventurer));
    }

    @GetMapping("/status")
    public String getApiStatus() {
        return "TavernQuest API is running!";
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdventurerResponse> getAdventurerById(
            @PathVariable Long id) {

        Adventurer adventurer = adventurerService.getAdventurerById(id);

        return ResponseEntity.ok(AdventurerMapper.toResponse(adventurer));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AdventurerResponse> updateAdventurer(
            @PathVariable Long id,
            @RequestBody @Valid AdventurerRequest adventurerRequest) {

        Adventurer adventurer = new Adventurer(
                adventurerRequest.name(),
                adventurerRequest.advClass()
        );

        Adventurer updatedAdventurer = adventurerService
                .updateAdventurer(id, adventurer);

        return ResponseEntity.ok(AdventurerMapper.toResponse(updatedAdventurer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAdventurer(
            @PathVariable Long id) {

        adventurerService.deleteAdventurer(id);

        return ResponseEntity.noContent().build();
    }
}