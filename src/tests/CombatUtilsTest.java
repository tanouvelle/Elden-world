package tests;

import util.CombatUtils;
import util.LinkedAction;
import equipment.Item;
import characters.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;


/*
 * Tests for CombatUtils.java
 * Ensures that combat text parsing and loot generation work properly
 * Covers edge cases, randomisation consistency, and correct mapping of keywords to action nodes
 */
public class CombatUtilsTest {

    // New behaviors to cover more parsing and loot edge cases
    @Test
    void recognizesDefendKeywordAsBlocked() {
        LinkedAction chain = CombatUtils.buildActionChainFromText("Successfully defend and restored health", "attack");
        String printed = chain.print();
        assertTrue(printed.contains("blocked"), "Expected 'blocked' node when 'defend' appears in text");
        assertTrue(printed.contains("heal"), "Expected 'heal' node when 'restored' appears in text");
    }

    @Test
    void comboWithoutDamageDoesNotAddHit() {
        LinkedAction chain = CombatUtils.buildActionChainFromText("Executed a flashy combo but it was dodged", "attack");
        String printed = chain.print();
        assertTrue(printed.contains("combo"));
        assertTrue(printed.endsWith("miss"));
        assertFalse(printed.contains(" -> hit -> ") || printed.endsWith("hit"), "Should not include 'hit' when no hit/damage keywords are present");
    }

    @Test
    void damageWithoutHitStillCountsAsHitNode() {
        LinkedAction chain = CombatUtils.buildActionChainFromText("Dealt massive damage after crit", "attack");
        String printed = chain.print();
        assertTrue(printed.contains("crit"));
        assertTrue(printed.endsWith("hit"), "Damage keyword should map to 'hit' node");
    }

    @Test
    void rollLootForEachBossReturnsOnlyTheirItems() {
        Set<String> margit = Set.of("Golden Rune", "Margit's Shackle", "Talisman Pouch");
        Set<String> godrick = Set.of("Grafted Blade", "Godrick’s Crest", "Remembrance of the Grafted");
        Set<String> radahn = Set.of("Radahn’s Spear Tip", "Redmane Insignia", "Remembrance of the Starscourge");
        Set<String> rykard = Set.of("Serpent-Hunter Fragment", "Blasphemous Ember", "Remembrance of the Blasphemous");

        GameCharacter c1 = new GameCharacter("Margit the Fell Omen", new Rogue(), 30, 5, 5, 5);
        GameCharacter c2 = new GameCharacter("Godrick the Grafted", new Rogue(), 30, 5, 5, 5);
        GameCharacter c3 = new GameCharacter("General Radahn", new Rogue(), 30, 5, 5, 5);
        GameCharacter c4 = new GameCharacter("Rykard, Lord of Blasphemy", new Rogue(), 30, 5, 5, 5);

        for (int i = 0; i < 150; i++) {
            assertTrue(margit.contains(CombatUtils.rollLoot(c1).getName()));
            assertTrue(godrick.contains(CombatUtils.rollLoot(c2).getName()));
            assertTrue(radahn.contains(CombatUtils.rollLoot(c3).getName()));
            assertTrue(rykard.contains(CombatUtils.rollLoot(c4).getName()));
        }
    }

    @Test
    void actionChainIsCaseInsensitive() {
        LinkedAction chain = CombatUtils.buildActionChainFromText("CRITICAL Bleed then StAgGeR and Healed with COMBO Damage but Dodged", "AtTaCk");
        assertEquals("attack -> crit -> bleed/rot -> stagger -> heal -> combo -> hit -> miss", chain.print());
        assertEquals(8, chain.size());
    }

    @Test
    void chainWithMultipleKeywords() {
        String text = "Critical hit causes bleed and stagger but then healed, combo damage and miss";
        LinkedAction root = CombatUtils.buildActionChainFromText(text, "attack");
        assertEquals("attack -> crit -> bleed/rot -> stagger -> heal -> combo -> hit -> miss", root.print());
        assertEquals(8, root.size());
    }

    @Test
    void labelRootWithChosenAction() {
        LinkedAction root = CombatUtils.buildActionChainFromText("no effects here", "defend");
        assertEquals("defend", root.print());
        assertEquals(1, root.size());
    }

    @Test
    void blockedAndMissIndependently() {
        LinkedAction chain = CombatUtils.buildActionChainFromText(
            "Attack was blocked and then dodged leading to miss", "attack");
        assertTrue(chain.print().contains("blocked"));
        assertTrue(chain.print().endsWith("miss"));
    }

    @Test
    void maleniaLootTableIsCorrect() {
        GameCharacter malenia = new GameCharacter("Malenia, Blade of Miquella", new Rogue(), 85, 12, 6, 10);
        Set<String> allowed = Set.of("Rot Petal", "Miquella’s Charm", "Remembrance of the Rot Goddess");
        for (int i = 0; i < 200; i++) {
            Item it = CombatUtils.rollLoot(malenia);
            assertTrue(allowed.contains(it.getName()), "Unexpected item: " + it.getName());
        }
    }

    @Test
    void defaultLootIsSmithingStone() {
        GameCharacter unknown = new GameCharacter("Some Random", new Barbarian(), 50, 5, 5, 5);
        Item it = CombatUtils.rollLoot(unknown);
        assertEquals("Smithing Stone", it.getName());
        assertEquals(1, it.getPower());
    }
}
