package tests;


import characters.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GameCharacterTest {

    @Test
    public void testCharacterTakesDamage() {
        GameCharacter player = new GameCharacter("Tarnished", new Barbarian(), 100, 10, 5, 4);
        GameCharacter enemy = new GameCharacter("Dummy", new Rogue(), 50, 5, 3, 3);
        player.attack(enemy, true);
        assertTrue(enemy.getCurrentHealth() < 50);
    }

    @Test
    public void testHealDoesNotExceedMaxHP() {
        GameCharacter mage = new GameCharacter("Mage", new Mage(), 100, 6, 3, 8);
        mage.currentHealth = 95;
        mage.useSpecial(null);
        assertTrue(mage.getCurrentHealth() <= mage.getMaxHealth());
    }
}
