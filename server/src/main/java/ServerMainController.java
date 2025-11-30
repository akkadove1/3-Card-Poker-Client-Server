import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

public class ServerMainController implements ServerUi {

    @FXML
    private Label portLabel;

    @FXML
    private Label clientCountLabel;

    @FXML
    private ListView<String> eventList;

    @FXML
    private Button stopServerButton;

    private PokerServer server;

    @FXML
    public void initialize() {
        server = ServerContext.getServer();
        if (server != null) {
            server.setUi(this);
            if (portLabel != null) {
                portLabel.setText("Port: " + server.getPort());
            }
            log("Server running on port " + server.getPort());
            setClientCount(server.getClientCount());
        } else {
            log("No PokerServer in ServerContext.");
        }
    }

    @FXML
    private void onStopServerClicked() {
        // 1) Stop server, clear context
        if (server != null) {
            server.stopServer();
            log("Server stopped.");
            ServerContext.setServer(null);
        }
        if (stopServerButton != null) {
            stopServerButton.setDisable(true);
        }

        // 2) Go back to the first page
        try {
            Scene welcomeScene = ServerSceneFactory.loadWelcomeScene();
            Stage stage = (Stage) stopServerButton.getScene().getWindow();
            stage.setScene(welcomeScene);
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
            log("Error returning to welcome screen: " + e.getMessage());
        }
    }

    @Override
    public void log(String message) {
        if (message == null || message.isEmpty()) return;
        Platform.runLater(() -> {
            if (eventList != null) {
                eventList.getItems().add(message);
            } else {
                System.out.println("[SERVER] " + message);
            }
        });
    }

    @Override
    public void setClientCount(int count) {
        Platform.runLater(() -> {
            if (clientCountLabel != null) {
                clientCountLabel.setText("Clients: " + count);
            }
        });
    }
}
