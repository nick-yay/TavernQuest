package com.tavernquest.controller;

import com.tavernquest.adventurer.Adventurer;
import com.tavernquest.dto.AdventurerRequest;
import com.tavernquest.dto.AdventurerResponse;
import com.tavernquest.dto.MissionResponse;
import com.tavernquest.mapper.AdventurerMapper;
import com.tavernquest.mapper.MissionMapper;
import com.tavernquest.service.AdventurerService;
import com.tavernquest.service.MissionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.tavernquest.dto.MissionSummaryResponse;
import com.tavernquest.mapper.MissionSummaryMapper;

@Tag(name = "Adventurers", description = "Criação e gerenciamento de aventureiros")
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

    @Operation(summary = "Sumario de missões", description = "Retorna a quantidade de missões pendentes, concluidas e o total")
    @GetMapping("/{id}/mission-summary")
    public ResponseEntity<MissionSummaryResponse> getMissionSummary(@PathVariable Long id){
        return ResponseEntity.ok(MissionSummaryMapper.toResponse((missionService.missionSummary(id))));
    }


    @Operation(summary = "Lista aventureiros", description = "Retorna os aventureiros cadastrados de forma paginada.")
    @GetMapping
    public ResponseEntity<Page<AdventurerResponse>> getAllAdventurers(@PageableDefault(size = 10) Pageable pageable) {

        Page<AdventurerResponse> adventurers = adventurerService
                .getAdventurers(pageable)
                .map(AdventurerMapper::toResponse);

        return ResponseEntity.ok(adventurers);
    }

    @Operation(summary = "Lista missões de um aventureiro", description = "Retorna as missões associadas ao aventureiro informado pelo ID.")
    @GetMapping("/{id}/missions")
    public ResponseEntity<Page<MissionResponse>> getMissions(
            @PathVariable Long id, @PageableDefault(size = 10) Pageable pageable, @RequestParam(value = "completed",required = false) Boolean completed) {

        Page<MissionResponse> missions = missionService
                .getMissionsByAdventurerId(id, pageable, completed)
                .map(mis -> new MissionResponse(
                        mis.getId(),
                        mis.getName(),
                        mis.getDescription(),
                        mis.getExperienceReward(),
                        mis.getGoldReward(),
                        mis.getAdventurer().getId(),
                        mis.isCompleted()
                ));

        return ResponseEntity.ok(missions);
    }

    @Operation(summary = "Cria um aventureiro", description = "Cadastra um novo aventureiro com os dados enviados na requisição.")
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

    @Operation(summary = "Verifica o status da API", description = "Retorna uma mensagem indicando que a API está em execução.")
    @GetMapping("/status")
    public String getApiStatus() {
        return "TavernQuest API is running!";
    }

    @Operation(summary = "Busca um aventureiro pelo ID", description = "Retorna os dados do aventureiro correspondente ao ID informado.")
    @GetMapping("/{id}")
    public ResponseEntity<AdventurerResponse> getAdventurerById(
            @PathVariable Long id) {

        Adventurer adventurer = adventurerService.getAdventurerById(id);

        return ResponseEntity.ok(AdventurerMapper.toResponse(adventurer));
    }

    @Operation(summary = "Atualiza um aventureiro", description = "Atualiza os dados do aventureiro correspondente ao ID informado.")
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

    @Operation(summary = "Exclui um aventureiro", description = "Remove o aventureiro correspondente ao ID informado.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAdventurer(
            @PathVariable Long id) {

        adventurerService.deleteAdventurer(id);

        return ResponseEntity.noContent().build();
    }
}