package tests;


import util.LinkedAction;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LinkedActionTest {

    @Test
    public void testChainSizeAndPrint() {
        LinkedAction a = new LinkedAction("attack");
        a.next = new LinkedAction("crit");
        a.next.next = new LinkedAction("bleed");

        assertEquals(3, a.size());
        assertEquals("attack -> crit -> bleed", a.print());
    }
}
