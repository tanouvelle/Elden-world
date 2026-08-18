package equipment;

import java.util.ArrayList;
import java.util.List;

public class Inventory {
    private final ArrayList<Item> items = new ArrayList<>();
    public void addItem(Item item) {
        items.add(item);
    }

    public boolean removeByName(String name) {
        for (Item item : items) {
            if (item.getName().equalsIgnoreCase(name)) {
                items.remove(item);
                return true;
            }
        }
        return false;
    }

    public List<Item> getItems() {
        return items;
    }

    public int totalPower() {
        int total = 0;
        for (Item item : items) {
            total += item.getPower();
        }
        return total;
    }
}
