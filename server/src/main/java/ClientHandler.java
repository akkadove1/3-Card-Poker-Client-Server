import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Random;

public class ClientHandler implements Runnable {

    private static final int STARTING_CASH = 200;

    private final PokerServer server;
    private final Socket socket;
    private final int clientId;

    private ObjectOutputStream out;
    private ObjectInputStream in;

    private volatile boolean running = true;

    private int cash = STARTING_CASH;

    private Deck deck;
    private ArrayList<Card> playerHand;
    private ArrayList<Card> dealerHand;

    private int currentAnte = 0;
    private int currentPairPlus = 0;
    private boolean handInProgress = false;
    private int handNumber = 0;

    public ClientHandler(PokerServer server, Socket socket, int clientId) {
        this.server = server;
        this.socket = socket;
        this.clientId = clientId;
    }

    public int getClientId() {
        return clientId;
    }

    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());

            // Initial info to client
            PokerInfo init = new PokerInfo();
            init.cash = cash;
            init.buttonPressed = 0; // GameController treats this as "initial cash"
            send(init);

            server.log("Client #" + clientId + " initial cash $" + cash);

            while (running) {
                Object obj = in.readObject();
                if (!(obj instanceof PokerInfo)) {
                    continue;
                }
                PokerInfo req = (PokerInfo) obj;

                int b = req.buttonPressed;
                if (b == 1) {
                    handleDeal(req);
                } else if (b == 2) {
                    handlePlay();
                } else if (b == 3) {
                    handleFold();
                } else if (b == 4) {
                    handleFreshStart();
                } else {
                    server.log("Client #" + clientId + " sent unknown buttonPressed=" + b);
                }
            }
        } catch (Exception e) {
            server.log("Client #" + clientId + " error: " + e.getMessage());
        } finally {
            close();
            server.onClientDisconnected(this);
        }
    }

    private void handleDeal(PokerInfo req) throws IOException {
        if (handInProgress) {
            // ignore or override; we'll just allow new hand
        }

        this.currentAnte = req.ante;
        this.currentPairPlus = req.pairPlus;

        // Basic server-side validation (client already does this in GUI)
        if (currentAnte < 5 || currentAnte > 25) {
            currentAnte = 5;
        }
        if (currentPairPlus != 0 &&
                (currentPairPlus < 5 || currentPairPlus > 25)) {
            currentPairPlus = 0;
        }

        handNumber++;
        handInProgress = true;

        deck = new Deck(new Random());
        playerHand = new ArrayList<>();
        dealerHand = new ArrayList<>();

        // Deal alternately: player, dealer, player, dealer, ...
        playerHand.add(deck.draw());
        dealerHand.add(deck.draw());
        playerHand.add(deck.draw());
        dealerHand.add(deck.draw());
        playerHand.add(deck.draw());
        dealerHand.add(deck.draw());

        String pDesc = ThreeCardLogic.describeHand(playerHand);
        String dDesc = ThreeCardLogic.describeHand(dealerHand);

        server.log("Client #" + clientId + " HAND " + handNumber
                + " DEAL: ante=" + currentAnte
                + " pairPlus=" + currentPairPlus
                + " | Player: " + pDesc
                + " | Dealer: " + dDesc + " (hidden)");

        PokerInfo resp = new PokerInfo();
        resp.buttonPressed = 1;  // client interprets as deal result
        resp.ante = currentAnte;
        resp.pairPlus = currentPairPlus;
        resp.cash = cash;

        // Player's cards
        resp.card1 = playerHand.get(0).getShortCode();
        resp.card2 = playerHand.get(1).getShortCode();
        resp.card3 = playerHand.get(2).getShortCode();

        // Dealer's cards (client shows them as backs until PLAY/FOLD resolution)
        resp.dCard1 = dealerHand.get(0).getShortCode();
        resp.dCard2 = dealerHand.get(1).getShortCode();
        resp.dCard3 = dealerHand.get(2).getShortCode();

        resp.pHandVal = pDesc;
        // dHandVal left empty here so GameController prints only "your hand" text
        resp.dHandVal = "";

        send(resp);
    }

    private void handlePlay() throws IOException {
        if (!handInProgress || playerHand == null || dealerHand == null) {
            server.log("Client #" + clientId + " PLAY with no active hand.");
            return;
        }

        int playBet = currentAnte;
        int pairProfit = ThreeCardLogic.evalPPWinnings(playerHand, currentPairPlus);
        boolean dealerQualifies = ThreeCardLogic.dealerQualifies(dealerHand);

        int delta;
        int whoWins;
        String outcome;

        if (!dealerQualifies) {
            // Ante & play both push, only Pair Plus resolved
            delta = pairProfit;
            whoWins = 0; // push
            outcome = "Dealer does not qualify; ante/play push.";
        } else {
            int cmp = ThreeCardLogic.compareHands(dealerHand, playerHand);
            if (cmp > 0) { // player > dealer
                delta = currentAnte + playBet + pairProfit;
                whoWins = 1;
                outcome = "Player wins.";
            } else if (cmp < 0) { // dealer > player
                delta = -(currentAnte + playBet) + pairProfit;
                whoWins = 2;
                outcome = "Dealer wins.";
            } else {
                // Tie: treat as push on ante/play, still pay Pair Plus
                delta = pairProfit;
                whoWins = 0;
                outcome = "Push (tie).";
            }
        }

        cash += delta;

        String pDesc = ThreeCardLogic.describeHand(playerHand);
        String dDesc = ThreeCardLogic.describeHand(dealerHand);

        server.log("Client #" + clientId + " HAND " + handNumber
                + " PLAY: ante=" + currentAnte
                + " pairPlus=" + currentPairPlus
                + " play=" + playBet
                + " | " + outcome
                + " Δ=" + delta
                + " | cash=" + cash);

        PokerInfo resp = new PokerInfo();
        resp.buttonPressed = 2; // GameController treats 2/3 as "round result"
        resp.ante = currentAnte;
        resp.pairPlus = currentPairPlus;
        resp.cash = cash;
        resp.winningsThisRound = delta;
        resp.winner = whoWins;

        // send all cards so client can reveal dealer
        resp.card1 = playerHand.get(0).getShortCode();
        resp.card2 = playerHand.get(1).getShortCode();
        resp.card3 = playerHand.get(2).getShortCode();

        resp.dCard1 = dealerHand.get(0).getShortCode();
        resp.dCard2 = dealerHand.get(1).getShortCode();
        resp.dCard3 = dealerHand.get(2).getShortCode();

        resp.pHandVal = pDesc;
        resp.dHandVal = dDesc;

        handInProgress = false;
        send(resp);
    }

    private void handleFold() throws IOException {
        if (!handInProgress || playerHand == null || dealerHand == null) {
            server.log("Client #" + clientId + " FOLD with no active hand.");
            return;
        }

        // On fold: lose ante + pair plus, no Pair Plus evaluation
        int delta = -(currentAnte + currentPairPlus);
        cash += delta;

        String pDesc = ThreeCardLogic.describeHand(playerHand);
        String dDesc = ThreeCardLogic.describeHand(dealerHand);

        server.log("Client #" + clientId + " HAND " + handNumber
                + " FOLD: ante=" + currentAnte
                + " pairPlus=" + currentPairPlus
                + " | Δ=" + delta
                + " | cash=" + cash);

        PokerInfo resp = new PokerInfo();
        resp.buttonPressed = 3; // fold result
        resp.ante = currentAnte;
        resp.pairPlus = currentPairPlus;
        resp.cash = cash;
        resp.winningsThisRound = delta;
        resp.winner = 2; // dealer wins

        resp.card1 = playerHand.get(0).getShortCode();
        resp.card2 = playerHand.get(1).getShortCode();
        resp.card3 = playerHand.get(2).getShortCode();

        resp.dCard1 = dealerHand.get(0).getShortCode();
        resp.dCard2 = dealerHand.get(1).getShortCode();
        resp.dCard3 = dealerHand.get(2).getShortCode();

        resp.pHandVal = pDesc;
        resp.dHandVal = dDesc;

        handInProgress = false;
        send(resp);
    }

    private void handleFreshStart() throws IOException {
        cash = STARTING_CASH;
        handInProgress = false;
        currentAnte = 0;
        currentPairPlus = 0;

        server.log("Client #" + clientId + " requested Fresh Start; cash reset to $" + cash);

        PokerInfo resp = new PokerInfo();
        resp.cash = cash;
        resp.buttonPressed = 0; // GameController treats this as "initial cash" again
        send(resp);
    }

    private void send(PokerInfo info) throws IOException {
        if (!running) return;
        out.writeObject(info);
        out.flush();
    }

    public void close() {
        running = false;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {}
    }
}
