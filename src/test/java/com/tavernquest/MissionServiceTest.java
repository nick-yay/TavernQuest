package com.tavernquest;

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

import com.tavernquest.adventurer.AdvClass;
import com.tavernquest.adventurer.Adventurer;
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
    void setUp(){
        missionService = new MissionService(missionRepository, adventurerRepository);
    }

    @Test
    void cancelMission_deletePendingMission(){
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
    void cancelMission_throwWhenCompleted(){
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
    void cancelMission_throwsWhenNotExist(){
        Long id = 0L;
        
        when(missionRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(MissionNotFoundException.class, () -> missionService.cancelMission(id));

        verify(missionRepository, never()).delete(any(Mission.class));
    }

    @Test
    void completeMission_setCompletedTrueAndUpdateAdventurerStats(){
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
}
