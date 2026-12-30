package com.tavernquest;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import org.mockito.invocation.Invocation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.tavernquest.adventurer.AdvClass;
import com.tavernquest.adventurer.Adventurer;
import com.tavernquest.exception.AdventurerNotFoundException;
import com.tavernquest.exception.MissionAlreadyCompletedException;
import com.tavernquest.exception.MissionNotFoundException;
import com.tavernquest.mission.Mission;
import com.tavernquest.repository.AdventurerRepository;
import com.tavernquest.repository.MissionRepository;
import com.tavernquest.service.MissionService;

@ExtendWith(MockitoExtension.class)
class MissionServiceTest {

    @Mock
    private MissionRepository missionRepository;

    @Mock
    private AdventurerRepository adventurerRepository;

    @Mock
    private MissionService missionService;

    @BeforeEach
    void setUp() {
        missionService = new MissionService(missionRepository, adventurerRepository);
    }

    @Test
    void cancelMission_deletePendingMission() {
        Long id = 1L;
        Adventurer adventurer = mock(Adventurer.class);
        Mission mission;
        mission = new Mission(
                "Goblin Hunt",
                "Defeat the goblins",
                100,
                50,
                adventurer
        );

        when(missionRepository.findById(id)).thenReturn(Optional.of(mission));

        missionService.cancelMission(id);

        verify(missionRepository).delete(mission);
    }

    @Test
    void cancelMission_throwWhenCompleted() {
        Long id = 1L;
        Adventurer adventurer = mock(Adventurer.class);

        Mission mission = new Mission(
                "Reach the sky",
                "Row Row Row Row Fight the Powa",
                500,
                250,
                adventurer
        );

        mission.complete();

        when(missionRepository.findById(id)).thenReturn(Optional.of(mission));

        assertThrows(MissionAlreadyCompletedException.class,
                () -> missionService.cancelMission(id));

        verify(missionRepository, never()).delete(mission);
    }

    @Test
    void cancelMission_throwsWhenNotExist() {
        Long id = 0L;

        when(missionRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(MissionNotFoundException.class, () -> missionService.cancelMission(id));

        verify(missionRepository, never()).delete(any(Mission.class));
    }

    @Test
    void completeMission_setCompletedTrueAndUpdateAdventurerStats() {
        Long id = 1L;

        Adventurer adventurer = new Adventurer("Legolas", AdvClass.ARCHER);
        Mission mission = new Mission(
                "Kill Sauron",
                "Destroy the One Ring and kill his master",
                150,
                200,
                adventurer
        );

        when(missionRepository.findById(id)).thenReturn(Optional.of(mission));

        Mission completedMission = missionService.completeMission(id);

        assertTrue(completedMission.isCompleted());
        assertEquals(2, adventurer.getLevel());
        assertEquals(50, adventurer.getExperience());
        assertEquals(300, adventurer.getGold());
    }

    @Test
    void updateMission_shouldUpdateTheData() {
        Long id = 1L;
        Long adventurerId = 2L;

        Adventurer adventurer = mock(Adventurer.class);
        when(adventurer.getId()).thenReturn(adventurerId);

        Mission mission = new Mission(
                "Kill Sauron",
                "Destroy the One Ring and kill his master",
                150,
                200,
                adventurer
        );

        when(missionRepository.findById(id)).thenReturn(Optional.of(mission));
        when(adventurerRepository.findById(adventurerId)).thenReturn(Optional.of(adventurer));

        Mission updatedMission = missionService.updateMission(
                id,
                "Kill the Goblins",
                "Defeat the little ones",
                50,
                100,
                adventurerId
        );

        assertEquals("Kill the Goblins", updatedMission.getName());
        assertEquals("Defeat the little ones", updatedMission.getDescription());
        assertEquals(50, updatedMission.getExperienceReward());
        assertEquals(100, updatedMission.getGoldReward());
        assertEquals(adventurerId, updatedMission.getAdventurer().getId());
    }

    @Test
    void updateMission_throwsWhenMissionIsCompleted() {
        Long id = 1L;
        Long adventurerId = 2L;

        Adventurer adventurer = new Adventurer("Gandalf", AdvClass.WIZARD);

        Mission mission = new Mission(
                "Kill Sauron",
                "Destroy the One Ring and kill his master",
                150,
                200,
                adventurer
        );

        when(missionRepository.findById(id)).thenReturn(Optional.of(mission));

        missionService.completeMission(id);

        assertThrows(MissionAlreadyCompletedException.class,
                () -> missionService.updateMission(
                        id,
                        "Kill the Goblins",
                        "Defeat the little ones",
                        50,
                        100,
                        adventurerId
                ));
    }

    @Test
    void updateMission_throwsWhenCannotFindAdventurer() {
        Long id = 1L;
        Long adventurerId = 2L;
        Mission mission = mock(Mission.class);

        when(missionRepository.findById(id)).thenReturn(Optional.of(mission));
        when(adventurerRepository.findById(adventurerId)).thenReturn(Optional.empty());

        assertThrows(AdventurerNotFoundException.class,
                () -> missionService.updateMission(
                        id,
                        "Kill the Goblins",
                        "Defeat the little ones",
                        50,
                        100,
                        adventurerId
                )
        );
        assertEquals(null, mission.getName());
    }

    @Test
    void updateMission_throwsWhenCannotFindMission() {
        Long id = 1L;
        Long adventurerId = 2L;

        when(missionRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(
                MissionNotFoundException.class,
                () -> missionService.updateMission(
                        id, "Kill the Goblins", "Defeat the little ones",
                        50, 100, adventurerId
                )
        );

        verify(adventurerRepository, never()).findById(adventurerId);
    }

    @Test
    void createMission_throwsWhenAdventurerNotFound() {
        Long id = 1L;
        when(adventurerRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(AdventurerNotFoundException.class,
                () -> missionService.createMission(
                        "Kill the Goblins",
                        "Defeat the little ones",
                        50,
                        100,
                        id
                ));
        verify(missionRepository, never()).save(any(Mission.class));
    }

    @Test
    void createMission_Created() {
        Long id = 1L;
        Adventurer adventurer = new Adventurer("Aragorn", AdvClass.WARRIOR);
        Mission mission;
        when(adventurerRepository.findById(id)).thenReturn(Optional.of(adventurer));
        when(missionRepository.save(any(Mission.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mission = missionService.createMission(
                "Kill the Goblins",
                "Defeat the little ones",
                50,
                100,
                id
        );

        assertEquals(adventurer, mission.getAdventurer());
        assertTrue(adventurer.getMissions().contains(mission));
        verify(missionRepository).save(mission);
    }
    
    @Test
    void missionComplete_doubleCompletion(){
        Long id = 1L;
        
        Adventurer adventurer = new Adventurer("Aragorn", AdvClass.WARRIOR);

        Mission mission = new Mission(
            "Walk the dog",
            "Try going to the park with him",
            100,
            50,
            adventurer
        );

        when(missionRepository.findById(id)).thenReturn(Optional.of(mission));

        missionService.completeMission(id);

        assertThrows(MissionAlreadyCompletedException.class, () -> missionService.completeMission(id));
        assertEquals(0, adventurer.getExperience());
        assertEquals(2, adventurer.getLevel());
        assertEquals(150, adventurer.getGold());
    }
    @Test
    void missionSummary_countsCompletedPendingAndTotalCorrectly(){
        Long id = 1L;
        Long mis1 = 2L;
        Adventurer adventurer = new Adventurer("Aragorn", AdvClass.WARRIOR);

        when(adventurerRepository.findById(id)).thenReturn(Optional.of(adventurer));
        when(missionRepository.save(any(Mission.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(adventurerRepository.existsById(id)).thenReturn(true);

        Mission mission1 = missionService.createMission(
            "Walk the dog",
            "Try going to the park with him",
            100,
            50,
            id
        );

        when(missionRepository.findById(mis1)).thenReturn(Optional.of(mission1));

        Mission mission2 = missionService.createMission(
            "Walk the dog",
            "Try going to the park with him",
            100,
            50,
            id
        );

        Mission mission3 = missionService.createMission(
            "Walk the dog",
            "Try going to the park with him",
            100,
            50,
            id
        );

        List<Mission> missions = new ArrayList<>();
        missions.add(mission1);
        missions.add(mission2);
        missions.add(mission3);

        when(missionRepository.findByAdventurer_Id(id)).thenReturn(missions);

        missionService.completeMission(mis1);

        int[] summary = missionService.missionSummary(id);

        assertEquals(1, summary[0]);
        assertEquals(2, summary[1]);
        assertEquals(3, summary[2]);
    }

    @Test
    void findByAdventurerId_filterCompletedMissions(){
        Long id = 1L;
        Long mis1 = 2L;
        Adventurer adventurer = new Adventurer("Aragorn", AdvClass.WARRIOR);

        when(adventurerRepository.findById(id)).thenReturn(Optional.of(adventurer));
        when(missionRepository.save(any(Mission.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(adventurerRepository.existsById(id)).thenReturn(true);

        Mission mission1 = missionService.createMission(
            "Walk the dog",
            "Try going to the park with him",
            100,
            50,
            id
        );

        when(missionRepository.findById(mis1)).thenReturn(Optional.of(mission1));

        Mission mission2 = missionService.createMission(
            "Walk the dog",
            "Try going to the park with him",
            100,
            50,
            id
        );

        Mission mission3 = missionService.createMission(
            "Walk the dog",
            "Try going to the park with him",
            100,
            50,
            id
        );

        missionService.completeMission(mis1);

        Pageable pageable = PageRequest.ofSize(10);

        when(missionRepository.findByCompletedAndAdventurer_Id(id, pageable, true)).thenReturn(new PageImpl<>(List.of(mission1)));

        List<Mission> missions = missionService.getMissionsByAdventurerId(id, pageable, true).getContent();

        assertEquals(1, missions.size());
    }

}
