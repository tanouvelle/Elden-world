package main;

import characters.*;
import equipment.Item;
import java.util.*;
import util.CombatUtils;
import util.LinkedAction;
import util.RunSummary;

/*
 * Client.java runs the whole gameplay loop:
 * - Class selection
 * - Boss selection
 * - Battle loop
 * - Loot drops
 * - Run summary 
 */
public class Client {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean playing = true;

        while (playing) {
            GameCharacter player = null;
            int bossesDefeated = 0;
            String lastBossName = null;
            String killedBy = null;

            // Keeps prompting until the player picks a valid class
            boolean validClassChosen = false;
            while (!validClassChosen) {
                System.out.println("\n--- ELDEN WORD ---");
                System.out.println("Choose your class:");
                System.out.println("1. Barbarian  (Attack: 9, Defence: 5, Speed: 4)");
                System.out.println("2. Mage       (Attack: 6, Defence: 3, Speed: 8)");
                System.out.println("3. Rogue      (Attack: 8, Defence: 5, Speed: 10)");
                System.out.println("4. Engineer   (Attack: 4, Defence: 10, Speed: 4)");
                System.out.print("\n> ");

                String classChoice = scanner.nextLine().trim();
                if (classChoice.equals("1") || classChoice.equalsIgnoreCase("barbarian")) {
                    player = new GameCharacter("Tarnished (You)", new Barbarian(), 100, 9, 5, 4);
                    validClassChosen = true;
                } else if (classChoice.equals("2") || classChoice.equalsIgnoreCase("mage")) {
                    player = new GameCharacter("Tarnished (You)", new Mage(), 100, 6, 3, 8);
                    validClassChosen = true;
                } else if (classChoice.equals("3") || classChoice.equalsIgnoreCase("rogue")) {
                    player = new GameCharacter("Tarnished (You)", new Rogue(), 100, 8, 5, 10);
                    validClassChosen = true;
                } else if (classChoice.equals("4") || classChoice.equalsIgnoreCase("engineer")) {
                    player = new GameCharacter("Tarnished (You)", new Engineer(), 100, 4, 10, 4);
                    validClassChosen = true;
                } else {
                    // Soft error for invalid class choice - keeps loop going without crashing
                    System.out.println("Foolish choice, try again Tarnished...");
                }
            }

            // Creation of Enemies - preloads the bosses
            List<GameCharacter> bosses = new ArrayList<>();
            bosses.add(new GameCharacter("Margit, the Fell Omen", new Rogue(), 60, 8, 6, 6,
                    "Put these foolish ambitions... to rest...", "Castleward Tunnel",
                    "Thy foolishness... ends here..."));
            bosses.add(new GameCharacter("Godrick the Grafted", new Barbarian(), 70, 9, 7, 5,
                    "I... am the lord... of all that is golden...", "Stormveil Castle",
                    "Bow before the lord of all that is golden!"));
            bosses.add(new GameCharacter("Radahn, Starscourge", new Barbarian(), 80, 10, 9, 4,
                    "Let the stars... shine once more...", "Redmane Castle", "The stars... remain mine..."));
            bosses.add(new GameCharacter("Rykard, Lord of Blasphemy", new Engineer(), 90, 11, 10, 3,
                    "Devour... the gods...", "Volcano Manor", "More... to devour..."));
            bosses.add(new GameCharacter("Malenia, Blade of Miquella", new Rogue(), 85, 12, 6, 10,
                    "I am Malenia... Blade of Miquella...", "Haligtree", "I have never known defeat..."));

            // A loop for battles while there are still enemies and the player is alive
            while (!bosses.isEmpty() && player != null && player.isAlive()) {
                GameCharacter enemy;

                if (bosses.size() == 5) {
                    enemy = bosses.remove(0);
                } else {
                    // Allows player to choose next boss location
                    System.out.println("\nChoose your next path:");
                    Collections.shuffle(bosses);
                    for (int i = 0; i < bosses.size(); i++) {
                        System.out.println((i + 1) + ". " + bosses.get(i).getLocation());
                    }
                    System.out.print("\n> ");
                    int chosenIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
                    enemy = bosses.remove(chosenIndex);
                }

                // The fight begins...
                System.out.println("\n--- BATTLE BEGINS! ---");

                while (player.isAlive() && enemy.isAlive()) {
                    // player and enemy status'
                    System.out.println("\n------------------------------------");
                    System.out.println("Status:");
                    System.out.println(player.getName() + " - HP: " + player.getCurrentHealth());
                    System.out.println(enemy.getName() + " - HP: " + enemy.getCurrentHealth());
                    System.out.println("Inventory Power: " + player.getInventory().totalPower());
                    System.out.println("------------------------------------");

                    // Player options
                    System.out.println("1. Attack");
                    System.out.println("2. Use Special Ability");
                    System.out.println("3. Defend");
                    System.out.println("4. Quit game");
                    System.out.print("\n> ");
                    String choice = scanner.nextLine().trim().toLowerCase();

                    // apply cooldown tick at start of turn
                    String turnText;
                    player.tickSpecialCooldown();
                    String label;

                    if (choice.equals("1") || choice.equals("attack")) {
                        turnText = "\n" + player.attack(enemy, true);
                        label = "attack";
                        System.out.println(turnText);

                    } else if (choice.equals("2") || choice.equals("special")) {
                        turnText = "\n" + player.useSpecial(enemy);
                        label = "special";
                        System.out.println(turnText);

                    } else if (choice.equals("3") || choice.equals("defend")) {
                        player.setDefending(true);
                        turnText = "\n" + player.getName() + " takes a defensive stance!";
                        label = "defend";
                        System.out.println(turnText);

                    } else if (choice.equals("4") || choice.equals("quit") || choice.equals("exit")) {
                        System.out.print("Are you sure you want to abandon the battle? (yes/no): ");
                        String confirm = scanner.nextLine().trim().toLowerCase();
                        if (confirm.equals("yes") || confirm.equals("y")) {
                            System.out.println("\nThe Tarnished lays down their arms... The journey ends here.");
                            scanner.close();
                            return; // fully end the game
                        } else {
                            System.out.println("You steel your resolve and continue fighting!");
                            continue; // stay in battle
                        }

                    } else {
                        turnText = "\nWomp Womp! That's not a move! You lose your turn.";
                        label = "invalid";
                        System.out.println(turnText);
                    }

                    // Builds action chain for player
                    LinkedAction chain = CombatUtils.buildActionChainFromText(turnText, label);
                    System.out.println("Turn chain: " + chain.print() + "  [steps=" + chain.size() + "]");

                    // Check if enemy has been slain
                    if (!enemy.isAlive()) {
                        bossesDefeated++;
                        lastBossName = enemy.getName();
                        System.out.println("\n" + enemy.getName() + " has been slain.");
                        System.out.println("\n" + enemy.getName() + " : \"" + enemy.getDeathLine() + "\"");
                        System.out.println("\n⚔ Total Inventory Power: [" + player.getInventory().totalPower() + "]");

                        // LOOT DROP (but skips Malenia phase 1 because she has another phase)
                        boolean isMaleniaPhase1 = enemy.getName().equals("Malenia, Blade of Miquella");
                        if (!isMaleniaPhase1) {
                            Item loot = CombatUtils.rollLoot(enemy);
                            if (loot != null) {
                                player.pickUp(loot);
                                System.out
                                        .println("\nLoot acquired: " + loot + "  (+" + loot.getPower() + " to stats)");
                                System.out.println("[Inventory Power] -> " + player.getInventory().totalPower());
                            }
                        }

                        // Malenia PHASE TWO!!!
                        if (enemy.getName().equals("Malenia, Blade of Miquella")) {
                            System.out.println("\nBut wait... Malenia rises once more!");

                            player.currentHealth = 100;
                            player.resetSpecial();
                            System.out.println("\nA flask of Crimson Tears is consumed." + player.getName()
                                    + "is restored to 100 HP, and special ability is ready to use.");
                            enemy = new GameCharacter("Malenia, Goddess of Rot", new Rogue(), 100, 14, 7, 12,
                                    "Finally... true rot takes hold...", enemy.getLocation(),
                                    "Rot will consume all...");
                            continue;
                        }

                        // Restore player health and special ability after battle
                        player.restoreHealth();
                        player.resetSpecial();

                        // stops the loop when enemy has been slain
                        break;
                    }

                    System.out.println("\nEnemy turn...");
                    String enemyText = enemy.attack(player, false);
                    System.out.println(enemyText);
                    enemy.tickSpecialCooldown();

                    LinkedAction enemyChain = CombatUtils.buildActionChainFromText(enemyText, "attack");
                    System.out.println("Enemy chain: " + enemyChain.print() + "  [steps=" + enemyChain.size() + "]");

                    // When player dies in battle
                    if (!player.isAlive()) {
                        killedBy = enemy.getName();
                        System.out.println("\n" + player.getName() + " has been slain!");
                        System.out.println("\n" + enemy.getName() + " : \"" + enemy.getVictoryLine() + "\"");
                        break;
                    }
                }
            }

            // Win message
            if (player != null && player.isAlive()) {
                System.out.println("\nTarnished... You are worthy");
            }

            // Allows the player to restart
            System.out.print("\nThe grace calls upon you... Continue? (yes/no): ");
            String input = scanner.nextLine().trim().toLowerCase();

            if (!input.equals("yes") && !input.equals("y")) {
                playing = false;
                RunSummary.write(player, lastBossName, bossesDefeated, killedBy);
                System.out.println("Until we meet again... Tarnished...");
            }
        }
        scanner.close();
    }
}
