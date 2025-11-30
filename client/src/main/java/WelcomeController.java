import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class WelcomeController {

    @FXML
    private TextField hostField;     // e.g. "localhost" or IP

    @FXML
    private TextField portField;     // e.g. "5555"

    @FXML
    private TextField nameField;     // player name

    @FXML
    private Button connectButton;

    @FXML
    private Button beginGameButton;

    @FXML
    private Label statusLabel;

    // Keep a reference to the current connection once we connect
    private ClientConnection connection;

    @FXML
    public void initialize() {
        // Initial status + disable begin button, but be ABSOLUTELY null-safe
        setStatus("Status: Not Connected");
        if (beginGameButton != null) {
            beginGameButton.setDisable(true);
        }
    }

    @FXML
    private void onConnectClicked(ActionEvent event) {

        if (connection != null) {
            try {
                connection.close();
            } catch (Exception ignored) {}
            connection = null;
            ClientContext.setConnection(null);
        }


        // HOST
        String host = "localhost"; // default
        if (hostField != null) {
            String h = hostField.getText();
            if (h != null && !h.trim().isEmpty()) {
                host = h.trim();
            }
        }

        // PORT
        int port = 5555; // default
        if (portField != null) {
            String portText = portField.getText();
            if (portText != null && !portText.trim().isEmpty()) {
                try {
                    port = Integer.parseInt(portText.trim());
                } catch (NumberFormatException e) {
                    setStatus("Status: Invalid port, using 5555");
                }
            } else {
                setStatus("Status: No port entered, using 5555");
            }
        } else {
            // If FXML never injected portField, we just quietly use default 5555
            setStatus("Status: No port field in FXML, using 5555");
        }

        try {
            // Try to connect to the server
            connection = new ClientConnection(host, port);
            ClientContext.setConnection(connection);

            setStatus("Status: Connected to " + host + ":" + port);
            if (beginGameButton != null) {
                beginGameButton.setDisable(false);
            }
        } catch (Exception e) {
            e.printStackTrace();
            setStatus("Status: Failed to connect: " + e.getMessage());
            if (beginGameButton != null) {
                beginGameButton.setDisable(true);
            }
        }
    }

    @FXML
    private void onBeginGameClicked(ActionEvent event) {
        if (connection == null) {
            setStatus("Status: Not connected to a server");
            if (beginGameButton != null) {
                beginGameButton.setDisable(true);
            }
            return;
        }


        String playerName = "";
        if (nameField != null && nameField.getText() != null) {
            playerName = nameField.getText().trim();
        }

        if (!playerName.isEmpty()) {
            System.out.println("Player name: " + playerName);

        }

        try {
            Scene gameScene = SceneFactory.loadGameScene();
            JavaFXTemplate.switchScene(gameScene);
        } catch (Exception e) {
            e.printStackTrace();
            setStatus("Status: Failed to start game: " + e.getMessage());
        }
    }


    //  Helper for safe status updates
    private void setStatus(String msg) {
        if (statusLabel != null) {
            statusLabel.setText(msg);
        } else {
            System.out.println(msg);
        }
    }
}
