import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PokerInfoTest {

    @Test  // Default values and actions
    void defaultConstructorSetsExpectedDefaults() {
        PokerInfo info = new PokerInfo();

        assertEquals(0, info.ante);
        assertEquals(0, info.pairPlus);
        assertEquals(200, info.cash);
        assertEquals(0, info.play);
        assertEquals(0, info.winningsThisRound);

        assertTrue(info.hang);
        assertFalse(info.playOver);
        assertFalse(info.playerWon);
        assertTrue(info.newRound);
        assertEquals(0, info.buttonPressed);

        assertEquals("", info.card1);
        assertEquals("", info.card2);
        assertEquals("", info.card3);
        assertEquals("", info.dCard1);
        assertEquals("", info.dCard2);
        assertEquals("", info.dCard3);

        assertEquals(0, info.winner);
        assertEquals("", info.pHandVal);
        assertEquals("", info.dHandVal);
    }

    @Test // Checks if all parameters work as expected
    void secondConstructorSetsBetsAndCash() {
        PokerInfo info = new PokerInfo(5, 10, 300);

        assertEquals(5, info.ante);
        assertEquals(10, info.pairPlus);
        assertEquals(300, info.cash);
        assertEquals(0, info.play);
        assertTrue(info.hang);
        assertTrue(info.newRound);
    }
}