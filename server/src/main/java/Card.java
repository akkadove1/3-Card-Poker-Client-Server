import java.io.Serializable;

public class Card implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int rank;   // 2-14 (Ace=14)
    private final char suit;  // 'C','D','H','S'

    public Card(int rank, char suit) {
        if (rank < 2 || rank > 14) {
            throw new IllegalArgumentException("Invalid rank: " + rank);
        }
        if ("CDHS".indexOf(suit) < 0) {
            throw new IllegalArgumentException("Invalid suit: " + suit);
        }
        this.rank = rank;
        this.suit = suit;
    }

    public int getRank() {
        return rank;
    }

    public char getSuit() {
        return suit;
    }

    /* Returns codes like "AS", "TD", "2C" that is useful for the CardImageFactory */
    public String getShortCode() {
        char r;
        switch (rank) {
            case 10: r = 'T'; break;
            case 11: r = 'J'; break;
            case 12: r = 'Q'; break;
            case 13: r = 'K'; break;
            case 14: r = 'A'; break;
            default:
                r = Character.forDigit(rank, 10);
        }
        return new String(new char[]{ r, suit });
    }

    @Override
    public String toString() {
        return getShortCode();
    }
}

