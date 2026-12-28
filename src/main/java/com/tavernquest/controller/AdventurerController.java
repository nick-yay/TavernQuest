package com.tavernquest.controller;

import com.tavernquest.adventurer.Adventurer;
import com.tavernquest.dto.AdventurerRequest;
import com.tavernquest.dto.AdventurerResponse;
import com.tavernquest.dto.MissionResponse;
import com.tavernquest.service.AdventurerService;
import com.tavernquest.service.MissionService;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/adventurers")
public class AdventurerController {
    private final AdventurerService adventurerService;
    private final MissionService missionService;

    public AdventurerController(AdventurerService adventurerService,
                                MissionService missionService) {
        this.adventurerService = adventurerService;
        this.missionService = missionService;
    }

    private AdventurerResponse toResponse(Adventurer adv){
        return new AdventurerResponse(
                adv.getId(),
                adv.getName(),
                adv.getAdvClass(),
                adv.getLevel(),
                adv.getExperience(),
                adv.getGold()
        );
    }

    @GetMapping
    public ResponseEntity<List<AdventurerResponse>> getAllAdventurers() {
        List<AdventurerResponse> adventurers = 
                adventurerService.getAdventurers()
                    .stream()
                    .map(this::toResponse)
                    .toList();
        return ResponseEntity.ok(adventurers);
    }

    @GetMapping("/{id}/missions")
    public ResponseEntity<List<MissionResponse>> getMissions(@PathVariable Long id){
        List<MissionResponse> missions =
                missionService.getMissionsByAdventurerId(id)
                        .stream()
                        .map(
                                mis -> new MissionResponse(
                                        mis.getId(),
                                        mis.getName(),
                                        mis.getDescription(),
                                        mis.getExperienceReward(),
                                        mis.getGoldReward(),
                                        mis.getAdventurer().getId(),
                                        mis.isCompleted()
                                )
                        )
                        .toList();

        return ResponseEntity.ok(missions);
    }

    @PostMapping
    public ResponseEntity<AdventurerResponse> postAdventurer(@RequestBody @Valid AdventurerRequest adventurerRequest) {
        Adventurer adventurer = new Adventurer(adventurerRequest.name(), adventurerRequest.advClass());
        Adventurer createdAdventurer = adventurerService.createAdventurer(adventurer);

        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdAdventurer.getId())
                .toUri();

        return ResponseEntity
                .created(uri)
                .body(toResponse(createdAdventurer));
    }

    @GetMapping("/status")
    public String getApiStatus() {
        return "TavernQuest API is running!";
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdventurerResponse> getAdventurerById(@PathVariable long id) {

        Adventurer adventurer = adventurerService.getAdventurerById(id);

        return ResponseEntity.ok(toResponse(adventurer));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AdventurerResponse> updateAdventurer(@PathVariable long id, @RequestBody @Valid AdventurerRequest adventurerRequest) {

        Adventurer adventurer = new Adventurer(adventurerRequest.name(), adventurerRequest.advClass());
        Adventurer newAdventurer = adventurerService.updateAdventurer(id, adventurer);

        return ResponseEntity.ok(toResponse(newAdventurer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAdventurer(@PathVariable long id) {
        adventurerService.deleteAdventurer(id);

        return ResponseEntity.noContent().build();
    }
}
