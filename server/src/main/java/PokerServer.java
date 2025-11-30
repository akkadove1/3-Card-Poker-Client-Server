import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class PokerServer implements Runnable {

    private final int port;
    private volatile boolean running = true;
    private ServerSocket serverSocket;
    private final List<ClientHandler> clients =
            Collections.synchronizedList(new ArrayList<>());
    private final AtomicInteger nextClientId = new AtomicInteger(1);

    private ServerUi ui;

    // setters and getters
    public PokerServer(int port) {
        this.port = port;
    }

    public int getPort() {
        return port;
    }

    public int getClientCount() {
        return clients.size();
    }

    public void setUi(ServerUi ui) {
        this.ui = ui;
    }

    // Runs and checks if server is connecting
    @Override
    public void run() {
        try (ServerSocket ss = new ServerSocket(port)) {
            this.serverSocket = ss;
            log("Listening on port " + port + " ...");

            while (running) {
                Socket socket = ss.accept();
                if (!running) {
                    socket.close();
                    break;
                }
                // Limits the size of the clients to only 8
                if (clients.size() >= 8) {
                    log("Rejecting connection from " + socket.getRemoteSocketAddress()
                            + " (max 8 clients reached).");
                    socket.close();
                    continue;
                }

                int clientId = nextClientId.getAndIncrement();
                ClientHandler handler = new ClientHandler(this, socket, clientId);
                clients.add(handler);
                updateClientCount();

                Thread t = new Thread(handler, "PokerClient-" + clientId);
                t.setDaemon(true);
                t.start();

                log("Client #" + clientId + " connected from " + socket.getRemoteSocketAddress());
            }
            // checks for any errors
        } catch (IOException e) {
            if (running) {
                log("Server error: " + e.getMessage());
            }
        } finally {
            running = false;
            synchronized (clients) {
                for (ClientHandler ch : clients) {
                    ch.close();
                }
                clients.clear();
                updateClientCount();
            }
            log("Server thread exiting.");
        }
    }

    // Stops the server
    public void stopServer() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException ignored) {}
    }

    // When the client closes the program
    void onClientDisconnected(ClientHandler handler) {
        clients.remove(handler);
        updateClientCount();
        log("Client #" + handler.getClientId() + " disconnected.");
    }

    void log(String msg) {
        if (ui != null) {
            ui.log(msg);
        } else {
            System.out.println("[SERVER] " + msg);
        }
    }

    void updateClientCount() {
        if (ui != null) {
            ui.setClientCount(clients.size());
        }
    }
}
