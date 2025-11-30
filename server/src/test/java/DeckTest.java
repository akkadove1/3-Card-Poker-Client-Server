import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class DeckTest {

    @Test // Checks that there are no duplicates
    void newDeckHas52UniqueCards() {
        Deck deck = new Deck(new Random(1234));

        HashSet<String> seen = new HashSet<>();
        int count = 0;
        while (deck.hasNext()) {
            Card c = deck.draw();
            seen.add(c.getShortCode());
            count++;
        }

        assertEquals(52, count);
        assertEquals(52, seen.size());
    }

    @Test // Tests that all possible ranks and suits exist
    void deckContainsAllRanksAndSuits() {
        Deck deck = new Deck(new Random(0));

        boolean[][] present = new boolean[15]['S' + 1];

        while (deck.hasNext()) {
            Card c = deck.draw();
            present[c.getRank()][c.getSuit()] = true;
        }

        for (char suit : new char[]{'C','D','H','S'}) {
            for (int rank = 2; rank <= 14; rank++) {
                assertTrue(present[rank][suit],
                        "Missing " + rank + suit);
            }
        }
    }

    @Test // Checks if you draw some cards, then shuffle again. the deck should reset
    void shuffleResetsIndexAndLetsYouDrawAgain() {
        Deck deck = new Deck(new Random(1));

        for (int i = 0; i < 10; i++) {
            deck.draw();
        }
        assertTrue(deck.hasNext());

        deck.shuffle(new Random(1));
        int count = 0;
        while (deck.hasNext()) {
            deck.draw();
            count++;
        }
        assertEquals(52, count);
    }

}