import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class ThreeCardLogicTest {


    private Card card(String code) {
        if (code == null || code.length() != 2) {
            throw new IllegalArgumentException("Bad code: " + code);
        }
        char r = code.charAt(0);
        char s = code.charAt(1);

        int rank;
        switch (r) {
            case '2': case '3': case '4': case '5':
            case '6': case '7': case '8': case '9':
                rank = r - '0';
                break;
            case 'T': rank = 10; break;
            case 'J': rank = 11; break;
            case 'Q': rank = 12; break;
            case 'K': rank = 13; break;
            case 'A': rank = 14; break;
            default:
                throw new IllegalArgumentException("Bad rank: " + r);
        }
        return new Card(rank, s);
    }

    private ArrayList<Card> hand(String... codes) {
        ArrayList<Card> h = new ArrayList<>();
        for (String c : codes) {
            h.add(card(c));
        }
        return h;
    }


    @Test // Tests straight flush
    void evalHandDetectsStraightFlush() {
        var h = hand("4H", "5H", "6H");
        assertEquals(ThreeCardLogic.STRAIGHT_FLUSH,
                ThreeCardLogic.evalHand(h), "Is a straight flush");
    }

    @Test // Tests three of a kind
    void evalHandDetectsThreeOfAKind() {
        var h = hand("9C", "9D", "9S");
        assertEquals(ThreeCardLogic.THREE_OF_A_KIND,
                ThreeCardLogic.evalHand(h), "Is three of a kind");
    }

    @Test // Tests an ace low straight edge case
    void evalHandDetectsStraightAndAceLowStraight() {
        var normal = hand("4C", "5D", "6H");
        assertEquals(ThreeCardLogic.STRAIGHT,
                ThreeCardLogic.evalHand(normal));
        var aceLow = hand("2C", "3D", "AH");
        assertEquals(ThreeCardLogic.STRAIGHT,
                ThreeCardLogic.evalHand(aceLow), "Should also count as a straight");
    }

    @Test // Tests  flush
    void evalHandDetectsFlush() {
        var h = hand("2H", "9H", "KH");
        assertEquals(ThreeCardLogic.FLUSH,
                ThreeCardLogic.evalHand(h), "Is a flush");
    }

    @Test // Tests pair
    void evalHandDetectsPair() {
        var h = hand("QH", "QS", "5D");
        assertEquals(ThreeCardLogic.PAIR,
                ThreeCardLogic.evalHand(h), "Is a pair");
    }

    @Test // Tests high card
    void evalHandDetectsHighCard() {
        var h = hand("2C", "7D", "JH");
        assertEquals(ThreeCardLogic.HIGH_CARD,
                ThreeCardLogic.evalHand(h), "Is a high card");
    }

    @Test // Make sure the hand is leagal and correct
    void evalHandRejectsNullOrWrongSize() {
        assertThrows(IllegalArgumentException.class,
                () -> ThreeCardLogic.evalHand(null), "Should reject");

        var h = new ArrayList<Card>();
        h.add(card("2C"));
        assertThrows(IllegalArgumentException.class,
                () -> ThreeCardLogic.evalHand(h), "Should reject");
    }


    @Test // Test PP winnings
    void evalPPWinningsReturnsZeroForBadBetOrNoHand() {
        var h = hand("2C", "7D", "JH");
        assertEquals(0, ThreeCardLogic.evalPPWinnings(h, 0), "If the PP bet is 0, the reward is 0");
        assertEquals(0, ThreeCardLogic.evalPPWinnings(h, -5), "If the PP bet is -5, should return 0");
        assertEquals(0, ThreeCardLogic.evalPPWinnings(h, 10), "If the PP bet is 10, and the hand is a high card. The reward is 0");
    }

    @Test // Test PP winning calculations
    void evalPPWinningsUsesCorrectMultipliers() {
        int bet = 5;

        assertEquals(40 * bet,
                ThreeCardLogic.evalPPWinnings(hand("4H", "5H", "6H"), bet), "For Straight Flush");
        assertEquals(30 * bet,
                ThreeCardLogic.evalPPWinnings(hand("9C", "9D", "9H"), bet), "For Three Of A Kind");
        assertEquals(6 * bet,
                ThreeCardLogic.evalPPWinnings(hand("4C", "5D", "6H"), bet), "For Straight");
        assertEquals(3 * bet,
                ThreeCardLogic.evalPPWinnings(hand("2H", "9H", "KH"), bet), "For Flush");
        assertEquals(1 * bet,
                ThreeCardLogic.evalPPWinnings(hand("QH", "QS", "5D"), bet), "For Pair");
    }


    @Test // Test Hand Ranking Hierarchy
    void compareHandsPlayerWinsWithHigherCategory() {
        var dealer = hand("2H", "9H", "KH");  // is a flush
        var player = hand("4C", "5D", "6S");  // is a straight
        assertTrue(ThreeCardLogic.compareHands(dealer, player) > 0,"Player should win");
    }

    @Test // Test hand ranking hierarchy
    void compareHandsDealerWinsWithHigherCategory() {
        var dealer = hand("4H", "5H", "6H");  // is a straight flush
        var player = hand("4C", "5D", "6S");  // is a straight
        assertTrue(ThreeCardLogic.compareHands(dealer, player) < 0, "Dealer should win");
    }

    @Test // Test pair hierarchy
    void compareHandsPairVsPairHigherPairWins() {
        var dealer = hand("JH", "JS", "5D");
        var player = hand("QH", "QC", "3S"); // higher pair
        assertTrue(ThreeCardLogic.compareHands(dealer, player) > 0,"Player should win");
    }

    @Test
    void compareHandsSamePairKickerBreaksTie() {
        var dealer = hand("QH", "QC", "5D");
        var player = hand("QS", "QD", "9C"); // 9 > 5
        assertTrue(ThreeCardLogic.compareHands(dealer, player) > 0, "Player should win");
    }

    @Test // Test perfect tie
    void compareHandsHighCardTie() {
        var dealer = hand("2C", "7D", "JH");
        var player = hand("JH", "7D", "2C");
        assertEquals(0, ThreeCardLogic.compareHands(dealer, player), "Tie, no one wins");
    }


    @Test
    void dealerQualifiesOnAtLeastPair() {
        var pair = hand("2C", "2D", "7H");
        assertTrue(ThreeCardLogic.dealerQualifies(pair),"Dealer has a pair, hand qualifies");
    }

    @Test
    void dealerQualifiesOnQueenHighButNotJackHigh() {
        var qHigh = hand("QD", "7C", "3H");
        var jHigh = hand("JD", "7C", "3H");

        assertTrue(ThreeCardLogic.dealerQualifies(qHigh),"Qualifies on this");
        assertFalse(ThreeCardLogic.dealerQualifies(jHigh), "Doesn't qualify on this");
    }


    @Test // Test name and value of cards
    void describeHandShowsCategoryAndSortedCards() {
        var h = hand("2C", "KH", "AD");
        String desc = ThreeCardLogic.describeHand(h);

        assertEquals("High Card (AD KH 2C)", desc);
    }

    @Test // Test if hand will get the correct category
    void describeHandUsesCorrectCategoryName() {
        var flush = hand("2H", "9H", "KH");
        var desc = ThreeCardLogic.describeHand(flush);
        assertTrue(desc.startsWith("Flush"));
    }
}
