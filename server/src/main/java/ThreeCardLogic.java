import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class ThreeCardLogic {

    public static final int HIGH_CARD       = 0;
    public static final int PAIR           = 1;
    public static final int FLUSH          = 2;
    public static final int STRAIGHT       = 3;
    public static final int THREE_OF_A_KIND= 4;
    public static final int STRAIGHT_FLUSH = 5;

    private static class HandRank {
        int category;
        int high1; // primary tiebreaker
        int high2;
        int high3;
    }

    // Returns hand category
    public static int evalHand(ArrayList<Card> hand) {
        return buildHandRank(hand).category;
    }

    /*
     * Pair Plus winnings returns NET PROFIT
     * Straight Flush 40:1, Three of a Kind 30:1, Straight 6:1, Flush 3:1, Pair 1:1, otherwise 0.
     */
    public static int evalPPWinnings(ArrayList<Card> hand, int bet) {
        if (bet <= 0) return 0;

        int cat = evalHand(hand);
        switch (cat) {
            case STRAIGHT_FLUSH: return bet * 40;
            case THREE_OF_A_KIND: return bet * 30;
            case STRAIGHT:        return bet * 6;
            case FLUSH:           return bet * 3;
            case PAIR:            return bet * 1;
            default:              return 0;
        }
    }

    /*
     * Compare player vs dealer.
     * >0 if player wins, <0 if dealer wins, 0 = tie.
     */
    public static int compareHands(ArrayList<Card> dealer, ArrayList<Card> player) {
        HandRank d = buildHandRank(dealer);
        HandRank p = buildHandRank(player);

        if (p.category != d.category) {
            return Integer.compare(p.category, d.category);
        }
        if (p.high1 != d.high1) {
            return Integer.compare(p.high1, d.high1);
        }
        if (p.high2 != d.high2) {
            return Integer.compare(p.high2, d.high2);
        }
        if (p.high3 != d.high3) {
            return Integer.compare(p.high3, d.high3);
        }
        return 0;
    }

    /* Dealer qualifies if:
     * any hand better than high card, OR
     * a high card hand with highest card >= Queen (12)
     */
    public static boolean dealerQualifies(ArrayList<Card> hand) {
        HandRank r = buildHandRank(hand);
        if (r.category > HIGH_CARD) {
            return true;
        }
        // high card only
        return r.high1 >= 12; // Q high or better
    }

    // String description to show in GameController log.
    public static String describeHand(ArrayList<Card> hand) {
        HandRank r = buildHandRank(hand);

        String cat;
        switch (r.category) {
            case STRAIGHT_FLUSH:  cat = "Straight Flush";     break;
            case THREE_OF_A_KIND: cat = "Three of a Kind";    break;
            case STRAIGHT:        cat = "Straight";           break;
            case FLUSH:           cat = "Flush";              break;
            case PAIR:            cat = "Pair";               break;
            default:              cat = "High Card";          break;
        }

        List<Card> sorted = new ArrayList<>(hand);
        sorted.sort(Comparator.comparingInt(Card::getRank).reversed());

        StringBuilder sb = new StringBuilder(cat);
        sb.append(" (");
        for (int i = 0; i < sorted.size(); i++) {
            sb.append(sorted.get(i).getShortCode());
            if (i < sorted.size() - 1) {
                sb.append(" ");
            }
        }
        sb.append(")");
        return sb.toString();
    }

    // internal helpers

    private static HandRank buildHandRank(ArrayList<Card> hand) {
        if (hand == null || hand.size() != 3) {
            throw new IllegalArgumentException("Hand must have 3 cards");
        }

        int[] ranks = new int[3];
        char[] suits = new char[3];

        for (int i = 0; i < 3; i++) {
            Card c = hand.get(i);
            ranks[i] = c.getRank();
            suits[i] = c.getSuit();
        }

        boolean flush = (suits[0] == suits[1] && suits[1] == suits[2]);

        int[] asc = ranks.clone();
        Arrays.sort(asc);

        boolean triple = (asc[0] == asc[2]); // all equal
        boolean pair   = (!triple && (asc[0] == asc[1] || asc[1] == asc[2]));
        boolean straight = isStraight(asc);

        int[] desc = asc.clone();
        reverse(desc);

        HandRank hr = new HandRank();

        if (flush && straight) {
            hr.category = STRAIGHT_FLUSH;
            hr.high1 = straightHigh(asc);
            hr.high2 = 0;
            hr.high3 = 0;
        } else if (triple) {
            hr.category = THREE_OF_A_KIND;
            hr.high1 = asc[0];
            hr.high2 = 0;
            hr.high3 = 0;
        } else if (straight) {
            hr.category = STRAIGHT;
            hr.high1 = straightHigh(asc);
            hr.high2 = 0;
            hr.high3 = 0;
        } else if (flush) {
            hr.category = FLUSH;
            hr.high1 = desc[0];
            hr.high2 = desc[1];
            hr.high3 = desc[2];
        } else if (pair) {
            hr.category = PAIR;
            int pairRank;
            int kicker;
            if (asc[0] == asc[1]) {
                pairRank = asc[0];
                kicker = asc[2];
            } else {
                pairRank = asc[1];
                kicker = asc[0];
            }
            hr.high1 = pairRank;
            hr.high2 = kicker;
            hr.high3 = 0;
        } else {
            hr.category = HIGH_CARD;
            hr.high1 = desc[0];
            hr.high2 = desc[1];
            hr.high3 = desc[2];
        }

        return hr;
    }

    private static boolean isStraight(int[] asc) {
        // Special A-2-3
        if (asc[0] == 2 && asc[1] == 3 && asc[2] == 14) {
            return true;
        }
        // No duplicates
        if (asc[0] == asc[1] || asc[1] == asc[2]) {
            return false;
        }
        return (asc[2] - asc[0] == 2);
    }

    private static int straightHigh(int[] asc) {
        // A-2-3 counts as 3-high
        if (asc[0] == 2 && asc[1] == 3 && asc[2] == 14) {
            return 3;
        }
        return asc[2];
    }

    private static void reverse(int[] arr) {
        for (int i = 0; i < arr.length / 2; i++) {
            int tmp = arr[i];
            int j = arr.length - 1 - i;
            arr[i] = arr[j];
            arr[j] = tmp;
        }
    }
}
