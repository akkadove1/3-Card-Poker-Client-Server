public final class ServerContext {

    private static PokerServer server;

    private ServerContext() {}

    public static void setServer(PokerServer s) {
        server = s;
    }

    public static PokerServer getServer() {
        return server;
    }
}
