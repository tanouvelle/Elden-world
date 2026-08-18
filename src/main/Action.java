package main;

import characters.GameCharacter;

public class Action {

    public static String attack(GameCharacter attacker, GameCharacter defender, boolean isPlayerAttacking) {
        String result = attacker.attack(defender, isPlayerAttacking);
        return result;
    }
}