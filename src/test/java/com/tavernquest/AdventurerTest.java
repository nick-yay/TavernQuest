package com.tavernquest;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.tavernquest.adventurer.AdvClass;
import com.tavernquest.adventurer.Adventurer;
import com.tavernquest.exception.MissionAlreadyCompletedException;
import com.tavernquest.mission.Mission;
class AdventurerTest {

    @Test
    void shouldLevelUpWhenGaining150Experience() {
        Adventurer adventurer = new Adventurer("Aragorn", AdvClass.WARRIOR);

        adventurer.gainExperience(150);

        assertEquals(2, adventurer.getLevel());
        assertEquals(50, adventurer.getExperience());
    }

    @Test
    void shouldThrowExceptionWhenCompletingACompletedQuest(){
        Adventurer adventurer = new Adventurer("Gandalf", AdvClass.WIZARD);
        Mission mission = new Mission("Stop The Gobin Rampage",
                "Kill the globlins attacking the village", 200, 200, adventurer);

        mission.complete();

        assertThrows(MissionAlreadyCompletedException.class, () -> mission.complete());
    }

    @Test
    void shouldStopAtLevelOneHundred(){
        Adventurer adventurer = new Adventurer("Sung Jin Woo", AdvClass.WARRIOR);

        adventurer.gainExperience(1000000000);

        assertEquals(100, adventurer.getLevel());

        adventurer.gainExperience(500);

        assertEquals(100, adventurer.getLevel());
    }

    @Test
    void shouldThrowExceptionWhenGaining0Experience(){
        Adventurer adventurer = new Adventurer("Legolas", AdvClass.ARCHER);

        assertThrows(IllegalArgumentException.class, () -> adventurer.gainExperience(0));
    }

    @Test
    void shouldBeLevel2With300GoldAnd100Experience(){
        Adventurer adventurer = new Adventurer("Frodo", AdvClass.WIZARD);
        Mission mission = new Mission("Scape from Sauron",
                "Run as fast as you can to Gandalf", 200, 200, adventurer);

        mission.complete();

        assertEquals(2, adventurer.getLevel());
        assertEquals(300, adventurer.getGold());
        assertEquals(100, adventurer.getExperience());
    }

    @Test
    void shouldThrowExceptionWhenGainingNegativeExperience(){
        Adventurer adventurer = new Adventurer("Mikael", AdvClass.WIZARD);

        assertThrows(IllegalArgumentException.class, () -> adventurer.gainExperience(-50));
    }

    @Test
    void shouldBeCompleted(){
        Adventurer adventurer = new Adventurer("Makarov", AdvClass.WARRIOR);
        Mission mission = new Mission("Kill the Alien Invasor",
                "Kill the stranger", 50, 50, adventurer);

        mission.complete();

        assertTrue(mission.isCompleted());
    }

    @Test
    void shouldGainGoldOnlyOneTime(){
        Adventurer adventurer = new Adventurer("Uncle Max", AdvClass.WARRIOR);
        Mission mission = new Mission("Fix the plumbing",
                "The toilet is flooded", 50, 50, adventurer);

        mission.complete();

        assertEquals(150, adventurer.getGold());
        assertThrows(MissionAlreadyCompletedException.class, () -> mission.complete());
        assertEquals(150, adventurer.getGold());
    }
    @Test
	void contextLoads() {
	}

	@Test
	void shouldLevelUpWhenGainingExperience(){
		Adventurer adventurer = new Adventurer("Patolino", AdvClass.WIZARD);

		adventurer.gainExperience(150);

		assertEquals(2, adventurer.getLevel());
		assertEquals(50, adventurer.getExperience());
	}
}
