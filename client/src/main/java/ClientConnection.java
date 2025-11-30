import javafx.application.Platform;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientConnection {

    private final Socket socket;
    private final ObjectOutputStream out;
    private final ObjectInputStream in;
    private volatile boolean running = true;

    // GameController is set AFTER we load the game scene
    private volatile GameController gameController;

    // For thread-safe sending
    private final Object sendLock = new Object();

    // If the server sends PokerInfo BEFORE GameController is set,
    // we store the latest one here and deliver it later.
    private volatile PokerInfo pendingInfo;
    private final Object pendingLock = new Object();

    public ClientConnection(String host, int port) throws IOException {
        socket = new Socket(host, port);

        // create ObjectOutputStream first, then InputStream
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());

        Thread t = new Thread(this::listenLoop, "ClientConnection-listener");
        t.setDaemon(true);
        t.start();
    }

    /*
     * Called from GameController.initialize().
     * Once we have a controller, deliver any buffered info
     * (like the initial "cash" message from the server).
     */
    public void setGameController(GameController controller) {
        this.gameController = controller;

        // If we buffered something earlier, deliver it now.
        PokerInfo toDeliver = null;
        synchronized (pendingLock) {
            toDeliver = pendingInfo;
            pendingInfo = null;
        }
        if (toDeliver != null) {
            PokerInfo infoCopy = toDeliver; // effectively final
            Platform.runLater(() -> controller.handleServerInfo(infoCopy));
        }
    }

    //Send a PokerInfo to the server.
    public void send(PokerInfo info) {
        if (info == null) return;
        try {
            synchronized (sendLock) {
                out.writeObject(info);
                out.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Background thread reading from the server.
    private void listenLoop() {
        try {
            while (!socket.isClosed()) {
                Object obj = in.readObject();
                if (!(obj instanceof PokerInfo)) {
                    continue;
                }
                PokerInfo info = (PokerInfo) obj;
                deliverToController(info);
            }
        } catch (Exception e) {
            System.out.println("ClientConnection listenLoop ended: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {}
        }
    }

    public void close() {
        running = false;
        try {
            if (!socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {}
    }


    /*
     * Either forwards immediately to GameController,
     * or buffers the message if GameController isn't ready yet.
     */
    private void deliverToController(PokerInfo info) {
        GameController gc = this.gameController;
        if (gc != null) {
            Platform.runLater(() -> gc.handleServerInfo(info));
        } else {
            // No GameController yet: remember this info for later
            synchronized (pendingLock) {
                pendingInfo = info;
            }
            System.out.println(
                    "Buffered PokerInfo because GameController is not set yet. buttonPressed=" +
                            info.buttonPressed
            );
        }
    }
}
