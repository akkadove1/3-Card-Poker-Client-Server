import javafx.scene.image.Image;

import java.util.HashMap;
import java.util.Map;

public class CardImageFactory {

    private static final String CARD_PATH = "/images/cards/";
    private static final Map<String, Image> cache = new HashMap<>();

    /*
     * Load a card image by its file name, e.g. "2_of_clubs.png".
     * Uses a cache so each card image is only loaded once.
     */
    public static Image getCardImage(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return null;
        }

        // return the value for the key,
        // if there is no value then execute the code,
        // and name is the function that creates the missing value for the key.
        return cache.computeIfAbsent(fileName, name -> {
            String fullPath = CARD_PATH + name;
            var stream = CardImageFactory.class.getResourceAsStream(fullPath);
            if (stream == null) {
                System.err.println("Could not find card image: " + fullPath);
                return null;
            }
            return new Image(stream);
        });
    }

    /*
     * Back-of-card image.
     */
    public static Image getBackImage() {
        return getCardImage("back.png");
    }



    /*
     * Given a server code like "AS", "2C", "TD",
     * returns the corresponding card image (e.g. "ace_of_spades.png").
     */
    public static Image getCardImageFromCode(String code) {
        String fileName = mapCodeToFileName(code);
        return getCardImage(fileName);
    }

    /*
     * Map codes like "AS" (Ace of Spades), "TD" (Ten of Diamonds)
     * to your filename convention, e.g. "ace_of_spades.png".
     */
    private static String mapCodeToFileName(String code) {
        // code like "AS", "2C", "TD"
        if (code == null || code.length() < 2) {
            return "back.png";
        }

        char r = code.charAt(0);
        char s = code.charAt(1);

        String rankPart;
        switch (r) {
            case '2': case '3': case '4':
            case '5': case '6': case '7':
            case '8': case '9':
                rankPart = String.valueOf(r);
                break;
            case 'T':
                rankPart = "10";
                break;
            case 'J':
                rankPart = "jack";
                break;
            case 'Q':
                rankPart = "queen";
                break;
            case 'K':
                rankPart = "king";
                break;
            case 'A':
                rankPart = "ace";
                break;
            default:
                // Invalid rank → fall back to back
                return "back.png";
        }

        String suitPart;
        switch (s) {
            case 'C': suitPart = "clubs";    break;
            case 'D': suitPart = "diamonds"; break;
            case 'H': suitPart = "hearts";   break;
            case 'S': suitPart = "spades";   break;
            default:
                // Invalid suit → fall back to back
                return "back.png";
        }

        // Adjust this to match your exact filenames:
        // "ace_of_spades.png", "10_of_hearts.png", etc.
        return rankPart + "_of_" + suitPart + ".png";
    }
}
