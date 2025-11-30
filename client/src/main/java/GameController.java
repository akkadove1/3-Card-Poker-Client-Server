import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

public class GameController {

    // NewLook theme toggle
    private boolean newLookEnabled = false;
    private String defaultRootStyle = "";
    private String originalRootStyle = "";


    @FXML
    private StackPane rootStack;


    private boolean dealingInProgress = false;


    @FXML
    private Label cashLabel;

    // Game info list
    @FXML
    private ListView<String> gameInfoList;

    @FXML
    private ImageView deckImage;

    @FXML
    private BorderPane rootPane;

    // Dealer card labels
    @FXML
    private ImageView dealerCard1;

    @FXML
    private ImageView dealerCard2;

    @FXML
    private ImageView dealerCard3;

    // Player card labels
    @FXML
    private ImageView playerCard1;

    @FXML
    private ImageView playerCard2;

    @FXML
    private ImageView playerCard3;

    // Wager inputs
    @FXML
    private TextField anteField;

    @FXML
    private TextField pairPlusField;

    @FXML
    private Label playWagerLabel;

    @FXML
    private Label totalWinningsLabel;

    @FXML
    private Button dealButton;

    @FXML
    private Button playButton;

    @FXML
    private Button foldButton;

    // confirm bet button
    @FXML
    private Button confirmBetButton;

    @FXML
    private void updateCashLabel() {
        if (cashLabel != null) {
            cashLabel.setText("$" + cash);
        }
    }


    // networking + state
    private ClientConnection connection;
    private int cash = 0;              // cash value from server
    private int currentAnte = 0;       // last ante used when we hit Deal
    private int currentPairPlus = 0;   // last pair-plus used
    private boolean betConfirmed = false; // only true after Confirm Bet succeeds

    // For reusing the same button as Confirm Bet and later Show Results
    private enum ConfirmButtonMode {
        CONFIRM_BET,
        SHOW_RESULTS
    }

    private ConfirmButtonMode confirmMode = ConfirmButtonMode.CONFIRM_BET;

    // Store last result until the user clicks Show Results
    private String pendingResultMessage = null;
    private int pendingResultDelta = 0;


    @FXML
    public void initialize() {
        // slap into the existing connection
        connection = ClientContext.getConnection();
        if (connection != null) {
            connection.setGameController(this);

            // Restore last known cash N winnings from previous games
            cash = ClientContext.getCash();
            updateCashLabel();

            int savedTotal = ClientContext.getTotalWinnings();
            if (totalWinningsLabel != null) {
                totalWinningsLabel.setText("$" + savedTotal);
            }

            addLog("Connected to server. Waiting for initial cash...");
        } else {
            addLog("No server connection (ClientContext is null).");
        }

        if (rootPane != null) {
            defaultRootStyle = rootPane.getStyle();
            originalRootStyle = rootPane.getStyle();
            // If New Look was enabled before re-apply it now
            ClientTheme.applyTheme(rootPane);
            newLookEnabled = ClientTheme.isNewLookEnabled();
        }



        // Basic UI setup
        if (playWagerLabel != null) {
            playWagerLabel.setText("$0");
        }

        Image back = CardImageFactory.getBackImage();

        if (dealerCard1 != null) dealerCard1.setImage(null);
        if (dealerCard2 != null) dealerCard2.setImage(null);
        if (dealerCard3 != null) dealerCard3.setImage(null);

        if (playerCard1 != null) playerCard1.setImage(null);
        if (playerCard2 != null) playerCard2.setImage(null);
        if (playerCard3 != null) playerCard3.setImage(null);

        if (deckImage != null) {
            deckImage.setImage(back);
        }

        confirmMode = ConfirmButtonMode.CONFIRM_BET;
        if (confirmBetButton != null) {
            confirmBetButton.setText("Confirm Bet");
            confirmBetButton.setDisable(connection == null);
        }

        // Disable action buttons. Confirm Bet is allowed whenever we have a connection.
        if (dealButton != null) dealButton.setDisable(true);
        if (playButton != null) playButton.setDisable(true);
        if (foldButton != null) foldButton.setDisable(true);
        if (confirmBetButton != null) confirmBetButton.setDisable(connection == null);

        addLog("Welcome to 3 Card Poker!");

        newLookEnabled = ClientTheme.isNewLookEnabled();
        ClientTheme.applyTheme(rootStack);
    }


    // Called by ClientConnection when a PokerInfo arrives
    public void handleServerInfo(PokerInfo info) {
        if (info == null) return;

        // Always track cash from server
        cash = info.cash;
        ClientContext.setCash(cash);
        updateCashLabel();

        // Initial message: buttonPressed == 0 (server giving starting/fresh cash)
        if (info.buttonPressed == 0) {
            addLog("Initial cash from server: $" + cash);
            betConfirmed = false;
            confirmMode = ConfirmButtonMode.CONFIRM_BET;
            if (confirmBetButton != null) {
                confirmBetButton.setText("Confirm Bet");
                confirmBetButton.setDisable(false);
            }
            if (dealButton != null) dealButton.setDisable(true);
            if (playButton != null) playButton.setDisable(true);
            if (foldButton != null) foldButton.setDisable(true);
            return;
        }

        // Server response to "Deal" (buttonPressed == 1)
        if (info.buttonPressed == 1) {
            addLog("Cards dealt! Your hand: " + info.pHandVal);
            if (info.dHandVal != null && !info.dHandVal.isEmpty()) {
                addLog("Dealer hand (hidden for now): " + info.dHandVal);
            }

            // animate deal with server cards
            startDealAnimation(info);

            // Play/Fold are enabled after animation finishes in startDealAnimation()
            return;
        }

        // Server response to Play
        if (info.buttonPressed == 2) {
            // Compute the message like before
            String message;
            if (info.winner == 0) {
                message = "Dealer does not qualify. Push.";
            } else if (info.winner == 1) {
                message = "You win!";
            } else {
                message = "Dealer wins.";
            }

            if (info.dHandVal != null && !info.dHandVal.isEmpty()) {
                addLog("Dealer has: " + info.dHandVal);
            }

            int delta = info.winningsThisRound;

            addLog(message + " (Δ $" + delta + ")");
            addLog("Total cash (from server): $" + cash);

            // Store this until the user clicks "Show Results"
            pendingResultMessage = message;
            pendingResultDelta = delta;

            // Animate revealing dealer cards one by one.
            revealDealerCardsAnimated(info);

            // When the animation is done, the animation code should flip the button
            // into SHOW_RESULTS mode and change its text, eg "Show Results".

            // IMPORTANT: no showResult here – user must click Confirm in SHOW_RESULTS mode
            return;
        }

        // Server response to "Fold"
        if (info.buttonPressed == 3) {

            revealDealerCards(info);

            String message = "You folded. Lost $" + (info.ante + info.pairPlus);

            if (info.dHandVal != null && !info.dHandVal.isEmpty()) {
                addLog("Dealer has: " + info.dHandVal);
            }

            int delta = info.winningsThisRound;  // can be positive or negative

            addLog(message + " (Δ $" + delta + ")");
            addLog("Total cash (from server): $" + cash);

            // Immediately show result for fold
            showResult(message, delta);

            // Reset for new bets, like you had before
            betConfirmed = false;
            currentAnte = 0;
            currentPairPlus = 0;
            if (playWagerLabel != null) playWagerLabel.setText("$0");

            if (dealButton != null) dealButton.setDisable(true);
            if (playButton != null) playButton.setDisable(true);
            if (foldButton != null) foldButton.setDisable(true);
            if (confirmBetButton != null) confirmBetButton.setDisable(false);

            return;
        }

        // Unknown state
        addLog("Received PokerInfo with unexpected buttonPressed=" + info.buttonPressed);
    }



    private void revealDealerCardsAnimated(PokerInfo info) {
        // Fallback if we don't have nodes for some reason
        if (dealerCard1 == null || dealerCard2 == null || dealerCard3 == null) {
            revealDealerCards(info);
            // Switch button to "Show Results" immediately
            confirmMode = ConfirmButtonMode.SHOW_RESULTS;
            if (confirmBetButton != null) {
                confirmBetButton.setText("Show Results");
                confirmBetButton.setDisable(false);
            }
            return;
        }

        // Convert codes from server to images
        Image img1 = toImageFromServer(info.dCard1);
        Image img2 = toImageFromServer(info.dCard2);
        Image img3 = toImageFromServer(info.dCard3);

        // Set images but start invisible
        dealerCard1.setImage(img1);
        dealerCard2.setImage(img2);
        dealerCard3.setImage(img3);

        dealerCard1.setOpacity(0.0);
        dealerCard2.setOpacity(0.0);
        dealerCard3.setOpacity(0.0);

        // Simple fade-in one by one
        javafx.animation.FadeTransition f1 = new javafx.animation.FadeTransition(Duration.millis(250), dealerCard1);
        f1.setFromValue(0.0);
        f1.setToValue(1.0);

        javafx.animation.FadeTransition f2 =
                new javafx.animation.FadeTransition(Duration.millis(250), dealerCard2);
        f2.setFromValue(0.0);
        f2.setToValue(1.0);

        javafx.animation.FadeTransition f3 =
                new javafx.animation.FadeTransition(Duration.millis(250), dealerCard3);
        f3.setFromValue(0.0);
        f3.setToValue(1.0);

        SequentialTransition seq = new SequentialTransition(f1, f2, f3);

        // Disable buttons while animation runs
        if (playButton != null) playButton.setDisable(true);
        if (foldButton != null) foldButton.setDisable(true);
        if (confirmBetButton != null) confirmBetButton.setDisable(true);

        seq.setOnFinished(e -> {
            // When animation done, let user click "Show Results"
            confirmMode = ConfirmButtonMode.SHOW_RESULTS;
            if (confirmBetButton != null) {
                confirmBetButton.setText("Show Results");
                confirmBetButton.setDisable(false);
            }
        });

        seq.play();
    }



    // Menu
    @FXML
    private void onFreshStart() {
        // Inform the server we want a fresh start
        if (connection != null) {
            PokerInfo info = new PokerInfo();
            info.buttonPressed = 4;
            connection.send(info);
        }

        // Reset local UI
        if (totalWinningsLabel != null) totalWinningsLabel.setText("$0");
        if (anteField != null) anteField.clear();
        if (pairPlusField != null) pairPlusField.clear();
        if (playWagerLabel != null) playWagerLabel.setText("$0");

        clearAllCards();

        if (gameInfoList != null) {
            gameInfoList.getItems().clear();
            gameInfoList.getItems().add("Fresh start: winnings reset to $0 (waiting for server).");
        }

        cash = 0;
        currentAnte = 0;
        currentPairPlus = 0;
        dealingInProgress = false;
        betConfirmed = false;

        ClientContext.setTotalWinnings(0);
        ClientContext.setCash(0);
        updateCashLabel();

        if (dealButton != null) dealButton.setDisable(true);
        if (playButton != null) playButton.setDisable(true);
        if (foldButton != null) foldButton.setDisable(true);
        if (confirmBetButton != null) confirmBetButton.setDisable(true);
    }

    @FXML
    private void onNewLook() {
        if (rootStack == null) {
            addLog("NewLook: rootStack is null (cannot change theme).");
            return;
        }

        // Flip the flag
        newLookEnabled = !newLookEnabled;
        ClientTheme.setNewLookEnabled(newLookEnabled);
        ClientTheme.applyTheme(rootStack);


        var styles = rootStack.getStyleClass();

        if (newLookEnabled) {
            addLog("NewLook: green table theme enabled.");
        } else {
            addLog("NewLook: reverted to default poker table theme.");
        }
    }





    @FXML
    private void onExit() {
        System.exit(0);
    }

    // Confirm Bet
    @FXML
    private void onConfirmBet() {
        // If we are in "Show Results" mode, just go to result screen
        if (confirmMode == ConfirmButtonMode.SHOW_RESULTS) {
            if (pendingResultMessage != null) {
                showResult(pendingResultMessage, pendingResultDelta);
            } else {
                addLog("No result available yet.");
            }
            return;
        }

        // Normal CONFIRM_BET mode
        int ante = parseWagerField(anteField);
        int pairPlus = parseWagerField(pairPlusField);

        if (ante < 5 || ante > 25) {
            addLog("Ante must be between $5 and $25.");
            betConfirmed = false;
            if (dealButton != null) dealButton.setDisable(true);
            return;
        }

        if (pairPlus != 0 && (pairPlus < 5 || pairPlus > 25)) {
            addLog("Pair Plus must be between $5 and $25 or 0.");
            betConfirmed = false;
            if (dealButton != null) dealButton.setDisable(true);
            return;
        }

        int totalBet = ante + pairPlus;
        if (cash < totalBet) {
            addLog("Not enough cash for total bet $" + totalBet + ". You have $" + cash);
            betConfirmed = false;
            if (dealButton != null) dealButton.setDisable(true);
            return;
        }

        currentAnte = ante;
        currentPairPlus = pairPlus;
        betConfirmed = true;

        addLog("Bet confirmed: Ante $" + ante + ", Pair Plus $" + pairPlus);

        // After confirming, Deal becomes available Play/Fold are still disabled.
        if (dealButton != null) dealButton.setDisable(false);
        if (playButton != null) playButton.setDisable(true);
        if (foldButton != null) foldButton.setDisable(true);
    }



    //  Button Actions
    private int parseWagerField(TextField field) {
        if (field == null) return 0;
        String text = field.getText();
        if (text == null) return 0;

        text = text.trim();
        if (text.isEmpty()) return 0;

        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @FXML
    private void onDeal() {
        if (connection == null) {
            addLog("Not connected to server, cannot deal.");
            return;
        }

        if (!betConfirmed) {
            addLog("Please confirm your bet first.");
            return;
        }

        if (dealingInProgress) {
            return; // ignore extra clicks
        }

        int ante = currentAnte;
        int pairPlus = currentPairPlus;

        if (cash <= 0) {
            addLog("You are out of money. Cannot deal.");
            return;
        }

        int totalBet = ante + pairPlus;
        if (cash < totalBet) {
            addLog("Not enough cash for total bet $" + totalBet + ". You have $" + cash);
            return;
        }

        // reset play wager label
        if (playWagerLabel != null) {
            playWagerLabel.setText("$0");
        }

        // Send DEAL to server
        PokerInfo info = new PokerInfo();
        info.ante = ante;
        info.pairPlus = pairPlus;
        info.cash = cash;
        info.buttonPressed = 1;  // 1 = deal
        connection.send(info);

        addLog("Sent DEAL to server: ante $" + ante + ", pair plus $" + pairPlus);

        dealingInProgress = true;
        betConfirmed = false; // lock the bet for this hand

        // Clear any existing cards while we wait
        clearAllCards();

        // Disable buttons while cards are being dealt
        if (dealButton != null) dealButton.setDisable(true);
        if (playButton != null) playButton.setDisable(true);
        if (foldButton != null) foldButton.setDisable(true);
        if (confirmBetButton != null) confirmBetButton.setDisable(true);
    }

    @FXML
    private void onPlay() {
        if (connection == null) {
            addLog("Not connected to server, cannot play.");
            return;
        }

        if (currentAnte <= 0) {
            addLog("You must Deal (and get cards) before playing.");
            return;
        }

        // Show play wager visually (play is equal to ante)
        if (playWagerLabel != null) {
            playWagerLabel.setText("$" + currentAnte);
        }

        // Subtract play wager locally
        cash -= currentAnte;
        ClientContext.setCash(cash);
        updateCashLabel();

        PokerInfo info = new PokerInfo();
        info.ante = currentAnte;
        info.pairPlus = currentPairPlus;
        info.cash = cash;
        info.buttonPressed = 2;  // 2 = play
        connection.send(info);

        addLog("Sent PLAY to server. Play wager $" + currentAnte + ".");

        if (playButton != null) playButton.setDisable(true);
        if (foldButton != null) foldButton.setDisable(true);
    }


    @FXML
    private void onFold() {
        if (connection == null) {
            addLog("Not connected to server, cannot fold.");
            return;
        }

        if (currentAnte <= 0) {
            addLog("You must Deal before folding.");
            return;
        }

        PokerInfo info = new PokerInfo();
        info.ante = currentAnte;
        info.pairPlus = currentPairPlus;
        info.cash = cash;
        info.buttonPressed = 3;  // 3 = fold
        connection.send(info);

        addLog("Sent FOLD to server.");

        if (playButton != null) playButton.setDisable(true);
        if (foldButton != null) foldButton.setDisable(true);
    }


    //  Result handling
    private void showResult(String message, int deltaForThisHand) {
        String currentText = totalWinningsLabel.getText().replace("$", "").trim();
        int currentTotal = 0;
        if (!currentText.isEmpty()) {
            try {
                currentTotal = Integer.parseInt(currentText);
            } catch (NumberFormatException e) {
                currentTotal = 0;
            }
        }

        int newTotal = currentTotal + deltaForThisHand;
        totalWinningsLabel.setText("$" + newTotal);

        // remember across scenes
        ClientContext.setTotalWinnings(newTotal);

        ResultController.setResultData(message, deltaForThisHand);

        Scene resultScene = SceneFactory.loadResultScene();
        JavaFXTemplate.switchScene(resultScene);
    }


    // Animations & card image helpers
    private void startDealAnimation(PokerInfo info) {
        // If we don't have deck/root, just set images directly
        if (deckImage == null || rootPane == null) {
            applyDealtCards(info);
            dealingInProgress = false;
            if (playButton != null) playButton.setDisable(false);
            if (foldButton != null) foldButton.setDisable(false);
            return;
        }

        Image back = CardImageFactory.getBackImage();
        Image p1 = toImageFromServer(info.card1);
        Image p2 = toImageFromServer(info.card2);
        Image p3 = toImageFromServer(info.card3);

        ImageView[] targetSlots = {
                playerCard1, dealerCard1,
                playerCard2, dealerCard2,
                playerCard3, dealerCard3
        };

        Image[] finalImages = {
                p1, back,
                p2, back,
                p3, back
        };

        boolean[] showFace = {
                true, false,
                true, false,
                true, false
        };

        SequentialTransition dealSequence = new SequentialTransition();

        for (int i = 0; i < targetSlots.length; i++) {
            ImageView slot = targetSlots[i];
            if (slot != null) {
                TranslateTransition tt = createSingleDealAnimation(
                        deckImage,
                        slot,
                        finalImages[i],
                        showFace[i]
                );
                dealSequence.getChildren().add(tt);
            }
        }

        dealSequence.setOnFinished(e -> {
            dealingInProgress = false;
            if (playButton != null) playButton.setDisable(false);
            if (foldButton != null) foldButton.setDisable(false);
        });

        // While dealing we block play/fold
        if (playButton != null) playButton.setDisable(true);
        if (foldButton != null) foldButton.setDisable(true);

        dealSequence.play();
    }

    private void applyDealtCards(PokerInfo info) {
        setCardFromServer(playerCard1, info.card1);
        setCardFromServer(playerCard2, info.card2);
        setCardFromServer(playerCard3, info.card3);

        setCardBack(dealerCard1);
        setCardBack(dealerCard2);
        setCardBack(dealerCard3);
    }

    private void revealDealerCards(PokerInfo info) {
        setCardFromServer(dealerCard1, info.dCard1);
        setCardFromServer(dealerCard2, info.dCard2);
        setCardFromServer(dealerCard3, info.dCard3);
    }

    private void clearAllCards() {
        if (dealerCard1 != null) dealerCard1.setImage(null);
        if (dealerCard2 != null) dealerCard2.setImage(null);
        if (dealerCard3 != null) dealerCard3.setImage(null);
        if (playerCard1 != null) playerCard1.setImage(null);
        if (playerCard2 != null) playerCard2.setImage(null);
        if (playerCard3 != null) playerCard3.setImage(null);
    }

    private void setCardBack(ImageView view) {
        if (view != null) {
            view.setImage(CardImageFactory.getBackImage());
        }
    }

    /*
     * Map whatever string the server sends into an Image.
     *  - code like "AS", "TD"
     *  - filename base like "2_of_clubs"
     */
    private Image toImageFromServer(String serverCode) {
        if (serverCode == null || serverCode.isEmpty()) {
            return null;
        }

        if (looksLikeRankSuitCode(serverCode)) {
            // e.g., "AS", "TD"
            return CardImageFactory.getCardImageFromCode(serverCode);
        } else {
            // assume it's something like "2_of_clubs" or already "2_of_clubs.png"
            String fileName = serverCode.endsWith(".png") ? serverCode : serverCode + ".png";
            return CardImageFactory.getCardImage(fileName);
        }
    }

    private void setCardFromServer(ImageView view, String serverCode) {
        if (view == null) return;
        Image img = toImageFromServer(serverCode);
        view.setImage(img);
    }

    private boolean looksLikeRankSuitCode(String s) {
        if (s.length() != 2) return false;
        char r = s.charAt(0);
        char u = s.charAt(1);

        String ranks = "23456789TJQKA";
        String suits = "CDHS";

        return ranks.indexOf(r) >= 0 && suits.indexOf(u) >= 0;
    }

    private TranslateTransition createSingleDealAnimation(
            ImageView fromDeck,   // start pos
            ImageView targetSlot, // end pos
            Image faceImage,      // final face if showFace is true
            boolean showFace
    ) {
        Image back = CardImageFactory.getBackImage();

        // Create a flying card starting with the back image
        ImageView flyingCard = new ImageView(back);
        flyingCard.setFitWidth(fromDeck.getFitWidth());
        flyingCard.setFitHeight(fromDeck.getFitHeight());
        flyingCard.setPreserveRatio(true);

        // Convert from & to positions into rootPane's coordinate system
        Bounds deckBoundsScene = fromDeck.localToScene(fromDeck.getBoundsInLocal());
        Bounds targetBoundsScene = targetSlot.localToScene(targetSlot.getBoundsInLocal());

        Point2D startInRoot = rootPane.sceneToLocal(deckBoundsScene.getMinX(), deckBoundsScene.getMinY());
        Point2D endInRoot = rootPane.sceneToLocal(targetBoundsScene.getMinX(), targetBoundsScene.getMinY());

        // Place flying card at deck position
        flyingCard.setLayoutX(startInRoot.getX());
        flyingCard.setLayoutY(startInRoot.getY());

        // Add flying card above everything
        rootPane.getChildren().add(flyingCard);

        TranslateTransition move = new TranslateTransition(Duration.millis(300), flyingCard);
        move.setFromX(0);
        move.setFromY(0);
        move.setToX(endInRoot.getX() - startInRoot.getX());
        move.setToY(endInRoot.getY() - startInRoot.getY());

        move.setOnFinished(e -> {
            if (showFace) {
                targetSlot.setImage(faceImage);
            } else {
                targetSlot.setImage(back);
            }
            rootPane.getChildren().remove(flyingCard);
        });

        return move;
    }

    // Small helper
    private void addLog(String message) {
        if (gameInfoList != null && message != null && !message.isEmpty()) {
            gameInfoList.getItems().add(message);
        }
    }
}
