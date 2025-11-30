import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Deck {

    private final List<Card> cards = new ArrayList<>();
    private int index = 0;

    public Deck() {
        this(new Random());
    }

    public Deck(Random rng) {
        for (char suit : new char[]{ 'C', 'D', 'H', 'S' }) {
            for (int rank = 2; rank <= 14; rank++) {
                cards.add(new Card(rank, suit));
            }
        }
        shuffle(rng);
    }

    public void shuffle(Random rng) {
        index = 0;
        Collections.shuffle(cards, rng);
    }

    public void shuffle() {
        shuffle(new Random());
    }

    public boolean hasNext() {
        return index < cards.size();
    }

    public Card draw() {
        if (!hasNext()) {
            throw new IllegalStateException("Deck is empty");
        }
        return cards.get(index++);
    }
}
