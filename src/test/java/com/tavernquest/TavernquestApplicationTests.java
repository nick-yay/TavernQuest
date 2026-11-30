package com.tavernquest;

import com.tavernquest.adventurer.AdvClass;
import com.tavernquest.adventurer.Adventurer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class TavernquestApplicationTests {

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
