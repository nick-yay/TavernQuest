package com.tavernquest;

import com.tavernquest.adventurer.AdvClass;
import com.tavernquest.adventurer.Adventurer;

public class Main {
    public static void main(String[] args){
        Adventurer adv = new Adventurer("Patolino", AdvClass.WIZARD);
        System.out.println(adv);
        adv.gainExperience(150);
        System.out.println(adv);
    }
}
