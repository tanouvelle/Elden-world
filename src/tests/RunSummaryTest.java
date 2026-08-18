package tests;


import characters.*;
import equipment.Item;
import util.RunSummary;
import org.junit.jupiter.api.Test;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;

public class RunSummaryTest {

    @Test
    public void testRunSummaryFileCreated() {
        GameCharacter player = new GameCharacter("Tarnished", new Barbarian(), 100, 9, 5, 4);
        player.pickUp(new Item("Golden Rune", 1));

        RunSummary.write(player, "Godrick the Grafted", 3, null);

        File file = new File("run_summary.txt");
        assertTrue(file.exists());
        file.delete(); // cleanup
    }
}
