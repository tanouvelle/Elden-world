package characters;

import equipment.Inventory;
import equipment.Item;

public class GameCharacter {

    public CharacterClass cClass;
    public String name, location, deathLine, victoryLine;
    public int maxHealth, currentHealth, strength, defence, speed;
    public boolean isDefending = false;

    public boolean usedSpecial = false;
    public int specialTurns = 0;
    public boolean specialActive = false;
    public int specialCooldown = 0;

    private final Inventory inventory = new Inventory();

    public Inventory getInventory() {
        return inventory;
    }

    public void pickUp(Item item) {
        inventory.addItem(item);
        /*
         * this.strength += Math.max(0, item.getPower());
         * this.defence += Math.max(0, item.getPower());
         * //no permanent stat change as it made the player too overpowered
         */
        System.out.println(name + " picked up: " + item);
    }

    private int itemBonus() {
        // only use the two strongest items to avoid overpowered stats
        int best = 0, second = 0;

        for (equipment.Item it : inventory.getItems()) {
            int p = Math.max(0, it.getPower());
            if (p >= best) {
                second = best;
                best = p;
            } else if (p > second) {
                second = p;
            }
        }

        int sumTopTwo = best + second;
        int bonus = Math.min(sumTopTwo, 3); // cap at +3 bonus
        return bonus;
    }

    // A parameterized constructor for character class
    public GameCharacter(String name, CharacterClass cClass, int health, int str, int def, int spd) {
        this.name = name;
        this.cClass = cClass;
        this.maxHealth = health;
        this.currentHealth = health;
        this.strength = str;
        this.defence = def;
        this.speed = spd;
        this.deathLine = "...";
    }

    // A parameterized constructor for the enemy
    public GameCharacter(String name, CharacterClass cClass, int health, int str, int def, int spd, String deathLine,
            String location, String victoryLine) {
        this.name = name;
        this.cClass = cClass;
        this.maxHealth = health;
        this.currentHealth = health;
        this.strength = str;
        this.defence = def;
        this.speed = spd;
        this.deathLine = deathLine;
        this.location = location;
        this.victoryLine = victoryLine;
    }

    // Character's special ability depending on class
    @SuppressWarnings("ConvertToStringSwitch")
    public String useSpecial(GameCharacter opponent) {
        if (specialCooldown > 0) {
            return name + " cannot use Special. Recharging for " + specialCooldown + " more turn(s).";
        }

        usedSpecial = true;
        if (cClass.name.equals("Mage")) {
            int healAmount = (int) (Math.round(maxHealth / 3.0 / 10) * 10); // just wanted to make it to the nearest 10
            currentHealth = Math.min(currentHealth + healAmount, maxHealth);
            specialCooldown = 5;
            return name + " uses Heal! Restores " + healAmount + " HP. [HEAL]";
        } else if (cClass.name.equals("Barbarian")) {
            int baseDamage = (int) ((strength * 1.5) - opponent.defence + (Math.random() * 6));
            baseDamage = Math.max(0, baseDamage);
            opponent.currentHealth = Math.max(0, opponent.currentHealth - baseDamage);
            specialCooldown = 5;
            return name + " unleashes a furious strike! Deals " + baseDamage + " damage! [STAGGER]";
        } else if (cClass.name.equals("Engineer")) {
            specialTurns = 2;
            specialCooldown = 5;
            return name + " activates Shield! Negates all damage for 2 turns. [BLOCK]";
        } else if (cClass.name.equals("Rogue")) {
            specialTurns = 2;
            specialCooldown = 5;
            return name + " activates Evasion! Dodges all attacks for 2 turns. [MISS]";
        }
        return "No special ability available.";
    }

    public void tickSpecialCooldown() {
        if (specialCooldown > 0) {
            specialCooldown--;
        }
        if (specialTurns > 0) {
            specialTurns--;
        }
    }

    // Resets special ability usage
    public void resetSpecial() {
        this.usedSpecial = false;
        this.specialTurns = 0;
        this.specialActive = false;
        this.specialCooldown = 0;
    }

    public String getLocation() {
        return location;
    }

    public String getVictoryLine() {
        return victoryLine;
    }

    public String getName() {
        return name;
    }

    public int getCurrentHealth() {
        return currentHealth;
    }

    public String getDeathLine() {
        return deathLine;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public boolean isAlive() {
        return currentHealth > 0;
    }

    // Restores player's health after a battle
    public void restoreHealth() {
        this.currentHealth = maxHealth;
        System.out.println(
                "\nThe Tarnished sits at the grace. Their health has been restored to full: " + maxHealth + " HP.");
    }

    public void setDefending(boolean defending) {
        this.isDefending = defending;
    }

    public boolean isDefending() {
        return isDefending;
    }

    // User attack where there is a chance to land a combo
    public String attack(GameCharacter opponent, boolean isPlayerAttacking) {
        String output = "";

        if (isPlayerAttacking) {
            int comboChance = 5 + (this.speed / 2);
            boolean isCombo = Math.random() * 100 < comboChance;

            if (isCombo) {
                int comboHits = 2 + (int) (Math.random() * 3);
                output = output + this.name + " launches a combo attack! " + comboHits + " hits!\n";
                output = output + comboAttack(this, opponent, comboHits, isPlayerAttacking);
                return output;
            }
        }

        // A single hit attack is done if not a combo
        output = output + singleAttack(this, opponent, isPlayerAttacking);
        return output;
    }

    // Recursively uses singleAttack to do a combo
    public String comboAttack(GameCharacter attacker, GameCharacter defender, int hitsRemaining,
            boolean isPlayerAttacking) {
        if (hitsRemaining <= 0) {
            return "";
        }

        String result = "";
        result = result + "Combo hit " + hitsRemaining + "!\n";
        result = result + singleAttack(attacker, defender, isPlayerAttacking) + "\n";
        result = result + comboAttack(attacker, defender, hitsRemaining - 1, isPlayerAttacking);
        return result;
    }

    // Single attacks
    public String singleAttack(GameCharacter attacker, GameCharacter opponent, boolean isPlayerAttacking) {
        String output = "";

        if (!isPlayerAttacking) {
            int dodgeChance = 5 + (opponent.speed / 2);
            if (Math.random() * 100 < dodgeChance) {
                output = output + "Miss! " + opponent.name + " dodged the attack! [MISS]";
                return output;
            }
        }

        if (attacker.cClass.name.equals("Mage")) {
            int spellPower = (attacker.strength * 2 / 3) + attacker.itemBonus() + (int) (Math.random() * 5);
            int resist = (int) Math.floor(opponent.defence * 0.5);
            int totalSpellDamage = Math.max(1, spellPower - resist);

            if (Math.random() < 0.10) {
                totalSpellDamage += 2;
                output = output.trim() + " [BURN]\n";
            }

            opponent.currentHealth = Math.max(0, opponent.currentHealth - totalSpellDamage);
            output = output + attacker.name + " casts a spell on " + opponent.name + ", dealing " + totalSpellDamage
                    + " points of magical damage!";
            return output;
        }

        // Calculating character base and critical damage and the chances of landing a critical
        int effAttack = attacker.strength + attacker.itemBonus();
        int effDefence = opponent.defence + opponent.itemBonus();
        int baseDamage = Math.max(0, effAttack - effDefence + (int) (Math.random() * 6));
        int critChance = 5 + (attacker.strength / 2);
        boolean isCrit = Math.random() * 100 < critChance;
        int finalDamage = baseDamage;

        if (isCrit) {
            finalDamage = finalDamage + (int) (baseDamage * 0.10);
            output = output + "Critical hit! " + attacker.name + " deals devastating damage!\n";

            // [CRIT] tag and 25% chance for bleed or rot (+2 damage)
            if (Math.random() < 0.25) {
                if (Math.random() < 0.5) {
                    finalDamage += 2;
                    output = output.trim() + " [BLEED]\n";
                } else {
                    finalDamage += 2;
                    output = output.trim() + " [ROT]\n";
                }
            }
        }

        if (finalDamage == 0) {
            output = output + attacker.name + "'s attack couldn't penetrate " + opponent.name + "'s defence! [BLOCK]\n";
            return output;
        }
        // When enemy chooses to defend
        if (!isPlayerAttacking && opponent.isDefending()) {
            int rngBonus = (int) (Math.random() * opponent.defence);
            double totalReduction = 0.8 + (rngBonus / 100.0);
            totalReduction = Math.min(totalReduction, 0.95);
            finalDamage = (int) (finalDamage * (1 - totalReduction));
            opponent.setDefending(false);
            output = output + opponent.name + " blocked the attack, reducing most of the damage! [BLOCK]\n";
        }

        // Calculating damage done to enemy
        opponent.currentHealth = Math.max(0, opponent.currentHealth - finalDamage);

        // System output of who attacked who and dealt how much damage
        output = output + attacker.name + " attacked " + opponent.name + "!\n" + opponent.name + " took " + finalDamage
                + " points of damage!";
        return output;
    }
}