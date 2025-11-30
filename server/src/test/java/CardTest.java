import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CardTest {

    @Test
    void constructorStoresRankAndSuit() {
        Card c = new Card(14, 'H');
        assertEquals(14, c.getRank(), "Ace");
        assertEquals('H', c.getSuit(), "Hearts");
    }

    @Test
    void constructorRejectsInvalidRank() {
        assertThrows(IllegalArgumentException.class,
                () -> new Card(1, 'C'),"Invalid rank");
        assertThrows(IllegalArgumentException.class,
                () -> new Card(15, 'C'), "Invalid rank");
    }

    @Test
    void constructorRejectsInvalidSuit() {
        assertThrows(IllegalArgumentException.class,
                () -> new Card(10, 'X'), "Invalid suit");
    }

    @Test // Tests card format
    void getShortCodeUsesCorrectRankEncoding() {
        assertEquals("2C", new Card(2, 'C').getShortCode());
        assertEquals("9D", new Card(9, 'D').getShortCode());
        assertEquals("TH", new Card(10, 'H').getShortCode());
        assertEquals("JS", new Card(11, 'S').getShortCode());
        assertEquals("QD", new Card(12, 'D').getShortCode());
        assertEquals("KH", new Card(13, 'H').getShortCode());
        assertEquals("AC", new Card(14, 'C').getShortCode());
    }

}