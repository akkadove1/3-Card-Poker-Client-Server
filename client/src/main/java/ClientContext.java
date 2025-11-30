public final class ClientContext {

    private static ClientConnection connection;

    //  shared state across scenes
    private static int cash = 0;
    private static int totalWinnings = 0;

    private ClientContext() {}

    public static void setConnection(ClientConnection c) {
        connection = c;
    }

    public static ClientConnection getConnection() {
        return connection;
    }

    // cash

    public static void setCash(int newCash) {
        cash = newCash;
    }

    public static int getCash() {
        return cash;
    }

    //  total winnings

    public static void setTotalWinnings(int w) {
        totalWinnings = w;
    }

    public static int getTotalWinnings() {
        return totalWinnings;
    }
}
