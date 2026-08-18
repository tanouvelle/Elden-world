package tests;



import equipment.Inventory;
import equipment.Item;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class InventoryTest {

    @Test
    public void testAddItemIncreasesSize() {
        Inventory inv = new Inventory();
        inv.addItem(new Item("Golden Rune", 1));
        assertEquals(1, inv.getItems().size());
    }

    @Test
    public void testTotalPower() {
        Inventory inv = new Inventory();
        inv.addItem(new Item("Rune", 1));
        inv.addItem(new Item("Blade", 3));
        assertEquals(4, inv.totalPower());
    }
}
