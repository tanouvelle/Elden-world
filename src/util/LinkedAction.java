package util;

/*
 * LinkedAction.java represents a single "step" in the chain of combat actions
 * Each LinkedAction points to the next one, which forms a linked list
 * 
 * Used to keep track of what happens in each turn in battle (e.g. attack -> miss -> heal)
 */
public class LinkedAction {
    public final String description;
    public LinkedAction next;

    public LinkedAction(String description, LinkedAction next) {
        this.description = description;
        this.next = next;
    }

    public LinkedAction(String description) {
        this(description, null);
    }

    public int size() {
        int count = 0;
        LinkedAction current = this;
        while (current != null) {
            count++;
            current = current.next;
        }
        return count;
    }

    public String print() { 
        return description + (next == null ? "" : " -> " + next.print()); 
    }
}
