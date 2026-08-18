package util;

import characters.GameCharacter;
import equipment.Item;
import java.io.FileWriter;
import java.io.IOException;

/*
 * RunSummary.java is a utility class that saves a quick summary of the
 * player's progress after finishing the game or quitting.
 * 
 * I had kept this class separate from Client to make things cleaner and avoid
 * cluttering the gameplay logic.
 */

public class RunSummary {

    public static void write(GameCharacter player, String lastBossName, int bossesDefeated, String killedBy) {
        try (FileWriter writer = new FileWriter("run_summary.txt")) {
            writer.write("=== Elden Word - Run Summary ===\n");
            writer.write("Player Class: " + player.cClass.name + "\n");
            writer.write("Final HP: " + player.getCurrentHealth() + "/" + player.getMaxHealth() + "\n");
            writer.write("Bosses Defeated: " + bossesDefeated + "\n");

            if (killedBy != null) {
                writer.write("Fallen to: " + killedBy + "\n");
            }

            if (bossesDefeated > 0 && lastBossName != null) {
                writer.write("Last Boss Defeated: " + lastBossName + "\n");
            }

            writer.write("\nInventory Power: " + player.getInventory().totalPower() + "\n\n");

            writer.write("Items Collected:\n");
            if (player.getInventory().getItems().isEmpty()) {
                writer.write(" - None\n");
            } else {
                for (Item it : player.getInventory().getItems()) {
                    writer.write(" - " + it.getName() + " (Power: " + it.getPower() + ")\n");
                }
            }

            writer.write("\nThank you tarnished for playing Elden Word... Now on to the quest of life.\n");
            System.out.println("\nRun summary saved to 'run_summary.txt'");
        } catch (IOException e) {
            System.out.println(" Could not save run summary: " + e.getMessage());
        }
    }
}
