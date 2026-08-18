package util;

import characters.GameCharacter;
import equipment.Item;

public class CombatUtils {

    public static LinkedAction buildActionChainFromText(String combatText, String chosenAction) {
        // What the player/enemy tried to do this turn
        LinkedAction root = new LinkedAction(chosenAction.toLowerCase());
        LinkedAction cursor = root;

        String t = combatText.toLowerCase();

        // Check for certain combat events based on keywords
        if (t.contains("critical") || t.contains("crit")) {
            cursor.next = new LinkedAction("crit");
            cursor = cursor.next;
        }
        if (t.contains("bleed") || t.contains("rot")) {
            cursor.next = new LinkedAction("bleed/rot");
            cursor = cursor.next;
        }
        if (t.contains("blocked") || t.contains("defend")) {
            cursor.next = new LinkedAction("blocked");
            cursor = cursor.next;
        }
        if (t.contains("stagger") || t.contains("stunned")) {
            cursor.next = new LinkedAction("stagger");
            cursor = cursor.next;
        }
        if (t.contains("healed") || t.contains("restored")) {
            cursor.next = new LinkedAction("heal");
            cursor = cursor.next;
        }
        if (t.contains("combo")) {
            cursor.next = new LinkedAction("combo");
            cursor = cursor.next;
        }
        if (t.contains("hit") || t.contains("damage")) {
            cursor.next = new LinkedAction("hit");
            cursor = cursor.next;
        }
        if (t.contains("miss") || t.contains("dodged")) {
            cursor.next = new LinkedAction("miss");
            cursor = cursor.next; // this value isn't used however doesn't affect functionality
        }

        // Return the full constructed chain
        return root;
    }
    public static Item rollLoot(GameCharacter enemy) {
        //BOSS LOOT TABLE !!
        String n = enemy.getName();
        int r = (int) (Math.random() * 100) + 1; // random number 1–100

        // MARGIT
        if (n.contains("Margit")) {
            if (r < 60)
                return new Item("Golden Rune", 1);
            if (r < 90)
                return new Item("Margit's Shackle", 2);
            return new Item("Talisman Pouch", 3);
        }

        // GODRICK
        if (n.contains("Godrick")) {
            if (r < 50)
                return new Item("Grafted Blade", 3);
            if (r < 85)
                return new Item("Godrick’s Crest", 2);
            return new Item("Remembrance of the Grafted", 4);
        }

        // RADAHN
        if (n.contains("Radahn")) {
            if (r < 50)
                return new Item("Radahn’s Spear Tip", 3);
            if (r < 85)
                return new Item("Redmane Insignia", 2);
            return new Item("Remembrance of the Starscourge", 4);
        }

        // RYKARD
        if (n.contains("Rykard")) {
            if (r < 50)
                return new Item("Serpent-Hunter Fragment", 3);
            if (r < 85)
                return new Item("Blasphemous Ember", 2);
            return new Item("Remembrance of the Blasphemous", 4);
        }

        // MALENIA
        if (n.contains("Malenia")) {
            if (r < 50)
                return new Item("Rot Petal", 2);
            if (r < 85)
                return new Item("Miquella’s Charm", 3);
            return new Item("Remembrance of the Rot Goddess", 5);
        }

        // Default fallback loot for unknown enemies - won't be reached in normal gameplay
        return new Item("Smithing Stone", 1);
    }
}
