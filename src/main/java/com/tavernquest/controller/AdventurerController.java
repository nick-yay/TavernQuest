package com.tavernquest.controller;

import com.tavernquest.adventurer.Adventurer;
import com.tavernquest.dto.AdventurerRequest;
import com.tavernquest.dto.AdventurerResponse;
import com.tavernquest.service.AdventurerService;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/adventurers")
public class AdventurerController {
    private final AdventurerService adventurerService;

    public AdventurerController(AdventurerService adventurerService) {
        this.adventurerService = adventurerService;
    }

    @GetMapping
    public ResponseEntity<List<AdventurerResponse>> getAllAdventurers() {
        List<AdventurerResponse> adventurers = 
                adventurerService.getAdventurers()
                    .stream()
                    .map(
                        adv -> new AdventurerResponse(
                            adv.getId(),
                            adv.getName(),
                            adv.getAdvClass(),
                            adv.getLevel(),
                            adv.getExperience(),
                            adv.getGold()
                        )
                    )
                    .collect(Collectors.toList());
        return ResponseEntity.ok(adventurers);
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

        AdventurerResponse adventurerResponse = new AdventurerResponse(createdAdventurer.getId(),
                createdAdventurer.getName(), createdAdventurer.getAdvClass(), createdAdventurer.getLevel(),
                createdAdventurer.getExperience(), createdAdventurer.getGold());

        return ResponseEntity
                .created(uri)
                .body(adventurerResponse);
    }

    @GetMapping("/status")
    public String getApiStatus() {
        return "TavernQuest API is running!";
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdventurerResponse> getAdventurerById(@PathVariable long id) {
        Adventurer adventurer = adventurerService.getAdventurerById(id);
        AdventurerResponse adventurerResponse = new AdventurerResponse(adventurer.getId(), adventurer.getName(),
        adventurer.getAdvClass(), adventurer.getLevel(), adventurer.getExperience(),
        adventurer.getGold());

        return ResponseEntity.ok(adventurerResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AdventurerResponse> updateAdventurer(@PathVariable long id, @RequestBody @Valid AdventurerRequest adventurerRequest) {
        Adventurer adventurer = new Adventurer(adventurerRequest.name(), adventurerRequest.advClass());
        Adventurer newAdventurer = adventurerService.updateAdventurer(id, adventurer);
        return ResponseEntity.ok(
            new AdventurerResponse(
                newAdventurer.getId(),
                newAdventurer.getName(),
                newAdventurer.getAdvClass(),
                newAdventurer.getLevel(),
                newAdventurer.getExperience(),
                newAdventurer.getGold()
            )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAdventurer(@PathVariable long id) {
        adventurerService.deleteAdventurer(id);

        return ResponseEntity.noContent().build();
    }
}
